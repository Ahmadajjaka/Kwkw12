package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.local.InvoiceStatus
import com.example.data.local.InvoiceType
import com.example.data.local.PartyType
import com.example.data.repository.BackupJsonSerializer
import com.example.data.repository.BackupPayload
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

enum class PdfExportScope(
    val title: String,
    val subtitle: String,
    val filePrefix: String
) {
    FULL_ALL(
        title = "الشامل: العمليات والمبيعات وقاعدة البيانات",
        subtitle = "تقرير متكامل يضم المبيعات، المشتريات، الصندوق، المخزون، الديون، الموظفين وسجل التدقيق",
        filePrefix = "mamo_full_database_sales"
    ),
    SALES_ONLY(
        title = "سجل المبيعات والفواتير والعملاء",
        subtitle = "ملخص المبيعات، جميع فواتير البيع، بنودها، التحصيلات وأرصدة الزبائن",
        filePrefix = "mamo_sales_invoices"
    ),
    OPERATIONS_ONLY(
        title = "سجل العمليات المالية والمخزون والتدقيق",
        subtitle = "حركات الصندوق، المصاريف، دفعات الديون، المشتريات، المرتجعات وحركات المخزون",
        filePrefix = "mamo_operations_ledger"
    ),
    DATABASE_SNAPSHOT(
        title = "نسخة قاعدة البيانات الكاملة PDF",
        subtitle = "أرشفة شاملة لكل جداول وسجلات قاعدة البيانات بصيغة قابلة للطباعة والحفظ",
        filePrefix = "mamo_database_snapshot"
    )
}

data class PdfExportResult(
    val file: File,
    val pageCount: Int,
    val totalRecords: Int,
    val fileSizeBytes: Long
)

object DatabaseAndOperationsPdfExporter {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN_X = 28f
    private const val CONTENT_W = PAGE_W - (MARGIN_X * 2f)
    private const val TOP_CONTENT_Y = 98f
    private const val BOTTOM_SAFE_Y = 790f

    private val navy = Color.rgb(11, 25, 44)
    private val navyMid = Color.rgb(24, 49, 83)
    private val gold = Color.rgb(200, 155, 60)
    private val goldSoft = Color.rgb(252, 246, 229)
    private val rowLight = Color.rgb(255, 255, 255)
    private val rowAlt = Color.rgb(242, 246, 252)
    private val cardBg = Color.rgb(248, 250, 252)
    private val borderGray = Color.rgb(203, 213, 225)
    private val textDark = Color.rgb(15, 23, 42)
    private val textMuted = Color.rgb(71, 85, 105)
    private val profitGreen = Color.rgb(21, 128, 61)
    private val lossRed = Color.rgb(185, 28, 28)

    interface PdfPageHandle {
        val canvas: Canvas
    }

    interface PdfDocumentBackend {
        fun startPage(width: Int, height: Int, pageNumber: Int): PdfPageHandle
        fun finishPage(page: PdfPageHandle)
        fun writeToAndClose(out: java.io.OutputStream)
    }

    private class AndroidPdfDocumentBackend : PdfDocumentBackend {
        private val doc = PdfDocument()
        private class Handle(val page: PdfDocument.Page) : PdfPageHandle {
            override val canvas: Canvas get() = page.canvas
        }
        override fun startPage(width: Int, height: Int, pageNumber: Int): PdfPageHandle {
            val info = PdfDocument.PageInfo.Builder(width, height, pageNumber).create()
            return Handle(doc.startPage(info))
        }
        override fun finishPage(page: PdfPageHandle) {
            doc.finishPage((page as Handle).page)
        }
        override fun writeToAndClose(out: java.io.OutputStream) {
            try {
                doc.writeTo(out)
            } finally {
                doc.close()
            }
        }
    }

    fun generatePdf(
        context: Context,
        payload: BackupPayload,
        scope: PdfExportScope,
        actingStaffName: String,
        includeProfitsAndCosts: Boolean
    ): PdfExportResult {
        return generatePdfWithBackend(
            context = context,
            payload = payload,
            scope = scope,
            actingStaffName = actingStaffName,
            includeProfitsAndCosts = includeProfitsAndCosts,
            backend = AndroidPdfDocumentBackend()
        )
    }

    fun generatePdfWithBackend(
        context: Context,
        payload: BackupPayload,
        scope: PdfExportScope,
        actingStaffName: String,
        includeProfitsAndCosts: Boolean,
        backend: PdfDocumentBackend
    ): PdfExportResult {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, "${scope.filePrefix}_${System.currentTimeMillis()}.pdf")

        val settings = payload.settings
        val cur = settings.currencySymbol
        val dateFmt = settings.dateFormatPattern
        val generatedAtStr = ArabicFormatters.formatDateTime(System.currentTimeMillis(), dateFmt)

        val writer = PaginatedPdfWriter(
            backend = backend,
            storeName = settings.storeName,
            managerName = settings.managerName,
            scopeTitle = scope.title,
            generatedAtStr = generatedAtStr,
            actingStaffName = actingStaffName
        )

        writer.startFirstPage()

        val itemsByInvoiceId = payload.invoiceItems.groupBy { it.invoiceId }
        val postedSales = payload.invoices.filter { it.invoiceType == InvoiceType.SALE && it.status == InvoiceStatus.POSTED }
        val postedPurchases = payload.invoices.filter { it.invoiceType == InvoiceType.PURCHASE && it.status == InvoiceStatus.POSTED }
        val totalSales = postedSales.sumOf { it.netTotal }
        val collectedSales = postedSales.sumOf { it.paidAmount }
        val totalPurchases = postedPurchases.sumOf { it.netTotal }
        val cashboxBalance = payload.cashTransactions.sumOf { it.amountSigned }
        val totalExpenses = payload.expenses.sumOf { it.amount }
        val receivables = payload.parties.filter { it.partyType == PartyType.CUSTOMER }.sumOf { it.balanceDue }
        val payables = payload.parties.filter { it.partyType == PartyType.SUPPLIER }.sumOf { it.balanceDue }
        val inventoryValue = payload.products.filter { !it.isArchived }.sumOf { it.quantity * it.averageCost }
        val dbRecordCount = BackupJsonSerializer.totalRecordCount(payload)

        // 1. Executive Summary KPI Cards
        writer.drawSectionBanner("الملخص التنفيذي والمؤشرات المالية")
        val kpis = buildList {
            add("إجمالي المبيعات (${postedSales.size} فاتورة)" to ArabicFormatters.formatMoney(totalSales, cur))
            add("المحصّل من المبيعات" to ArabicFormatters.formatMoney(collectedSales, cur))
            if (scope != PdfExportScope.SALES_ONLY) {
                add("إجمالي المشتريات (${postedPurchases.size} فاتورة)" to ArabicFormatters.formatMoney(totalPurchases, cur))
                add("رصيد الصندوق الحالي" to ArabicFormatters.formatMoney(cashboxBalance, cur))
                add("إجمالي المصاريف (${payload.expenses.size})" to ArabicFormatters.formatMoney(totalExpenses, cur))
            }
            add("ديون لنا عند الزبائن" to ArabicFormatters.formatMoney(receivables, cur))
            if (scope != PdfExportScope.SALES_ONLY) {
                add("ديون علينا للموردين" to ArabicFormatters.formatMoney(payables, cur))
                if (includeProfitsAndCosts) {
                    add("قيمة المخزون (بالتكلفة)" to ArabicFormatters.formatMoney(inventoryValue, cur))
                }
            }
            add("إجمالي سجلات قاعدة البيانات" to "$dbRecordCount سجل")
            add("الأصناف / الأطراف" to "${payload.products.size} صنف • ${payload.parties.size} طرف")
        }
        writer.drawKpiGrid(kpis)

        // 2. Database Table Overview (for FULL_ALL and DATABASE_SNAPSHOT)
        if (scope == PdfExportScope.FULL_ALL || scope == PdfExportScope.DATABASE_SNAPSHOT) {
            writer.drawSectionBanner("ملخص جداول قاعدة البيانات المحلية (SQLite / Room)")
            val tableHeaders = listOf("الوصف", "عدد السجلات", "اسم الجدول")
            val tableWeights = floatArrayOf(0.50f, 0.18f, 0.32f)
            val tableRows = listOf(
                listOf("بطاقات الأصناف والمنتجات المسجلة", "${payload.products.size}", "الأصناف (products)"),
                listOf("وحدات القياس والعبوات المرتبطة", "${payload.productUnits.size}", "الوحدات (product_units)"),
                listOf("فواتير المبيعات والمشتريات", "${payload.invoices.size}", "الفواتير (invoices)"),
                listOf("تفاصيل بنود الفواتير", "${payload.invoiceItems.size}", "بنود الفواتير (invoice_items)"),
                listOf("حركات الصندوق والنقدية", "${payload.cashTransactions.size}", "الصندوق (cash_transactions)"),
                listOf("الزبائن والموردون وأرصدتهم", "${payload.parties.size}", "الأطراف (parties)"),
                listOf("سندات تحصيل وسداد الديون", "${payload.debtPayments.size}", "دفعات الديون (debt_payments)"),
                listOf("سجل المصروفات التشغيلية", "${payload.expenses.size}", "المصاريف (expenses)"),
                listOf("قيود حركة المخزون والجرد", "${payload.stockMovements.size}", "حركة المخزون (stock_movements)"),
                listOf("فواتير المرتجعات", "${payload.returns.size}", "المرتجعات (returns)"),
                listOf("القيود المحاسبية اليومية", "${payload.journalEntries.size}", "القيود (journal_entries)"),
                listOf("الموظفون وصلاحياتهم", "${payload.staffUsers.size}", "الموظفون (staff_users)"),
                listOf("سجل تدقيق العمليات", "${payload.auditLogs.size}", "التدقيق (audit_logs)")
            )
            writer.drawTable(tableHeaders, tableWeights, tableRows)
        }

        // 3. Sales Invoices Section
        if (scope == PdfExportScope.FULL_ALL || scope == PdfExportScope.SALES_ONLY || scope == PdfExportScope.DATABASE_SNAPSHOT) {
            val salesList = payload.invoices
                .filter { it.invoiceType == InvoiceType.SALE }
                .sortedByDescending { it.invoiceDateMs }
            writer.drawSectionBanner("سجل فواتير المبيعات (${salesList.size} فاتورة)")
            if (salesList.isEmpty()) {
                writer.drawInfoNote("لا توجد فواتير مبيعات مسجلة في قاعدة البيانات حتى الآن.")
            } else {
                val headers = listOf("الحالة", "المتبقي", "المدفوع", "الصافي", "الزبون", "التاريخ", "رقم الفاتورة")
                val weights = floatArrayOf(0.12f, 0.14f, 0.14f, 0.15f, 0.19f, 0.13f, 0.13f)
                val rows = salesList.map { inv ->
                    val statusTag = if (inv.status == InvoiceStatus.CANCELLED) "ملغاة" else ArabicFormatters.paymentMethodLabel(inv.paymentMethod)
                    listOf(
                        statusTag,
                        ArabicFormatters.formatNumber(inv.remainingAmount),
                        ArabicFormatters.formatNumber(inv.paidAmount),
                        ArabicFormatters.formatMoney(inv.netTotal, cur),
                        inv.partyName,
                        ArabicFormatters.formatDate(inv.invoiceDateMs, dateFmt),
                        inv.invoiceNumber
                    )
                }
                writer.drawTable(headers, weights, rows)

                // Detailed invoice line items for posted sales
                val lineRows = mutableListOf<List<String>>()
                salesList.forEach { inv ->
                    val items = itemsByInvoiceId[inv.id].orEmpty()
                    items.forEach { item ->
                        lineRows += listOf(
                            ArabicFormatters.formatMoney(item.lineTotal, cur),
                            ArabicFormatters.formatNumber(item.unitPrice),
                            "${ArabicFormatters.formatNumber(item.quantity)} ${item.unitName}",
                            item.productName,
                            inv.invoiceNumber
                        )
                    }
                }
                if (lineRows.isNotEmpty()) {
                    writer.drawSectionBanner("تفاصيل بنود المبيعات المباعة (${lineRows.size} بند)")
                    writer.drawTable(
                        headers = listOf("الإجمالي", "السعر", "الكمية", "الصنف", "الفاتورة"),
                        colWeights = floatArrayOf(0.18f, 0.14f, 0.16f, 0.36f, 0.16f),
                        rows = lineRows
                    )
                }
            }
        }

        // 4. Purchase Invoices Section
        if (scope != PdfExportScope.SALES_ONLY) {
            val purchasesList = payload.invoices
                .filter { it.invoiceType == InvoiceType.PURCHASE }
                .sortedByDescending { it.invoiceDateMs }
            writer.drawSectionBanner("سجل فواتير المشتريات (${purchasesList.size} فاتورة)")
            if (purchasesList.isEmpty()) {
                writer.drawInfoNote("لا توجد فواتير مشتريات مسجلة.")
            } else {
                val headers = listOf("الحالة", "المتبقي", "المدفوع", "الصافي", "المورد", "التاريخ", "رقم الفاتورة")
                val weights = floatArrayOf(0.12f, 0.14f, 0.14f, 0.15f, 0.19f, 0.13f, 0.13f)
                val rows = purchasesList.map { inv ->
                    val statusTag = if (inv.status == InvoiceStatus.CANCELLED) "ملغاة" else ArabicFormatters.paymentMethodLabel(inv.paymentMethod)
                    listOf(
                        statusTag,
                        ArabicFormatters.formatNumber(inv.remainingAmount),
                        ArabicFormatters.formatNumber(inv.paidAmount),
                        ArabicFormatters.formatMoney(inv.netTotal, cur),
                        inv.partyName,
                        ArabicFormatters.formatDate(inv.invoiceDateMs, dateFmt),
                        inv.invoiceNumber
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 5. Financial Operations: Cashbox Transactions
        if (scope != PdfExportScope.SALES_ONLY) {
            val cashList = payload.cashTransactions.sortedByDescending { it.occurredAtMs }
            writer.drawSectionBanner("سجل عمليات الصندوق والنقدية (${cashList.size} حركة)")
            if (cashList.isEmpty()) {
                writer.drawInfoNote("لا توجد حركات مالية مسجلة في الصندوق.")
            } else {
                val headers = listOf("الموظف", "الحساب", "البيان", "المبلغ", "النوع", "التاريخ")
                val weights = floatArrayOf(0.14f, 0.15f, 0.27f, 0.15f, 0.15f, 0.14f)
                val rows = cashList.map { c ->
                    val sign = if (c.amountSigned >= 0) "+" else ""
                    listOf(
                        c.staffName,
                        c.accountName,
                        c.description.ifBlank { "—" },
                        "$sign${ArabicFormatters.formatNumber(c.amountSigned)}",
                        ArabicFormatters.cashTxTypeLabel(c.txType),
                        ArabicFormatters.formatDateTime(c.occurredAtMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 6. Expenses & Debt Payments
        if (scope != PdfExportScope.SALES_ONLY) {
            val expList = payload.expenses.sortedByDescending { it.expenseDateMs }
            writer.drawSectionBanner("سجل المصروفات التشغيلية (${expList.size} مصروف)")
            if (expList.isEmpty()) {
                writer.drawInfoNote("لا توجد مصروفات مسجلة.")
            } else {
                val headers = listOf("الموظف", "الدفع", "الوصف", "المبلغ", "التصنيف", "التاريخ")
                val weights = floatArrayOf(0.14f, 0.11f, 0.29f, 0.16f, 0.16f, 0.14f)
                val rows = expList.map { e ->
                    listOf(
                        e.staffName,
                        ArabicFormatters.paymentMethodLabel(e.paymentMethod),
                        e.description.ifBlank { "—" },
                        ArabicFormatters.formatMoney(e.amount, cur),
                        e.category,
                        ArabicFormatters.formatDate(e.expenseDateMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        val debtList = payload.debtPayments.sortedByDescending { it.paymentDateMs }
        if (debtList.isNotEmpty() || scope == PdfExportScope.OPERATIONS_ONLY || scope == PdfExportScope.FULL_ALL) {
            val filteredDebts = if (scope == PdfExportScope.SALES_ONLY) {
                debtList.filter { it.partyType == PartyType.CUSTOMER }
            } else {
                debtList
            }
            writer.drawSectionBanner("سندات دفعات وتحصيل الديون (${filteredDebts.size} سند)")
            if (filteredDebts.isEmpty()) {
                writer.drawInfoNote("لا توجد دفعات ديون مسجلة.")
            } else {
                val headers = listOf("الموظف", "ملاحظات", "المبلغ", "النوع", "الطرف", "التاريخ")
                val weights = floatArrayOf(0.14f, 0.24f, 0.16f, 0.13f, 0.19f, 0.14f)
                val rows = filteredDebts.map { d ->
                    listOf(
                        d.staffName,
                        d.notes.ifBlank { "—" },
                        ArabicFormatters.formatMoney(d.amount, cur),
                        if (d.partyType == PartyType.CUSTOMER) "تحصيل زبون" else "سداد مورد",
                        d.partyName,
                        ArabicFormatters.formatDate(d.paymentDateMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 7. Parties (Customers & Suppliers)
        val partiesList = if (scope == PdfExportScope.SALES_ONLY) {
            payload.parties.filter { it.partyType == PartyType.CUSTOMER }
        } else {
            payload.parties
        }
        if (scope != PdfExportScope.OPERATIONS_ONLY) {
            writer.drawSectionBanner("دليل الزبائن والموردين والأرصدة (${partiesList.size} طرف)")
            if (partiesList.isEmpty()) {
                writer.drawInfoNote("لا يوجد زبائن أو موردون مسجلون.")
            } else {
                val headers = listOf("الرصيد المتبقي", "المدفوع", "الإجمالي", "الهاتف", "النوع", "الاسم")
                val weights = floatArrayOf(0.16f, 0.15f, 0.15f, 0.16f, 0.12f, 0.26f)
                val rows = partiesList.map { pt ->
                    listOf(
                        ArabicFormatters.formatMoney(pt.balanceDue, cur),
                        ArabicFormatters.formatNumber(pt.paidAmount),
                        ArabicFormatters.formatNumber(pt.totalAmount),
                        pt.phone.ifBlank { "—" },
                        if (pt.partyType == PartyType.CUSTOMER) "زبون" else "مورد",
                        pt.name
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 8. Inventory Catalog (Products)
        if (scope == PdfExportScope.FULL_ALL || scope == PdfExportScope.DATABASE_SNAPSHOT) {
            writer.drawSectionBanner("قاعدة بيانات الأصناف والمخزون (${payload.products.size} صنف)")
            if (payload.products.isEmpty()) {
                writer.drawInfoNote("لا توجد أصناف مسجلة في المخزون.")
            } else if (includeProfitsAndCosts) {
                val headers = listOf("سعر البيع", "متوسط التكلفة", "الكمية", "الوحدة", "التصنيف", "اسم الصنف")
                val weights = floatArrayOf(0.14f, 0.14f, 0.13f, 0.11f, 0.17f, 0.31f)
                val rows = payload.products.map { p ->
                    listOf(
                        ArabicFormatters.formatNumber(p.sellingPrice),
                        ArabicFormatters.formatNumber(p.averageCost),
                        ArabicFormatters.formatNumber(p.quantity),
                        p.baseUnit,
                        p.category,
                        if (p.isArchived) "${p.name} [مؤرشف]" else p.name
                    )
                }
                writer.drawTable(headers, weights, rows)
            } else {
                val headers = listOf("سعر البيع", "الكمية", "الوحدة", "التصنيف", "اسم الصنف")
                val weights = floatArrayOf(0.16f, 0.15f, 0.13f, 0.21f, 0.35f)
                val rows = payload.products.map { p ->
                    listOf(
                        ArabicFormatters.formatNumber(p.sellingPrice),
                        ArabicFormatters.formatNumber(p.quantity),
                        p.baseUnit,
                        p.category,
                        if (p.isArchived) "${p.name} [مؤرشف]" else p.name
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 9. Stock Movements & Returns
        if (scope == PdfExportScope.FULL_ALL || scope == PdfExportScope.OPERATIONS_ONLY || scope == PdfExportScope.DATABASE_SNAPSHOT) {
            val movList = payload.stockMovements.sortedByDescending { it.occurredAtMs }
            if (movList.isNotEmpty()) {
                writer.drawSectionBanner("سجل حركات المخزون (${movList.size} حركة)")
                val headers = listOf("السبب", "الرصيد بعد", "التغير", "النوع", "الصنف", "التاريخ")
                val weights = floatArrayOf(0.24f, 0.12f, 0.11f, 0.15f, 0.24f, 0.14f)
                val rows = movList.map { m ->
                    val sign = if (m.quantityDelta > 0) "+" else ""
                    listOf(
                        m.reason.ifBlank { "—" },
                        ArabicFormatters.formatNumber(m.balanceAfter),
                        "$sign${ArabicFormatters.formatNumber(m.quantityDelta)}",
                        ArabicFormatters.movementTypeLabel(m.movementType),
                        m.productName,
                        ArabicFormatters.formatDate(m.occurredAtMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }

            if (payload.returns.isNotEmpty()) {
                writer.drawSectionBanner("سجل المرتجعات (${payload.returns.size} مرتجع)")
                val headers = listOf("السبب", "المبلغ", "الكمية", "الصنف", "النوع", "التاريخ")
                val weights = floatArrayOf(0.22f, 0.15f, 0.12f, 0.23f, 0.15f, 0.13f)
                val rows = payload.returns.sortedByDescending { it.returnDateMs }.map { r ->
                    listOf(
                        r.reason.ifBlank { "—" },
                        ArabicFormatters.formatMoney(r.totalRefundAmount, cur),
                        "${ArabicFormatters.formatNumber(r.returnedQty)} ${r.unitName}",
                        r.productName,
                        ArabicFormatters.returnTypeLabel(r.returnType),
                        ArabicFormatters.formatDate(r.returnDateMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        // 10. Staff & Audit Logs (never prints PIN hashes!)
        if (scope == PdfExportScope.FULL_ALL || scope == PdfExportScope.OPERATIONS_ONLY || scope == PdfExportScope.DATABASE_SNAPSHOT) {
            if (scope != PdfExportScope.OPERATIONS_ONLY && payload.staffUsers.isNotEmpty()) {
                writer.drawSectionBanner("فريق العمل والصلاحيات (${payload.staffUsers.size} مستخدم)")
                val headers = listOf("الحالة", "إدارة المخزون", "عرض الأرباح", "الدور الوظيفي", "الاسم")
                val weights = floatArrayOf(0.16f, 0.18f, 0.18f, 0.22f, 0.26f)
                val rows = payload.staffUsers.map { u ->
                    listOf(
                        if (u.isActive) "نشط" else "معطل",
                        if (u.canManageInventory) "نعم" else "لا",
                        if (u.canViewProfits) "نعم" else "لا",
                        ArabicFormatters.staffRoleLabel(u.role),
                        u.name
                    )
                }
                writer.drawTable(headers, weights, rows)
            }

            val audits = payload.auditLogs.sortedByDescending { it.occurredAtMs }
            writer.drawSectionBanner("سجل التدقيق والعمليات (${audits.size} عملية)")
            if (audits.isEmpty()) {
                writer.drawInfoNote("لا توجد عمليات مسجلة في سجل التدقيق.")
            } else {
                val headers = listOf("الموظف", "التفاصيل", "العملية", "التاريخ والوقت")
                val weights = floatArrayOf(0.16f, 0.42f, 0.24f, 0.18f)
                val rows = audits.map { a ->
                    listOf(
                        a.staffName,
                        a.details.ifBlank { "${a.entityType} #${a.entityId}" },
                        a.action,
                        ArabicFormatters.formatDateTime(a.occurredAtMs, dateFmt)
                    )
                }
                writer.drawTable(headers, weights, rows)
            }
        }

        val pageCount = writer.finishDocument()
        FileOutputStream(outFile).use { backend.writeToAndClose(it) }

        return PdfExportResult(
            file = outFile,
            pageCount = pageCount,
            totalRecords = dbRecordCount,
            fileSizeBytes = outFile.length()
        )
    }

    fun copyPdfToUri(context: Context, pdfFile: File, destinationUri: Uri) {
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            pdfFile.inputStream().use { input ->
                input.copyTo(out)
            }
            out.flush()
        } ?: error("تعذر فتح مسار حفظ ملف PDF على الجهاز")
    }

    private class PaginatedPdfWriter(
        private val backend: PdfDocumentBackend,
        private val storeName: String,
        private val managerName: String,
        private val scopeTitle: String,
        private val generatedAtStr: String,
        private val actingStaffName: String
    ) {
        private var currentPage: PdfPageHandle? = null
        private var canvas: Canvas? = null
        private var pageNumber = 0
        private var y = TOP_CONTENT_Y

        private val headerTitlePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 15.5f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        private val headerSubPaint = TextPaint().apply {
            color = Color.rgb(226, 232, 240)
            textSize = 9.5f
            isAntiAlias = true
        }
        private val sectionPaint = TextPaint().apply {
            color = navy
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        private val kpiLabelPaint = TextPaint().apply {
            color = textMuted
            textSize = 9f
            isAntiAlias = true
        }
        private val kpiValuePaint = TextPaint().apply {
            color = navy
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        private val tableHeaderTextPaint = TextPaint().apply {
            color = Color.rgb(245, 215, 130)
            textSize = 9f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        private val tableCellPaint = TextPaint().apply {
            color = textDark
            textSize = 8.5f
            isAntiAlias = true
        }
        private val footerPaint = TextPaint().apply {
            color = textMuted
            textSize = 8.5f
            isAntiAlias = true
        }

        fun startFirstPage() {
            openNewPage()
        }

        fun finishDocument(): Int {
            closeCurrentPage()
            return pageNumber
        }

        private fun openNewPage() {
            closeCurrentPage()
            pageNumber += 1
            val page = backend.startPage(PAGE_W, PAGE_H, pageNumber)
            currentPage = page
            val c = page.canvas
            canvas = c

            // Clean white sheet
            c.drawRect(0f, 0f, PAGE_W.toFloat(), PAGE_H.toFloat(), Paint().apply { color = Color.WHITE })

            // Top Branded Navy + Gold Header
            c.drawRect(0f, 0f, PAGE_W.toFloat(), 82f, Paint().apply { color = navy })
            c.drawRect(0f, 79f, PAGE_W.toFloat(), 83f, Paint().apply { color = gold })

            drawRtlStaticText(
                c = c,
                text = "$storeName — $scopeTitle",
                rightX = PAGE_W - MARGIN_X,
                topY = 14f,
                width = CONTENT_W.toInt(),
                paint = headerTitlePaint,
                maxLines = 1
            )
            drawRtlStaticText(
                c = c,
                text = "التاريخ: $generatedAtStr  |  الإدارة: $managerName  |  المستخدم: ${actingStaffName.ifBlank { "الإدارة" }}",
                rightX = PAGE_W - MARGIN_X,
                topY = 44f,
                width = CONTENT_W.toInt(),
                paint = headerSubPaint,
                maxLines = 2
            )

            // Footer Bar
            c.drawLine(MARGIN_X, 804f, PAGE_W - MARGIN_X, 804f, Paint().apply { color = gold; strokeWidth = 1f })
            c.drawText(
                "صفحة $pageNumber",
                MARGIN_X,
                821f,
                Paint(footerPaint).apply { textAlign = Paint.Align.LEFT; typeface = Typeface.DEFAULT_BOLD; color = navy }
            )
            drawRtlStaticText(
                c = c,
                text = "$storeName • نسخة أرشيفية بصيغة PDF",
                rightX = PAGE_W - MARGIN_X,
                topY = 810f,
                width = 360,
                paint = footerPaint,
                maxLines = 1
            )

            y = TOP_CONTENT_Y
        }

        private fun closeCurrentPage() {
            currentPage?.let { backend.finishPage(it) }
            currentPage = null
            canvas = null
        }

        private fun ensureSpace(requiredHeight: Float): Boolean {
            if (y + requiredHeight > BOTTOM_SAFE_Y) {
                openNewPage()
                return true
            }
            return false
        }

        fun drawSectionBanner(title: String) {
            ensureSpace(34f)
            val c = canvas ?: return
            val rect = RectF(MARGIN_X, y, PAGE_W - MARGIN_X, y + 24f)
            c.drawRoundRect(rect, 5f, 5f, Paint().apply { color = goldSoft })
            c.drawRect(PAGE_W - MARGIN_X - 4f, y, PAGE_W - MARGIN_X, y + 24f, Paint().apply { color = gold })
            drawRtlStaticText(
                c = c,
                text = title,
                rightX = PAGE_W - MARGIN_X - 10f,
                topY = y + 4.5f,
                width = (CONTENT_W - 18f).toInt(),
                paint = sectionPaint,
                maxLines = 1
            )
            y += 30f
        }

        fun drawInfoNote(note: String) {
            ensureSpace(24f)
            val c = canvas ?: return
            drawRtlStaticText(
                c = c,
                text = note,
                rightX = PAGE_W - MARGIN_X - 6f,
                topY = y,
                width = (CONTENT_W - 12f).toInt(),
                paint = kpiLabelPaint,
                maxLines = 2
            )
            y += 22f
        }

        fun drawKpiGrid(items: List<Pair<String, String>>) {
            val cols = 2
            val gap = 8f
            val boxW = (CONTENT_W - gap) / cols
            val boxH = 40f
            val pairs = items.chunked(cols)
            pairs.forEach { rowItems ->
                ensureSpace(boxH + 6f)
                val c = canvas ?: return
                rowItems.forEachIndexed { idx, (lbl, value) ->
                    // RTL visual order: index 0 on right, index 1 on left
                    val left = if (idx == 0) MARGIN_X + boxW + gap else MARGIN_X
                    val rect = RectF(left, y, left + boxW, y + boxH)
                    c.drawRoundRect(rect, 6f, 6f, Paint().apply { color = cardBg })
                    c.drawRoundRect(rect, 6f, 6f, Paint().apply { color = borderGray; style = Paint.Style.STROKE; strokeWidth = 0.8f })
                    drawRtlStaticText(c, lbl, left + boxW - 8f, y + 5f, (boxW - 16f).toInt(), kpiLabelPaint, 1)
                    val valColor = when {
                        lbl.contains("المبيعات") || lbl.contains("المحصّل") -> profitGreen
                        lbl.contains("المصاريف") || lbl.contains("علينا") -> lossRed
                        else -> navy
                    }
                    val vPaint = TextPaint(kpiValuePaint).apply { color = valColor }
                    drawRtlStaticText(c, value, left + boxW - 8f, y + 19f, (boxW - 16f).toInt(), vPaint, 1)
                }
                y += boxH + 6f
            }
            y += 6f
        }

        fun drawTable(
            headers: List<String>,
            colWeights: FloatArray,
            rows: List<List<String>>
        ) {
            val colWidths = FloatArray(colWeights.size) { i -> CONTENT_W * colWeights[i] }
            val headerH = 22f

            fun drawHeaderRow() {
                val c = canvas ?: return
                c.drawRect(MARGIN_X, y, PAGE_W - MARGIN_X, y + headerH, Paint().apply { color = navyMid })
                var cx = MARGIN_X
                for (i in headers.indices) {
                    val cw = colWidths[i]
                    drawCenteredStaticText(
                        c = c,
                        text = headers[i],
                        leftX = cx + 2f,
                        topY = y + 4.5f,
                        width = (cw - 4f).coerceAtLeast(10f).toInt(),
                        paint = tableHeaderTextPaint,
                        maxLines = 1
                    )
                    if (i > 0) {
                        c.drawLine(cx, y, cx, y + headerH, Paint().apply { color = gold; strokeWidth = 0.7f })
                    }
                    cx += cw
                }
                y += headerH
            }

            ensureSpace(headerH + 22f)
            drawHeaderRow()

            val gridPaint = Paint().apply { color = borderGray; strokeWidth = 0.6f; style = Paint.Style.STROKE }

            rows.forEachIndexed { rowIdx, cells ->
                // Estimate row height (up to 2 lines per cell)
                var maxLinesNeeded = 1
                for (i in cells.indices) {
                    val cw = (colWidths[i] - 6f).coerceAtLeast(12f).toInt()
                    val text = cells[i]
                    if (tableCellPaint.measureText(text) > cw) {
                        val approxLines = ceil((tableCellPaint.measureText(text) / cw).toDouble()).toInt().coerceIn(1, 2)
                        if (approxLines > maxLinesNeeded) maxLinesNeeded = approxLines
                    }
                }
                val rowH = if (maxLinesNeeded >= 2) 27f else 19f

                if (ensureSpace(rowH)) {
                    drawHeaderRow()
                }

                val c = canvas ?: return
                val bg = if (rowIdx % 2 == 0) rowLight else rowAlt
                c.drawRect(MARGIN_X, y, PAGE_W - MARGIN_X, y + rowH, Paint().apply { color = bg })
                c.drawRect(MARGIN_X, y, PAGE_W - MARGIN_X, y + rowH, gridPaint)

                var cx = MARGIN_X
                for (i in cells.indices) {
                    val cw = colWidths[i]
                    if (i > 0) {
                        c.drawLine(cx, y, cx, y + rowH, gridPaint)
                    }
                    drawRtlStaticText(
                        c = c,
                        text = cells[i],
                        rightX = cx + cw - 3f,
                        topY = y + 3.5f,
                        width = (cw - 6f).coerceAtLeast(10f).toInt(),
                        paint = tableCellPaint,
                        maxLines = 2
                    )
                    cx += cw
                }
                y += rowH
            }
            y += 10f
        }

        private fun drawRtlStaticText(
            c: Canvas,
            text: String,
            rightX: Float,
            topY: Float,
            width: Int,
            paint: TextPaint,
            maxLines: Int
        ) {
            val safeWidth = width.coerceAtLeast(12)
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            c.save()
            c.translate(rightX - safeWidth, topY)
            layout.draw(c)
            c.restore()
        }

        private fun drawCenteredStaticText(
            c: Canvas,
            text: String,
            leftX: Float,
            topY: Float,
            width: Int,
            paint: TextPaint,
            maxLines: Int
        ) {
            val safeWidth = width.coerceAtLeast(12)
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            c.save()
            c.translate(leftX, topY)
            layout.draw(c)
            c.restore()
        }
    }
}
