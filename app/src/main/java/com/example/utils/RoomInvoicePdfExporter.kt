package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.AccountingRecordDao
import com.example.data.local.PurchaseEntity
import com.example.data.local.SaleEntity
import com.example.data.local.StoreSettingsEntity
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale

data class RoomPdfExportResult(
    val file: File,
    val pageCount: Int,
    val salesCount: Int,
    val purchasesCount: Int,
    val fileSizeBytes: Long
)

/**
 * Programmatic PDFBox-Android exporter that formats Sales ([SaleEntity]) and Purchases ([PurchaseEntity])
 * stored in Room Database ([AccountingRecordDao]) into clean, print-ready A4 PDF documents
 * with full Arabic RTL shaping.
 */
object RoomInvoicePdfExporter {

    private const val A4_WIDTH_PT = 595f
    private const val A4_HEIGHT_PT = 842f
    private const val RENDER_SCALE = 2f // 1190 x 1684 crisp print canvas per A4 page
    private const val MARGIN_X = 28f
    private const val CONTENT_W = A4_WIDTH_PT - (MARGIN_X * 2f)
    private const val HEADER_BOTTOM_Y = 104f
    private const val FOOTER_SAFE_Y = 790f

    private val navyDark = Color.rgb(10, 38, 60)
    private val navyMid = Color.rgb(22, 58, 92)
    private val copper = Color.rgb(180, 98, 44)
    private val paperBg = Color.rgb(252, 251, 248)
    private val cardLight = Color.rgb(245, 248, 252)
    private val altRowBg = Color.rgb(241, 245, 250)
    private val borderColor = Color.rgb(198, 210, 224)
    private val textDark = Color.rgb(15, 23, 42)
    private val textMuted = Color.rgb(71, 85, 105)
    private val profitGreen = Color.rgb(21, 128, 61)
    private val purchaseAmber = Color.rgb(180, 83, 9)

    interface RoomPdfBackend {
        fun addBitmapPage(bitmap: Bitmap)
        fun saveAndClose(outFile: File, title: String, author: String)
    }

    private class PdfBoxAndroidBackend(
        private val context: Context
    ) : RoomPdfBackend {
        private val document: PDDocument

        init {
            runCatching { PDFBoxResourceLoader.init(context.applicationContext) }
            document = PDDocument()
        }

        override fun addBitmapPage(bitmap: Bitmap) {
            val page = PDPage(PDRectangle.A4)
            document.addPage(page)
            val pdImage = LosslessFactory.createFromImage(document, bitmap)
            PDPageContentStream(document, page).use { stream ->
                stream.drawImage(pdImage, 0f, 0f, PDRectangle.A4.width, PDRectangle.A4.height)
            }
        }

        override fun saveAndClose(outFile: File, title: String, author: String) {
            try {
                document.documentInformation.apply {
                    this.title = title
                    this.author = author
                    this.creator = "Al-Mamo Hardware Accounting ERP (PDFBox-Android)"
                    this.creationDate = Calendar.getInstance()
                }
                FileOutputStream(outFile).use { fos ->
                    document.save(fos)
                }
            } finally {
                document.close()
            }
        }
    }

    private data class ExportFonts(
        val titleBold: Typeface,
        val headingBold: Typeface,
        val bodyRegular: Typeface,
        val bodyBold: Typeface
    )

    private fun loadFonts(context: Context): ExportFonts {
        val reem = runCatching { ResourcesCompat.getFont(context, R.font.reem_kufi) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        val cairo = runCatching { ResourcesCompat.getFont(context, R.font.cairo) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        val ibm = runCatching { ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic) }.getOrNull() ?: Typeface.DEFAULT
        return ExportFonts(
            titleBold = Typeface.create(reem, Typeface.BOLD),
            headingBold = Typeface.create(cairo, Typeface.BOLD),
            bodyRegular = Typeface.create(ibm, Typeface.NORMAL),
            bodyBold = Typeface.create(ibm, Typeface.BOLD)
        )
    }

    /**
     * Queries Room [AccountingRecordDao] directly and exports Sales & Purchases invoices to a print-ready PDF via PDFBox.
     */
    suspend fun exportRoomRecordsToPdf(
        context: Context,
        recordDao: AccountingRecordDao,
        settings: StoreSettingsEntity,
        includeSales: Boolean = true,
        includePurchases: Boolean = true,
        outputFile: File? = null
    ): RoomPdfExportResult {
        val sales = if (includeSales) recordDao.getAllSales() else emptyList()
        val purchases = if (includePurchases) recordDao.getAllPurchases() else emptyList()
        val title = when {
            includeSales && includePurchases -> "سجل فواتير المبيعات والمشتريات (Room PDF)"
            includeSales -> "فواتير المبيعات المخزنة (Room PDF)"
            else -> "فواتير المشتريات المخزنة (Room PDF)"
        }
        return exportRoomSalesAndPurchasesToPdf(
            context = context,
            sales = sales,
            purchases = purchases,
            settings = settings,
            title = title,
            outputFile = outputFile
        )
    }

    fun exportSingleSaleRecordToPdf(
        context: Context,
        sale: SaleEntity,
        settings: StoreSettingsEntity,
        outputFile: File? = null
    ): RoomPdfExportResult {
        val target = outputFile ?: defaultOutputFile(context, "room_sale_${sanitizeFilePart(sale.saleNumber)}")
        return exportRoomSalesAndPurchasesToPdf(
            context = context,
            sales = listOf(sale),
            purchases = emptyList(),
            settings = settings,
            title = "فاتورة مبيعات رقم ${sale.saleNumber}",
            outputFile = target
        )
    }

    fun exportSinglePurchaseRecordToPdf(
        context: Context,
        purchase: PurchaseEntity,
        settings: StoreSettingsEntity,
        outputFile: File? = null
    ): RoomPdfExportResult {
        val target = outputFile ?: defaultOutputFile(context, "room_purchase_${sanitizeFilePart(purchase.purchaseNumber)}")
        return exportRoomSalesAndPurchasesToPdf(
            context = context,
            sales = emptyList(),
            purchases = listOf(purchase),
            settings = settings,
            title = "فاتورة مشتريات رقم ${purchase.purchaseNumber}",
            outputFile = target
        )
    }

    fun exportRoomSalesAndPurchasesToPdf(
        context: Context,
        sales: List<SaleEntity>,
        purchases: List<PurchaseEntity>,
        settings: StoreSettingsEntity,
        title: String = "سجل فواتير المبيعات والمشتريات (Room Database)",
        outputFile: File? = null,
        backend: RoomPdfBackend = PdfBoxAndroidBackend(context)
    ): RoomPdfExportResult {
        val outFile = outputFile ?: defaultOutputFile(context, "mamo_room_invoices")
        outFile.parentFile?.mkdirs()

        val fonts = loadFonts(context)
        val cur = settings.currencySymbol.ifBlank { "ل.س" }
        val datePattern = settings.dateFormatPattern.ifBlank { "yyyy/MM/dd HH:mm" }
        val storeName = settings.storeName.trim().ifBlank { "متجر خردوات المامو" }
        val managerName = settings.managerName.trim().ifBlank { "أحمد نوار المامو" }
        val generatedStr = ArabicFormatters.formatDateTime(System.currentTimeMillis(), datePattern)

        val writer = PdfBoxBitmapPageWriter(
            backend = backend,
            fonts = fonts,
            storeName = storeName,
            managerName = managerName,
            documentTitle = title,
            generatedAt = generatedStr
        )

        writer.beginFirstPage()

        // Summary Strip
        val totalSalesAmount = sales.sumOf { it.netTotal }
        val totalSalesPaid = sales.sumOf { it.paidAmount }
        val totalPurchasesAmount = purchases.sumOf { it.totalAmount }
        val totalPurchasesPaid = purchases.sumOf { it.paidAmount }

        writer.drawSummaryCards(
            salesCount = sales.size,
            salesTotal = ArabicFormatters.formatMoney(totalSalesAmount, cur),
            salesPaid = ArabicFormatters.formatMoney(totalSalesPaid, cur),
            purchasesCount = purchases.size,
            purchasesTotal = ArabicFormatters.formatMoney(totalPurchasesAmount, cur),
            purchasesPaid = ArabicFormatters.formatMoney(totalPurchasesPaid, cur)
        )

        // Sales Table Section
        if (sales.isNotEmpty() || purchases.isEmpty()) {
            writer.drawSectionHeader(
                title = "1) فواتير وسجلات المبيعات (${sales.size})",
                accentColor = profitGreen
            )
            if (sales.isEmpty()) {
                writer.drawEmptyNotice("لا توجد فواتير مبيعات مخزنة في قاعدة البيانات حالياً.")
            } else {
                val saleColumns = listOf(
                    TableCol("رقم الفاتورة", 0.14f),
                    TableCol("العميل", 0.18f),
                    TableCol("الصنف والكمية", 0.23f),
                    TableCol("الإجمالي", 0.14f),
                    TableCol("المدفوع / المتبقي", 0.17f),
                    TableCol("التاريخ والحالة", 0.14f)
                )
                writer.drawTableHeader(saleColumns)
                sales.forEachIndexed { idx, sale ->
                    val statusTag = if (sale.remainingAmount > 0.01) "آجل جزئي" else "مدفوع"
                    val cells = listOf(
                        sale.saleNumber,
                        sale.customerName.ifBlank { "عميل نقدي" },
                        "${sale.productName} (${ArabicFormatters.formatNumber(sale.quantity)} × ${ArabicFormatters.formatNumber(sale.unitPrice)})",
                        ArabicFormatters.formatMoney(sale.netTotal, cur),
                        "${ArabicFormatters.formatNumber(sale.paidAmount)} / ${ArabicFormatters.formatNumber(sale.remainingAmount)}",
                        "${ArabicFormatters.formatDateTime(sale.saleDateMs, "yyyy/MM/dd")}\n$statusTag"
                    )
                    writer.drawTableRow(saleColumns, cells, isAlt = idx % 2 == 1)
                }
                writer.drawTotalsBar(
                    label = "إجمالي المبيعات (${sales.size} فواتير)",
                    totalText = ArabicFormatters.formatMoney(totalSalesAmount, cur),
                    paidText = "المقبوض: ${ArabicFormatters.formatMoney(totalSalesPaid, cur)}",
                    remainingText = "المتبقي: ${ArabicFormatters.formatMoney(sales.sumOf { it.remainingAmount }, cur)}",
                    accent = profitGreen
                )
            }
        }

        // Purchases Table Section
        if (purchases.isNotEmpty()) {
            writer.drawSectionHeader(
                title = "2) فواتير وسجلات المشتريات (${purchases.size})",
                accentColor = purchaseAmber
            )
            val purchaseColumns = listOf(
                TableCol("رقم الشراء", 0.14f),
                TableCol("المورد", 0.18f),
                TableCol("الصنف والكمية", 0.23f),
                TableCol("الإجمالي", 0.14f),
                TableCol("المدفوع / المتبقي", 0.17f),
                TableCol("التاريخ والدفع", 0.14f)
            )
            writer.drawTableHeader(purchaseColumns)
            purchases.forEachIndexed { idx, pur ->
                val cells = listOf(
                    pur.purchaseNumber,
                    pur.supplierName.ifBlank { "مورد عام" },
                    "${pur.productName} (${ArabicFormatters.formatNumber(pur.quantity)} × ${ArabicFormatters.formatNumber(pur.unitCost)})",
                    ArabicFormatters.formatMoney(pur.totalAmount, cur),
                    "${ArabicFormatters.formatNumber(pur.paidAmount)} / ${ArabicFormatters.formatNumber(pur.remainingAmount)}",
                    "${ArabicFormatters.formatDateTime(pur.purchaseDateMs, "yyyy/MM/dd")}\n${ArabicFormatters.paymentMethodLabel(pur.paymentMethod)}"
                )
                writer.drawTableRow(purchaseColumns, cells, isAlt = idx % 2 == 1)
            }
            writer.drawTotalsBar(
                label = "إجمالي المشتريات (${purchases.size} فواتير)",
                totalText = ArabicFormatters.formatMoney(totalPurchasesAmount, cur),
                paidText = "المدفوع: ${ArabicFormatters.formatMoney(totalPurchasesPaid, cur)}",
                remainingText = "المتبقي للموردين: ${ArabicFormatters.formatMoney(purchases.sumOf { it.remainingAmount }, cur)}",
                accent = purchaseAmber
            )
        }

        // Footer Signature / Print Notes
        writer.drawPrintSignatureBlock(settings)

        val pageCount = writer.finishAllAndSave(outFile, title, storeName)
        val sizeBytes = if (outFile.exists()) outFile.length() else 0L
        return RoomPdfExportResult(
            file = outFile,
            pageCount = pageCount,
            salesCount = sales.size,
            purchasesCount = purchases.size,
            fileSizeBytes = sizeBytes
        )
    }

    fun copyPdfToUri(context: Context, pdfFile: File, uri: Uri) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            pdfFile.inputStream().use { input -> input.copyTo(out) }
        } ?: error("تعذر حفظ ملف PDF في المسار المحدد")
    }

    private fun defaultOutputFile(context: Context, prefix: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        return File(dir, "${prefix}_${System.currentTimeMillis()}.pdf")
    }

    private fun sanitizeFilePart(raw: String): String =
        raw.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").ifBlank { "invoice" }

    private data class TableCol(
        val title: String,
        val weight: Float
    )

    private class PdfBoxBitmapPageWriter(
        private val backend: RoomPdfBackend,
        private val fonts: ExportFonts,
        private val storeName: String,
        private val managerName: String,
        private val documentTitle: String,
        private val generatedAt: String
    ) {
        private val bmpW = (A4_WIDTH_PT * RENDER_SCALE).toInt()
        private val bmpH = (A4_HEIGHT_PT * RENDER_SCALE).toInt()
        private var currentBitmap: Bitmap? = null
        private var canvas: Canvas? = null
        private var pageNumber = 0
        private var cursorY = HEADER_BOTTOM_Y

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }

        fun beginFirstPage() {
            startNewPage()
        }

        private fun flushCurrentPage() {
            val bmp = currentBitmap ?: return
            drawPageFooter(pageNumber)
            backend.addBitmapPage(bmp)
            bmp.recycle()
            currentBitmap = null
            canvas = null
        }

        private fun startNewPage() {
            if (currentBitmap != null) {
                flushCurrentPage()
            }
            pageNumber++
            val bmp = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            c.scale(RENDER_SCALE, RENDER_SCALE)
            currentBitmap = bmp
            canvas = c

            // Paper backdrop
            fillPaint.color = paperBg
            c.drawRect(0f, 0f, A4_WIDTH_PT, A4_HEIGHT_PT, fillPaint)

            // Official top header banner
            fillPaint.color = navyDark
            c.drawRect(0f, 0f, A4_WIDTH_PT, 76f, fillPaint)
            fillPaint.color = copper
            c.drawRect(0f, 76f, A4_WIDTH_PT, 80f, fillPaint)

            drawAlignedText(
                c = c,
                text = storeName,
                x = A4_WIDTH_PT - MARGIN_X,
                y = 28f,
                width = CONTENT_W * 0.56f,
                color = Color.WHITE,
                size = 18f,
                typeface = fonts.titleBold,
                align = Layout.Alignment.ALIGN_NORMAL
            )
            drawAlignedText(
                c = c,
                text = "بإدارة: $managerName • $documentTitle",
                x = A4_WIDTH_PT - MARGIN_X,
                y = 53f,
                width = CONTENT_W * 0.65f,
                color = Color.rgb(226, 232, 240),
                size = 9.5f,
                typeface = fonts.bodyRegular,
                align = Layout.Alignment.ALIGN_NORMAL
            )
            drawAlignedText(
                c = c,
                text = "تاريخ الطباعة: $generatedAt",
                x = MARGIN_X,
                y = 32f,
                width = CONTENT_W * 0.35f,
                color = Color.rgb(253, 224, 71),
                size = 8.5f,
                typeface = fonts.bodyBold,
                align = Layout.Alignment.ALIGN_OPPOSITE
            )

            cursorY = HEADER_BOTTOM_Y
        }

        private fun ensureSpace(neededHeight: Float, repeatHeader: (() -> Unit)? = null) {
            if (cursorY + neededHeight > FOOTER_SAFE_Y) {
                startNewPage()
                repeatHeader?.invoke()
            }
        }

        fun drawSummaryCards(
            salesCount: Int,
            salesTotal: String,
            salesPaid: String,
            purchasesCount: Int,
            purchasesTotal: String,
            purchasesPaid: String
        ) {
            val cardH = 56f
            ensureSpace(cardH + 14f)
            val c = canvas ?: return
            val halfW = (CONTENT_W - 10f) / 2f

            // Sales summary card (Right side in RTL)
            val rightRect = RectF(MARGIN_X + halfW + 10f, cursorY, MARGIN_X + CONTENT_W, cursorY + cardH)
            fillPaint.color = cardLight
            c.drawRoundRect(rightRect, 8f, 8f, fillPaint)
            strokePaint.color = profitGreen
            strokePaint.strokeWidth = 1.2f
            c.drawRoundRect(rightRect, 8f, 8f, strokePaint)
            drawTextBlock(c, "المبيعات ($salesCount فاتورة)", rightRect.left + 8f, rightRect.top + 8f, halfW - 16f, profitGreen, 9.5f, fonts.headingBold)
            drawTextBlock(c, "الإجمالي: $salesTotal", rightRect.left + 8f, rightRect.top + 24f, halfW - 16f, textDark, 10f, fonts.bodyBold)
            drawTextBlock(c, "المقبوض: $salesPaid", rightRect.left + 8f, rightRect.top + 39f, halfW - 16f, textMuted, 8.5f, fonts.bodyRegular)

            // Purchases summary card (Left side in RTL)
            val leftRect = RectF(MARGIN_X, cursorY, MARGIN_X + halfW, cursorY + cardH)
            fillPaint.color = cardLight
            c.drawRoundRect(leftRect, 8f, 8f, fillPaint)
            strokePaint.color = purchaseAmber
            strokePaint.strokeWidth = 1.2f
            c.drawRoundRect(leftRect, 8f, 8f, strokePaint)
            drawTextBlock(c, "المشتريات ($purchasesCount فاتورة)", leftRect.left + 8f, leftRect.top + 8f, halfW - 16f, purchaseAmber, 9.5f, fonts.headingBold)
            drawTextBlock(c, "الإجمالي: $purchasesTotal", leftRect.left + 8f, leftRect.top + 24f, halfW - 16f, textDark, 10f, fonts.bodyBold)
            drawTextBlock(c, "المدفوع: $purchasesPaid", leftRect.left + 8f, leftRect.top + 39f, halfW - 16f, textMuted, 8.5f, fonts.bodyRegular)

            cursorY += cardH + 14f
        }

        fun drawSectionHeader(title: String, accentColor: Int) {
            ensureSpace(34f)
            val c = canvas ?: return
            fillPaint.color = accentColor
            c.drawRect(MARGIN_X + CONTENT_W - 4f, cursorY, MARGIN_X + CONTENT_W, cursorY + 20f, fillPaint)
            drawTextBlock(c, title, MARGIN_X, cursorY + 2f, CONTENT_W - 10f, navyDark, 12.5f, fonts.headingBold)
            cursorY += 26f
        }

        fun drawEmptyNotice(msg: String) {
            ensureSpace(30f)
            val c = canvas ?: return
            val rect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_W, cursorY + 26f)
            fillPaint.color = altRowBg
            c.drawRoundRect(rect, 6f, 6f, fillPaint)
            drawTextBlock(c, msg, rect.left + 10f, rect.top + 7f, CONTENT_W - 20f, textMuted, 9.5f, fonts.bodyRegular)
            cursorY += 34f
        }

        fun drawTableHeader(columns: List<TableCol>) {
            val headerH = 24f
            ensureSpace(headerH + 22f)
            val c = canvas ?: return
            val rect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_W, cursorY + headerH)
            fillPaint.color = navyMid
            c.drawRect(rect, fillPaint)

            // Draw RTL columns from right to left
            var rightX = MARGIN_X + CONTENT_W
            columns.forEach { col ->
                val colW = CONTENT_W * col.weight
                val leftX = rightX - colW
                drawTextBlock(c, col.title, leftX + 4f, cursorY + 6f, colW - 8f, Color.WHITE, 8.5f, fonts.headingBold)
                strokePaint.color = Color.argb(90, 255, 255, 255)
                strokePaint.strokeWidth = 0.6f
                c.drawLine(leftX, cursorY, leftX, cursorY + headerH, strokePaint)
                rightX = leftX
            }
            cursorY += headerH
        }

        fun drawTableRow(columns: List<TableCol>, values: List<String>, isAlt: Boolean) {
            // Measure max text height across columns
            var maxH = 20f
            val layouts = columns.mapIndexed { i, col ->
                val colW = (CONTENT_W * col.weight) - 8f
                val text = values.getOrElse(i) { "" }
                val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textDark
                    textSize = 8f
                    typeface = if (i == 0 || i == 3) fonts.bodyBold else fonts.bodyRegular
                }
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, colW.toInt().coerceAtLeast(24))
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setIncludePad(false)
                    .build()
                maxH = maxOf(maxH, layout.height + 10f)
                layout
            }

            ensureSpace(maxH) {
                drawTableHeader(columns)
            }

            val c = canvas ?: return
            val rect = RectF(MARGIN_X, cursorY, MARGIN_X + CONTENT_W, cursorY + maxH)
            fillPaint.color = if (isAlt) altRowBg else Color.WHITE
            c.drawRect(rect, fillPaint)
            strokePaint.color = borderColor
            strokePaint.strokeWidth = 0.6f
            c.drawRect(rect, strokePaint)

            var rightX = MARGIN_X + CONTENT_W
            columns.forEachIndexed { i, col ->
                val colW = CONTENT_W * col.weight
                val leftX = rightX - colW
                val layout = layouts[i]
                c.save()
                c.translate(leftX + 4f, cursorY + 5f)
                layout.draw(c)
                c.restore()
                c.drawLine(leftX, cursorY, leftX, cursorY + maxH, strokePaint)
                rightX = leftX
            }
            cursorY += maxH
        }

        fun drawTotalsBar(
            label: String,
            totalText: String,
            paidText: String,
            remainingText: String,
            accent: Int
        ) {
            val barH = 28f
            ensureSpace(barH + 14f)
            val c = canvas ?: return
            val rect = RectF(MARGIN_X, cursorY + 4f, MARGIN_X + CONTENT_W, cursorY + 4f + barH)
            fillPaint.color = Color.rgb(238, 244, 250)
            c.drawRoundRect(rect, 5f, 5f, fillPaint)
            strokePaint.color = accent
            strokePaint.strokeWidth = 1f
            c.drawRoundRect(rect, 5f, 5f, strokePaint)

            val summaryLine = "$label   |   $totalText   |   $paidText   |   $remainingText"
            drawTextBlock(c, summaryLine, rect.left + 8f, rect.top + 8f, CONTENT_W - 16f, navyDark, 9f, fonts.headingBold)
            cursorY += barH + 16f
        }

        fun drawPrintSignatureBlock(settings: StoreSettingsEntity) {
            ensureSpace(58f)
            val c = canvas ?: return
            cursorY += 8f
            strokePaint.color = borderColor
            strokePaint.strokeWidth = 0.8f
            c.drawLine(MARGIN_X, cursorY, MARGIN_X + CONTENT_W, cursorY, strokePaint)
            cursorY += 10f

            val footerNote = settings.invoiceFooter.ifBlank { "شكراً لتعاملكم مع متجر خردوات المامو — مستند صادر آلياً من قاعدة البيانات المحلية" }
            drawTextBlock(c, footerNote, MARGIN_X, cursorY, CONTENT_W, textMuted, 8.5f, fonts.bodyRegular)
            cursorY += 24f

            drawTextBlock(c, "توقيع المحاسب / البائع: __________________", MARGIN_X + (CONTENT_W * 0.52f), cursorY, CONTENT_W * 0.46f, textDark, 8.5f, fonts.bodyBold)
            drawTextBlock(c, "توقيع الإدارة والختم: __________________", MARGIN_X, cursorY, CONTENT_W * 0.46f, textDark, 8.5f, fonts.bodyBold)
            cursorY += 20f
        }

        private fun drawPageFooter(page: Int) {
            val c = canvas ?: return
            fillPaint.color = navyDark
            c.drawRect(0f, A4_HEIGHT_PT - 26f, A4_WIDTH_PT, A4_HEIGHT_PT, fillPaint)
            drawTextBlock(
                c = c,
                text = "$storeName • تصدير الفواتير والسجلات (PDFBox Room Exporter)",
                x = MARGIN_X + 90f,
                y = A4_HEIGHT_PT - 18f,
                w = CONTENT_W - 90f,
                color = Color.rgb(203, 213, 225),
                size = 8f,
                typeface = fonts.bodyRegular
            )
            drawAlignedText(
                c = c,
                text = String.format(Locale.US, "صفحة %d", page),
                x = MARGIN_X,
                y = A4_HEIGHT_PT - 18f,
                width = 80f,
                color = Color.rgb(253, 224, 71),
                size = 8.5f,
                typeface = fonts.bodyBold,
                align = Layout.Alignment.ALIGN_OPPOSITE
            )
        }

        private fun drawTextBlock(
            c: Canvas,
            text: String,
            x: Float,
            y: Float,
            w: Float,
            color: Int,
            size: Float,
            typeface: Typeface
        ) {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                this.textSize = size
                this.typeface = typeface
            }
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, w.toInt().coerceAtLeast(20))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .build()
            c.save()
            c.translate(x, y)
            layout.draw(c)
            c.restore()
        }

        private fun drawAlignedText(
            c: Canvas,
            text: String,
            x: Float,
            y: Float,
            width: Float,
            color: Int,
            size: Float,
            typeface: Typeface,
            align: Layout.Alignment
        ) {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                this.textSize = size
                this.typeface = typeface
            }
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.toInt().coerceAtLeast(20))
                .setAlignment(align)
                .setIncludePad(false)
                .build()
            c.save()
            val startX = if (align == Layout.Alignment.ALIGN_NORMAL && x > A4_WIDTH_PT / 2f) {
                (x - width).coerceAtLeast(MARGIN_X)
            } else {
                x
            }
            c.translate(startX, y - (layout.height / 2f))
            layout.draw(c)
            c.restore()
        }

        fun finishAllAndSave(outFile: File, title: String, author: String): Int {
            flushCurrentPage()
            backend.saveAndClose(outFile, title, author)
            return pageNumber
        }
    }
}
