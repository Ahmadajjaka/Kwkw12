package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import android.widget.Toast
import com.example.R
import java.security.MessageDigest

data class AppSigningFingerprints(
    val packageName: String,
    val sha1: String,
    val sha256: String,
    val sha1CompactHex: String,
    val webClientId: String,
    val projectId: String,
    val isKnownRegisteredHash: Boolean
)

object FirebaseFingerprintHelper {
    private val REGISTERED_OAUTH_SHA1_HASHES = setOf(
        "f6ef8f8e814a57bb2a9778160d8f8460742b543b",
        "ad6b17a583c5d5717829ecaaccf94abe62f33dfd"
    )

    fun readAppFingerprints(context: Context): AppSigningFingerprints {
        val pkgName = context.packageName
        val signatures = readSignatures(context, pkgName)
        val primaryBytes = signatures.firstOrNull()?.toByteArray()

        val sha1 = primaryBytes?.let { digestColonHex(it, "SHA-1") } ?: "غير متوفر"
        val sha256 = primaryBytes?.let { digestColonHex(it, "SHA-256") } ?: "غير متوفر"
        val compactSha1 = sha1.replace(":", "").lowercase()

        val webClientId = runCatching {
            context.getString(R.string.default_web_client_id)
        }.getOrDefault("")
        val projectId = runCatching {
            val resId = context.resources.getIdentifier("project_id", "string", pkgName)
            if (resId != 0) context.getString(resId) else "gen-lang-client-0920071919"
        }.getOrDefault("gen-lang-client-0920071919")

        return AppSigningFingerprints(
            packageName = pkgName,
            sha1 = sha1,
            sha256 = sha256,
            sha1CompactHex = compactSha1,
            webClientId = webClientId,
            projectId = projectId,
            isKnownRegisteredHash = isKnownRegisteredSha1(sha1)
        )
    }

    internal fun isKnownRegisteredSha1(sha1ColonHex: String): Boolean {
        val compact = sha1ColonHex.replace(":", "").trim().lowercase()
        return compact.isNotEmpty() && compact in REGISTERED_OAUTH_SHA1_HASHES
    }

    @Suppress("DEPRECATION")
    private fun readSignatures(context: Context, packageName: String): List<Signature> {
        return runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = pkgInfo.signingInfo
                if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) {
                        signingInfo.apkContentsSigners.toList()
                    } else {
                        signingInfo.signingCertificateHistory.toList()
                    }
                } else {
                    emptyList()
                }
            } else {
                val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                pkgInfo.signatures?.toList().orEmpty()
            }
        }.getOrDefault(emptyList())
    }

    internal fun digestColonHex(bytes: ByteArray, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(bytes)
        return digest.joinToString(":") { b -> "%02X".format(b.toInt() and 0xFF) }
    }

    fun copyToClipboard(context: Context, label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, "تم نسخ $label", Toast.LENGTH_SHORT).show()
    }
}
