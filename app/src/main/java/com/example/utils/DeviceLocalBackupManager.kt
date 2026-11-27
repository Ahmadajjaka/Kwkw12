package com.example.utils

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import com.example.data.local.StaffRole
import com.example.data.local.StaffUserEntity
import com.example.data.repository.AccountingEngine
import com.example.data.repository.AccountingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class DeviceBackupStatus(
    val internalSnapshotExists: Boolean = false,
    val internalSnapshotBytes: Long = 0L,
    val sharedDocumentsSaved: Boolean = false,
    val lastSavedAtMs: Long = 0L,
    val locationLabel: String = "",
    val lastTriggerReason: String = "",
    val activeAccountKey: String = "guest_local",
    val activeAccountLabel: String = "التخزين المحلي العام",
    val activeVaultTotalBytes: Long = 0L,
    val activeSalesCount: Int = 0,
    val activePurchasesCount: Int = 0,
    val activeInvoicesCount: Int = 0
)

data class AccountLocalVaultInfo(
    val accountKey: String,
    val displayName: String,
    val roleCode: String,
    val roleLabel: String,
    val googleEmail: String,
    val snapshotBytes: Long,
    val ledgerBytes: Long,
    val totalBytes: Long,
    val salesCount: Int,
    val purchasesCount: Int,
    val invoicesCount: Int,
    val productsCount: Int,
    val lastSavedAtMs: Long
)

object DeviceLocalBackupManager {
    private const val INTERNAL_DIR = "auto_backups"
    private const val SNAPSHOT_FILE_NAME = "mamo_device_snapshot.mamo.gz"
    private const val DOCUMENTS_SUBFOLDER = "MamoAccounting"

    private const val VAULTS_ROOT_DIR = "user_local_vaults"
    private const val VAULT_SNAPSHOT_FILE = "vault_snapshot.mamo.gz"
    private const val VAULT_LEDGER_FILE = "room_sales_purchases_ledger.json.gz"
    private const val VAULT_MANIFEST_FILE = "vault_manifest.json"

    fun internalSnapshotFile(context: Context): File {
        val dir = File(context.applicationContext.filesDir, INTERNAL_DIR).apply { mkdirs() }
        return File(dir, SNAPSHOT_FILE_NAME)
    }

    fun vaultsRootDir(context: Context): File =
        File(context.applicationContext.filesDir, VAULTS_ROOT_DIR).apply { mkdirs() }

    fun accountVaultDir(context: Context, accountKey: String): File =
        File(vaultsRootDir(context), sanitizeAccountKey(accountKey)).apply { mkdirs() }

    fun resolveAccountVaultKey(staff: StaffUserEntity?, googleEmail: String?): String {
        val cleanEmail = googleEmail?.trim()?.lowercase().orEmpty()
        return when {
            staff != null -> {
                val prefix = if (staff.role == StaffRole.OWNER) "admin" else "user"
                val tag = if (staff.role == StaffRole.OWNER && cleanEmail.isNotBlank()) {
                    cleanEmail
                } else {
                    staff.name.ifBlank { staff.role.lowercase() }
                }
                "${prefix}_${staff.id}_${sanitizeAccountKey(tag)}"
            }
            cleanEmail.isNotBlank() -> "google_${sanitizeAccountKey(cleanEmail)}"
            else -> "guest_local"
        }
    }

    private fun sanitizeAccountKey(raw: String): String =
        raw.trim().lowercase()
            .replace(Regex("[^a-z0-9_\\-\\u0600-\\u06FF]+"), "_")
            .trim('_')
            .take(48)
            .ifBlank { "default_account" }

    fun defaultLocationLabel(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "خزينة الحساب داخل التطبيق + Documents/$DOCUMENTS_SUBFOLDER"
        } else {
            "خزينة الحساب داخل التطبيق + مجلد المستندات الخاص بالتطبيق"
        }
    }

    fun inspectStatus(
        context: Context,
        sharedDocumentsSaved: Boolean = false,
        lastTriggerReason: String = "",
        staff: StaffUserEntity? = null,
        googleEmail: String? = null
    ): DeviceBackupStatus {
        val file = internalSnapshotFile(context)
        val exists = file.exists() && file.length() > 0L
        val accountKey = resolveAccountVaultKey(staff, googleEmail)
        val accountInfo = readVaultManifest(context, accountKey)
        val activeLabel = when {
            staff != null -> "${staff.name} (${ArabicFormatters.staffRoleLabel(staff.role)})"
            !googleEmail.isNullOrBlank() -> googleEmail
            else -> "التخزين المحلي على الجهاز"
        }

        return DeviceBackupStatus(
            internalSnapshotExists = exists,
            internalSnapshotBytes = if (exists) file.length() else 0L,
            sharedDocumentsSaved = sharedDocumentsSaved,
            lastSavedAtMs = maxOf(
                if (exists) file.lastModified() else 0L,
                accountInfo?.lastSavedAtMs ?: 0L
            ),
            locationLabel = defaultLocationLabel(),
            lastTriggerReason = lastTriggerReason,
            activeAccountKey = accountKey,
            activeAccountLabel = activeLabel,
            activeVaultTotalBytes = accountInfo?.totalBytes ?: if (exists) file.length() else 0L,
            activeSalesCount = accountInfo?.salesCount ?: 0,
            activePurchasesCount = accountInfo?.purchasesCount ?: 0,
            activeInvoicesCount = accountInfo?.invoicesCount ?: 0
        )
    }

    fun listAllAccountVaults(context: Context): List<AccountLocalVaultInfo> {
        val root = vaultsRootDir(context)
        val dirs = root.listFiles()?.filter { it.isDirectory } ?: return emptyList()
        return dirs.mapNotNull { dir -> readVaultManifest(context, dir.name) }
            .sortedByDescending { it.lastSavedAtMs }
    }

    private fun readVaultManifest(context: Context, accountKey: String): AccountLocalVaultInfo? {
        val dir = File(vaultsRootDir(context), sanitizeAccountKey(accountKey))
        if (!dir.exists()) return null
        val snapFile = File(dir, VAULT_SNAPSHOT_FILE)
        val ledgerFile = File(dir, VAULT_LEDGER_FILE)
        val manifestFile = File(dir, VAULT_MANIFEST_FILE)
        val snapBytes = if (snapFile.exists()) snapFile.length() else 0L
        val ledgerBytes = if (ledgerFile.exists()) ledgerFile.length() else 0L
        if (!manifestFile.exists() && snapBytes == 0L) return null

        val obj = runCatching { JSONObject(manifestFile.readText(Charsets.UTF_8)) }.getOrNull() ?: JSONObject()
        return AccountLocalVaultInfo(
            accountKey = obj.optString("accountKey", dir.name),
            displayName = obj.optString("displayName", dir.name),
            roleCode = obj.optString("roleCode", "USER"),
            roleLabel = obj.optString("roleLabel", "مستخدم محلي"),
            googleEmail = obj.optString("googleEmail", ""),
            snapshotBytes = snapBytes,
            ledgerBytes = ledgerBytes,
            totalBytes = snapBytes + ledgerBytes,
            salesCount = obj.optInt("salesCount", 0),
            purchasesCount = obj.optInt("purchasesCount", 0),
            invoicesCount = obj.optInt("invoicesCount", 0),
            productsCount = obj.optInt("productsCount", 0),
            lastSavedAtMs = obj.optLong("lastSavedAtMs", maxOf(snapFile.lastModified(), ledgerFile.lastModified()))
        )
    }

    suspend fun readAccountVaultSnapshotBytes(context: Context, accountKey: String): ByteArray? = withContext(Dispatchers.IO) {
        val file = File(accountVaultDir(context, accountKey), VAULT_SNAPSHOT_FILE)
        if (!file.exists() || file.length() <= 0L) return@withContext null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return@withContext null
        if (AccountingEngine.isGzipBytes(bytes)) bytes else null
    }

    suspend fun readLatestInternalSnapshotBytes(context: Context): ByteArray? = withContext(Dispatchers.IO) {
        val file = internalSnapshotFile(context)
        if (!file.exists() || file.length() <= 0L) return@withContext null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return@withContext null
        if (AccountingEngine.isGzipBytes(bytes)) bytes else null
    }

    suspend fun persistInstantDeviceSnapshot(
        context: Context,
        repo: AccountingRepository,
        triggerReason: String = "حفظ تلقائي",
        staff: StaffUserEntity? = null,
        googleEmail: String? = null,
        localOnlyMode: Boolean = true
    ): DeviceBackupStatus = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        repo.checkpointDatabaseWal()

        val payload = repo.exportBackupPayload()
        val plainJson = repo.exportJsonBackup()
        val gzipBytes = AccountingEngine.compressGzip(plainJson.toByteArray(Charsets.UTF_8))

        // 1) Write global rolling internal snapshot for backwards compatibility
        val targetFile = internalSnapshotFile(appContext)
        writeAtomicBytes(targetFile, gzipBytes)

        // 2) Write scoped per-user / per-admin device vault inside app storage (saves Firebase quota)
        val accountKey = resolveAccountVaultKey(staff, googleEmail)
        val vaultDir = accountVaultDir(appContext, accountKey)
        val vaultSnapFile = File(vaultDir, VAULT_SNAPSHOT_FILE)
        writeAtomicBytes(vaultSnapFile, gzipBytes)

        val salesRecords = runCatching { repo.getAllSaleRecords() }.getOrDefault(emptyList())
        val purchaseRecords = runCatching { repo.getAllPurchaseRecords() }.getOrDefault(emptyList())

        val ledgerJson = JSONObject().apply {
            put("accountKey", accountKey)
            put("savedAtMs", System.currentTimeMillis())
            put("localOnlyMode", localOnlyMode)
            put("salesCount", salesRecords.size)
            put("purchasesCount", purchaseRecords.size)
            put("sales", JSONArray().apply {
                salesRecords.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("saleNumber", s.saleNumber)
                        put("customerName", s.customerName)
                        put("productName", s.productName)
                        put("quantity", s.quantity)
                        put("unitPrice", s.unitPrice)
                        put("netTotal", s.netTotal)
                        put("paidAmount", s.paidAmount)
                        put("remainingAmount", s.remainingAmount)
                        put("saleDateMs", s.saleDateMs)
                    })
                }
            })
            put("purchases", JSONArray().apply {
                purchaseRecords.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("purchaseNumber", p.purchaseNumber)
                        put("supplierName", p.supplierName)
                        put("productName", p.productName)
                        put("quantity", p.quantity)
                        put("unitCost", p.unitCost)
                        put("totalAmount", p.totalAmount)
                        put("paidAmount", p.paidAmount)
                        put("remainingAmount", p.remainingAmount)
                        put("purchaseDateMs", p.purchaseDateMs)
                    })
                }
            })
        }.toString()
        val ledgerFile = File(vaultDir, VAULT_LEDGER_FILE)
        writeAtomicBytes(ledgerFile, AccountingEngine.compressGzip(ledgerJson.toByteArray(Charsets.UTF_8)))

        val now = System.currentTimeMillis()
        val displayName = when {
            staff != null -> staff.name
            !googleEmail.isNullOrBlank() -> googleEmail
            else -> "ضيف محلي"
        }
        val roleCode = staff?.role ?: if (!googleEmail.isNullOrBlank()) "GOOGLE_USER" else "GUEST"
        val roleLabel = when {
            staff != null -> ArabicFormatters.staffRoleLabel(staff.role)
            !googleEmail.isNullOrBlank() -> "مستخدم Google"
            else -> "تصفح محلي"
        }

        val manifestJson = JSONObject().apply {
            put("accountKey", accountKey)
            put("displayName", displayName)
            put("roleCode", roleCode)
            put("roleLabel", roleLabel)
            put("googleEmail", googleEmail.orEmpty())
            put("salesCount", salesRecords.size)
            put("purchasesCount", purchaseRecords.size)
            put("invoicesCount", payload.invoices.size)
            put("productsCount", payload.products.size)
            put("lastSavedAtMs", now)
            put("localOnlyMode", localOnlyMode)
        }.toString()
        File(vaultDir, VAULT_MANIFEST_FILE).writeText(manifestJson, Charsets.UTF_8)

        val sharedOk = writeToDeviceDocumentsSafely(appContext, gzipBytes)
        targetFile.setLastModified(now)
        vaultSnapFile.setLastModified(now)

        DeviceBackupStatus(
            internalSnapshotExists = targetFile.exists() && targetFile.length() > 0L,
            internalSnapshotBytes = targetFile.length(),
            sharedDocumentsSaved = sharedOk,
            lastSavedAtMs = now,
            locationLabel = defaultLocationLabel(),
            lastTriggerReason = triggerReason,
            activeAccountKey = accountKey,
            activeAccountLabel = "$displayName ($roleLabel)",
            activeVaultTotalBytes = vaultSnapFile.length() + ledgerFile.length(),
            activeSalesCount = salesRecords.size,
            activePurchasesCount = purchaseRecords.size,
            activeInvoicesCount = payload.invoices.size
        )
    }

    private fun writeAtomicBytes(targetFile: File, bytes: ByteArray) {
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        tempFile.writeBytes(bytes)
        if (!tempFile.renameTo(targetFile)) {
            targetFile.writeBytes(bytes)
            tempFile.delete()
        }
    }

    private fun writeToDeviceDocumentsSafely(context: Context, gzipBytes: ByteArray): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return runCatching { writeMediaStoreDocumentsQ(context, gzipBytes) }.getOrDefault(false)
        }
        return runCatching {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: return false
            val folder = File(baseDir, DOCUMENTS_SUBFOLDER).apply { mkdirs() }
            val outFile = File(folder, SNAPSHOT_FILE_NAME)
            outFile.writeBytes(gzipBytes)
            true
        }.getOrDefault(false)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun writeMediaStoreDocumentsQ(context: Context, gzipBytes: ByteArray): Boolean {
        val resolver = context.contentResolver
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val relPath = "${Environment.DIRECTORY_DOCUMENTS}/$DOCUMENTS_SUBFOLDER/"

        val existingUri = runCatching {
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
            val args = arrayOf(SNAPSHOT_FILE_NAME, "${Environment.DIRECTORY_DOCUMENTS}/$DOCUMENTS_SUBFOLDER%")
            resolver.query(collection, projection, selection, args, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                    ContentUris.withAppendedId(collection, id)
                } else null
            }
        }.getOrNull()

        if (existingUri != null) {
            val updated = runCatching {
                resolver.openOutputStream(existingUri, "wt")?.use { out ->
                    out.write(gzipBytes)
                } != null
            }.getOrDefault(false)
            if (updated) return true
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, SNAPSHOT_FILE_NAME)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/gzip")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val insertedUri = resolver.insert(collection, values) ?: return false
        return try {
            resolver.openOutputStream(insertedUri)?.use { out ->
                out.write(gzipBytes)
            } ?: error("Failed to open MediaStore output stream")
            val done = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(insertedUri, done, null, null)
            true
        } catch (t: Throwable) {
            runCatching { resolver.delete(insertedUri, null, null) }
            false
        }
    }
}
