package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AuditLogEntity
import com.example.data.local.CashTransactionEntity
import com.example.data.local.CashTxType
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.InvoiceItemEntity
import com.example.data.local.InvoiceStatus
import com.example.data.local.InvoiceType
import com.example.data.local.MeasureUnit
import com.example.data.local.PartyEntity
import com.example.data.local.PartyType
import com.example.data.local.PaymentMethod
import com.example.data.local.ProductEntity
import com.example.data.local.StaffRole
import com.example.data.local.StaffUserEntity
import com.example.data.local.StockMovementEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.repository.BackupPayload
import com.example.utils.DatabaseAndOperationsPdfExporter
import com.example.utils.PdfExportScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.OutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PdfExportTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    private class RecordingPdfBackend : DatabaseAndOperationsPdfExporter.PdfDocumentBackend {
        val startedPages = mutableListOf<Int>()
        val finishedPages = mutableListOf<Int>()

        private class PageHandle(val pageNum: Int, val bitmap: Bitmap, override val canvas: Canvas) :
            DatabaseAndOperationsPdfExporter.PdfPageHandle

        override fun startPage(width: Int, height: Int, pageNumber: Int): DatabaseAndOperationsPdfExporter.PdfPageHandle {
            startedPages.add(pageNumber)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            return PageHandle(pageNumber, bmp, Canvas(bmp))
        }

        override fun finishPage(page: DatabaseAndOperationsPdfExporter.PdfPageHandle) {
            val h = page as PageHandle
            finishedPages.add(h.pageNum)
            h.bitmap.recycle()
        }

        override fun writeToAndClose(out: OutputStream) {
            val fakePdf = "%PDF-1.4\n% Generated test pages: ${finishedPages.size}\n%%EOF\n"
            out.write(fakePdf.toByteArray(Charsets.US_ASCII))
        }
    }

    private fun samplePayload(): BackupPayload {
        val now = System.currentTimeMillis()
        val staff = listOf(
            StaffUserEntity(
                id = 1L,
                name = "أحمد نوار المامو",
                role = StaffRole.OWNER,
                pinHash = "SECRET_HASH_SHOULD_NOT_APPEAR",
                canViewProfits = true,
                canCancelInvoices = true,
                canManageInventory = true,
                canManageExpenses = true,
                canManageSettings = true
            )
        )
        val products = (1..60).map { i ->
            ProductEntity(
                id = i.toLong(),
                name = "مفك ومفتاح ربط رقم $i",
                category = "عدد يدوية",
                averageCost = 1000.0 + i * 10,
                lastPurchaseCost = 1000.0 + i * 10,
                sellingPrice = 1500.0 + i * 15,
                quantity = 20.0 + i,
                minStockLevel = 5.0,
                baseUnit = MeasureUnit.PIECE
            )
        }
        val parties = listOf(
            PartyEntity(id = 1L, partyType = PartyType.CUSTOMER, name = "ورشة النور", phone = "099111222", totalAmount = 50000.0, paidAmount = 35000.0, balanceDue = 15000.0),
            PartyEntity(id = 2L, partyType = PartyType.SUPPLIER, name = "مورد الأدوات الحديثة", phone = "099333444", totalAmount = 80000.0, paidAmount = 60000.0, balanceDue = 20000.0)
        )
        val invoices = (1..45).map { i ->
            InvoiceEntity(
                id = i.toLong(),
                invoiceNumber = "INV-${1000 + i}",
                invoiceType = if (i % 5 == 0) InvoiceType.PURCHASE else InvoiceType.SALE,
                partyId = if (i % 5 == 0) 2L else 1L,
                partyName = if (i % 5 == 0) "مورد الأدوات الحديثة" else "ورشة النور",
                status = InvoiceStatus.POSTED,
                paymentMethod = PaymentMethod.CASH,
                subtotal = 15000.0,
                discountAmount = 0.0,
                netTotal = 15000.0,
                paidAmount = 15000.0,
                remainingAmount = 0.0,
                totalCost = 10000.0,
                staffId = 1L,
                staffName = "أحمد نوار المامو",
                invoiceDateMs = now - i * 3600_000L
            )
        }
        val invoiceItems = (1..45).map { i ->
            InvoiceItemEntity(
                id = i.toLong(),
                invoiceId = i.toLong(),
                productId = 1L,
                productSyncId = products.first().syncId,
                productName = products.first().name,
                quantity = 2.0,
                unitPrice = 7500.0,
                lineTotal = 15000.0,
                unitCostAtPosting = 5000.0
            )
        }
        val cashTxs = (1..40).map { i ->
            CashTransactionEntity(
                id = i.toLong(),
                txType = CashTxType.SALE_RECEIPT,
                amountSigned = 15000.0,
                description = "تحصيل فاتورة مبيعات رقم INV-${1000 + i}",
                staffName = "أحمد نوار المامو",
                occurredAtMs = now - i * 1800_000L
            )
        }
        val expenses = listOf(
            ExpenseEntity(id = 1L, category = "الكهرباء", amount = 5000.0, description = "فاتورة كهرباء المحل", paymentMethod = PaymentMethod.CASH, staffName = "أحمد نوار المامو")
        )
        val debtPayments = listOf(
            DebtPaymentEntity(id = 1L, partyId = 1L, partySyncId = parties.first().syncId, partyName = "ورشة النور", partyType = PartyType.CUSTOMER, amount = 10000.0, staffName = "أحمد نوار المامو")
        )
        val movements = listOf(
            StockMovementEntity(id = 1L, productId = 1L, productSyncId = products.first().syncId, productName = products.first().name, movementType = "SALE", quantityDelta = -2.0, unitCost = 1010.0, balanceAfter = 19.0, reason = "بيع مباشر", staffName = "أحمد نوار المامو")
        )
        val audits = (1..25).map { i ->
            AuditLogEntity(id = i.toLong(), action = "إنشاء فاتورة بيع", entityType = "INVOICE", entityId = "$i", details = "ترحيل فاتورة #$i", staffName = "أحمد نوار المامو", occurredAtMs = now - i * 900_000L)
        }

        return BackupPayload(
            settings = StoreSettingsEntity(),
            staffUsers = staff,
            products = products,
            parties = parties,
            invoices = invoices,
            invoiceItems = invoiceItems,
            stockMovements = movements,
            cashTransactions = cashTxs,
            expenses = expenses,
            debtPayments = debtPayments,
            auditLogs = audits
        )
    }

    @Test
    fun generatesMultiPageValidPdfForAllScopes() {
        val payload = samplePayload()

        PdfExportScope.entries.forEach { scope ->
            val backend = RecordingPdfBackend()
            val result = DatabaseAndOperationsPdfExporter.generatePdfWithBackend(
                context = context,
                payload = payload,
                scope = scope,
                actingStaffName = "أحمد نوار المامو",
                includeProfitsAndCosts = scope != PdfExportScope.SALES_ONLY,
                backend = backend
            )

            assertTrue("PDF file should exist for $scope", result.file.exists())
            assertTrue("PDF should have bytes written for $scope", result.fileSizeBytes > 10L)
            assertTrue("PDF should paginate across multiple pages for $scope (got ${result.pageCount})", result.pageCount >= 2)
            assertEquals("Every started page must be finished cleanly", backend.startedPages, backend.finishedPages)
            assertEquals(result.pageCount, backend.finishedPages.size)
            assertTrue("Total records should be > 200", result.totalRecords > 200)
        }
    }
}
