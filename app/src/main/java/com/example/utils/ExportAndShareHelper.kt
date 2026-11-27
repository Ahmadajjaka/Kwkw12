package com.example.utils

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.InvoiceStatus
import com.example.data.local.InvoiceType
import com.example.data.local.InvoiceWithItems
import com.example.data.local.StoreSettingsEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object ExportAndShareHelper {

    private data class InvoicePdfFonts(
        val reemKufiBold: Typeface,
        val amiriBold: Typeface,
        val amiriItalic: Typeface,
        val cairoBold: Typeface,
        val ibmRegular: Typeface,
        val ibmBold: Typeface
    )

    private fun loadPdfFonts(context: Context): InvoicePdfFonts {
        val reem = runCatching { ResourcesCompat.getFont(context, R.font.reem_kufi) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        val amiri = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull()
            ?: Typeface.SERIF
        val cairo = runCatching { ResourcesCompat.getFont(context, R.font.cairo) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        val ibm = runCatching { ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic) }.getOrNull()
            ?: Typeface.DEFAULT
        return InvoicePdfFonts(
            reemKufiBold = Typeface.create(reem, Typeface.BOLD),
            amiriBold = Typeface.create(amiri, Typeface.BOLD),
            amiriItalic = Typeface.create(amiri, Typeface.BOLD_ITALIC),
            cairoBold = Typeface.create(cairo, Typeface.BOLD),
            ibmRegular = Typeface.create(ibm, Typeface.NORMAL),
            ibmBold = Typeface.create(ibm, Typeface.BOLD)
        )
    }

    fun generateInvoicePdfFile(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        settings: StoreSettingsEntity
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val inv = invoiceWithItems.invoice
        val safeNumber = inv.invoiceNumber.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
        val outFile = File(dir, "invoice_${safeNumber}.pdf")

        val fonts = loadPdfFonts(context)
        val cur = settings.currencySymbol
        val isSale = inv.invoiceType == InvoiceType.SALE
        val isCancelled = inv.status == InvoiceStatus.CANCELLED
        val isSypCurrency = settings.currencyCode.equals("SYP", ignoreCase = true) ||
            settings.currencySymbol.contains("ل.س") ||
            settings.currencySymbol.contains("ليرة")
        val isUsdCurrency = settings.currencyCode.equals("USD", ignoreCase = true) ||
            settings.currencySymbol.contains("$") ||
            settings.currencySymbol.contains("دولار")

        val displayStoreName = settings.storeName.trim().ifBlank { "متجر خردوات المامو" }
        val displayManagerName = settings.managerName.trim().ifBlank { "أحمد نوار المامو" }

        // Palette matched pixel-for-pixel to OfficialInvoicePaperCard
        val paperBg = Color.rgb(250, 249, 246)        // #FAF9F6
        val navy = Color.rgb(14, 51, 78)              // #0E334E
        val navyDark = Color.rgb(10, 38, 60)          // #0A263C
        val copper = Color.rgb(180, 98, 44)           // #B4622C
        val copperLight = Color.rgb(201, 123, 68)     // #C97B44
        val gridBorder = Color.rgb(35, 75, 103)       // #234B67
        val ruleMuted = Color.rgb(213, 220, 227)      // #D5DCE3
        val cancelledRed = Color.rgb(198, 40, 40)     // #C62828

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        val allItems = invoiceWithItems.items
        val firstPageCapacity = if (allItems.size <= 11) maxOf(10, allItems.size) else 15
        val firstPageRows = allItems.take(firstPageCapacity)
        val extraChunks = if (allItems.size > firstPageCapacity) {
            allItems.drop(firstPageCapacity).chunked(24)
        } else {
            emptyList()
        }
        val totalPages = 1 + extraChunks.size

        // Helper for drawing A4 page background + bottom chevron banner
        fun drawPageChrome(canvas: Canvas) {
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), Paint().apply {
                color = paperBg; style = Paint.Style.FILL
            })
            drawPdfBottomHardwareBanner(canvas, pageWidth.toFloat(), pageHeight.toFloat(), paperBg, navy, copper)
        }

        // ---------------- PAGE 1 ----------------
        val page1 = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val canvas = page1.canvas
        drawPageChrome(canvas)

        // 1) Header: Left = Crossed Hammer & Wrench | Center = Store Name & Manager | Right = Spur Gear + Bolts
        drawPdfCrossedToolsCluster(canvas, 34f, 28f, 92f, 68f, paperBg, navy, navyDark, copper)
        drawPdfGearWithBoltsCluster(canvas, 469f, 28f, 92f, 68f, paperBg, navy, navyDark, copper, copperLight)

        val storeTitlePaint = TextPaint().apply {
            color = navyDark
            textSize = 26f
            typeface = fonts.reemKufiBold
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(displayStoreName, 297.5f, 54f, storeTitlePaint)

        val managerText = "بادارة $displayManagerName"
        val managerPaint = TextPaint().apply {
            color = copper
            textSize = 14f
            typeface = fonts.amiriBold
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val managerWidth = managerPaint.measureText(managerText)
        val ruleHalfSpan = 132f
        val textHalfPad = (managerWidth / 2f) + 10f
        val ruleY = 74f
        val copperRulePaint = Paint().apply { color = copper; strokeWidth = 1.15f; isAntiAlias = true }
        if (ruleHalfSpan > textHalfPad + 6f) {
            canvas.drawLine(297.5f - ruleHalfSpan, ruleY, 297.5f - textHalfPad, ruleY, copperRulePaint)
            canvas.drawLine(297.5f + textHalfPad, ruleY, 297.5f + ruleHalfSpan, ruleY, copperRulePaint)
        }
        canvas.drawText(managerText, 297.5f, ruleY + 4.5f, managerPaint)

        // Optional status chips if Purchase or Cancelled
        if (!isSale || isCancelled) {
            val badgeText = when {
                isCancelled && !isSale -> "فاتورة شراء  •  ملغاة (قيد عكسي)"
                isCancelled -> "ملغاة (قيد عكسي)"
                else -> "فاتورة شراء"
            }
            val badgePaint = TextPaint().apply {
                color = if (isCancelled) cancelledRed else navy
                textSize = 9.5f
                typeface = fonts.cairoBold
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(badgeText, 297.5f, 94f, badgePaint)
        }

        // 2) Double Header Divider with Centered Copper Hex Nut
        val divY = 108f
        val divGap = 15f
        canvas.drawLine(34f, divY - 2f, 297.5f - divGap, divY - 2f, Paint().apply {
            color = navy; strokeWidth = 2.6f; isAntiAlias = true
        })
        canvas.drawLine(297.5f + divGap, divY - 2f, 561f, divY - 2f, Paint().apply {
            color = navy; strokeWidth = 2.6f; isAntiAlias = true
        })
        canvas.drawLine(34f, divY + 2.2f, 297.5f - divGap, divY + 2.2f, Paint().apply {
            color = copper; strokeWidth = 1.1f; isAntiAlias = true
        })
        canvas.drawLine(297.5f + divGap, divY + 2.2f, 561f, divY + 2.2f, Paint().apply {
            color = copper; strokeWidth = 1.1f; isAntiAlias = true
        })
        drawPdfCopperHexNut(canvas, 297.5f, divY, 7.5f, copper, paperBg)

        // 3) Metadata Pill Fields (Right) + Currency Selector Box (Left)
        val metaLabelPaint = TextPaint().apply {
            color = navyDark
            textSize = 10.5f
            typeface = fonts.cairoBold
            isAntiAlias = true
        }
        val metaValPaint = TextPaint().apply {
            color = navyDark
            textSize = 10f
            typeface = fonts.ibmBold
            isAntiAlias = true
        }
        val pillFillPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val pillStrokePaint = Paint().apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 1.1f; isAntiAlias = true }

        val metaRows = listOf(
            Triple("receipt", "رقم الفاتورة:", inv.invoiceNumber),
            Triple("calendar", "التاريخ:", ArabicFormatters.formatDate(inv.invoiceDateMs, settings.dateFormatPattern)),
            Triple("person", if (isSale) "اسم العميل:" else "اسم المورد:", inv.partyName),
            Triple("phone", "رقم الهاتف:", inv.partyPhone.ifBlank { "—" }),
            Triple("location", "العنوان:", inv.notes.ifBlank { "—" })
        )

        var metaY = 124f
        metaRows.forEach { (iconType, lbl, value) ->
            drawPdfCopperIcon(canvas, iconType, 554f, metaY + 9.5f, copper)
            drawRtlText(canvas, lbl, 543f, metaY + 2f, 76, metaLabelPaint)
            val pillRect = RectF(272f, metaY, 464f, metaY + 20f)
            canvas.drawRoundRect(pillRect, 5.5f, 5.5f, pillFillPaint)
            canvas.drawRoundRect(pillRect, 5.5f, 5.5f, pillStrokePaint)
            drawRtlSingleLine(canvas, value, 456f, metaY + 13.5f, 176f, metaValPaint)
            metaY += 24.5f
        }

        // Left: Currency Rounded Box
        val curBox = RectF(34f, 132f, 254f, 186f)
        canvas.drawRoundRect(curBox, 6.5f, 6.5f, pillFillPaint)
        canvas.drawRoundRect(curBox, 6.5f, 6.5f, pillStrokePaint)
        drawRtlText(canvas, "العملة:", 242f, 140f, 60, metaLabelPaint)
        val curOptPaint = TextPaint().apply {
            color = navyDark; textSize = 9.8f; typeface = fonts.ibmBold; isAntiAlias = true
        }
        drawPdfCurrencyCheckbox(canvas, 178f, 161f, "ليرة سورية", isSypCurrency, navy, curOptPaint)
        drawPdfCurrencyCheckbox(canvas, 92f, 161f, "دولار", isUsdCurrency, navy, curOptPaint)
        if (!isSypCurrency && !isUsdCurrency && settings.currencySymbol.isNotBlank()) {
            drawRtlText(canvas, settings.currencySymbol, 180f, 140f, 100, curOptPaint)
        }

        // 4) 5-Column RTL Table
        val tableTop = 258f
        val leftX = 34f
        val rightX = 561f
        // Columns (Left -> Right visually):
        // [34, 128] الإجمالي | [128, 214] سعر الوحدة | [214, 286] الكمية | [286, 521] اسم الصنف / التفاصيل | [521, 561] م
        val colEdges = floatArrayOf(34f, 128f, 214f, 286f, 521f, 561f)
        val colTitles = listOf("الإجمالي", "سعر الوحدة", "الكمية", "اسم الصنف / التفاصيل", "م")
        val headerH = 29f
        val rowCountPage1 = if (totalPages == 1) maxOf(10, firstPageRows.size) else firstPageRows.size
        val rowH = if (rowCountPage1 <= 10) 26f else 22.5f

        drawPdfTableHeader(canvas, leftX, rightX, tableTop, headerH, colEdges, colTitles, navy, fonts.cairoBold)
        var ty = tableTop + headerH
        for (idx in 0 until rowCountPage1) {
            val item = firstPageRows.getOrNull(idx)
            drawPdfTableRow(
                canvas = canvas,
                rowIndex = idx + 1,
                item = item,
                top = ty,
                height = rowH,
                colEdges = colEdges,
                gridBorder = gridBorder,
                navyDark = navyDark,
                fonts = fonts
            )
            ty += rowH
        }
        // Bottom navy border of table
        canvas.drawLine(leftX, ty, rightX, ty, Paint().apply { color = navy; strokeWidth = 1.2f })

        if (totalPages == 1) {
            drawPdfInvoiceFooterSections(
                canvas = canvas,
                topY = maxOf(ty + 14f, 562f),
                inv = inv,
                cur = cur,
                settings = settings,
                displayStoreName = displayStoreName,
                displayManagerName = displayManagerName,
                navy = navy,
                navyDark = navyDark,
                copper = copper,
                copperLight = copperLight,
                ruleMuted = ruleMuted,
                fonts = fonts
            )
        } else {
            canvas.drawText(
                "يتبع في الصفحة التالية (صفحة 1 من $totalPages)",
                297.5f,
                784f,
                TextPaint().apply {
                    color = navy; textSize = 10f; typeface = fonts.cairoBold; textAlign = Paint.Align.CENTER; isAntiAlias = true
                }
            )
        }
        doc.finishPage(page1)

        // ---------------- CONTINUATION PAGES (if items > firstPageCapacity) ----------------
        extraChunks.forEachIndexed { chunkIdx, chunk ->
            val pageNum = chunkIdx + 2
            val isLastPage = pageNum == totalPages
            val contPage = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            val c = contPage.canvas
            drawPageChrome(c)

            c.drawText(
                "$displayStoreName — تابع فاتورة رقم ${inv.invoiceNumber} (صفحة $pageNum من $totalPages)",
                297.5f,
                44f,
                TextPaint().apply {
                    color = navyDark; textSize = 12f; typeface = fonts.cairoBold; textAlign = Paint.Align.CENTER; isAntiAlias = true
                }
            )
            c.drawLine(34f, 56f, 561f, 56f, Paint().apply { color = copper; strokeWidth = 1.2f })

            val startSerial = firstPageCapacity + chunk.indices.first +
                extraChunks.take(chunkIdx).sumOf { it.size }
            drawPdfTableHeader(c, leftX, rightX, 68f, headerH, colEdges, colTitles, navy, fonts.cairoBold)
            var cy = 68f + headerH
            chunk.forEachIndexed { i, item ->
                drawPdfTableRow(
                    canvas = c,
                    rowIndex = startSerial + i + 1,
                    item = item,
                    top = cy,
                    height = 23f,
                    colEdges = colEdges,
                    gridBorder = gridBorder,
                    navyDark = navyDark,
                    fonts = fonts
                )
                cy += 23f
            }
            c.drawLine(leftX, cy, rightX, cy, Paint().apply { color = navy; strokeWidth = 1.2f })

            if (isLastPage) {
                drawPdfInvoiceFooterSections(
                    canvas = c,
                    topY = maxOf(cy + 16f, 562f),
                    inv = inv,
                    cur = cur,
                    settings = settings,
                    displayStoreName = displayStoreName,
                    displayManagerName = displayManagerName,
                    navy = navy,
                    navyDark = navyDark,
                    copper = copper,
                    copperLight = copperLight,
                    ruleMuted = ruleMuted,
                    fonts = fonts
                )
            }
            doc.finishPage(contPage)
        }

        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    /**
     * Opens the system Android Print dialog with the exact A4 hardware invoice PDF ready for physical
     * printing or saving via the Android Print Spooler.
     */
    fun printPdfFile(
        context: Context,
        pdfFile: File,
        jobName: String = "مستند_المامو"
    ): Result<Unit> = runCatching {
        require(pdfFile.exists() && pdfFile.length() > 0L) {
            "ملف PDF غير موجود أو فارغ"
        }
        val activity = findActivity(context) ?: context
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("خدمة الطباعة غير متوفرة على هذا الجهاز")

        val safeName = pdfFile.name.ifBlank { "mamo_document.pdf" }
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(safeName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onWriteCancelled()
                    return
                }
                try {
                    val fd = destination ?: run {
                        callback?.onWriteFailed("تعذر فتح ملف الطباعة")
                        return
                    }
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(fd.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message ?: "فشلت الطباعة")
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    /**
     * Opens the system Android Print dialog with the exact A4 hardware invoice PDF ready for physical
     * printing or saving via the Android Print Spooler.
     */
    fun printInvoicePdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        settings: StoreSettingsEntity
    ): Result<Unit> = runCatching {
        val pdfFile = generateInvoicePdfFile(context, invoiceWithItems, settings)
        val jobName = "فاتورة_${invoiceWithItems.invoice.invoiceNumber}"
        printPdfFile(context, pdfFile, jobName).getOrThrow()
    }

    /**
     * Saves the generated official invoice PDF directly to the device Downloads/MamoHardware folder
     * using scoped MediaStore on Android 10+ (zero permissions needed) with safe fallback on older APIs.
     */
    fun downloadInvoicePdfToDownloads(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        settings: StoreSettingsEntity
    ): Result<String> = runCatching {
        val pdfFile = generateInvoicePdfFile(context, invoiceWithItems, settings)
        val safeNumber = invoiceWithItems.invoice.invoiceNumber.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
        val fileName = "فاتورة_المامو_${safeNumber}.pdf"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MamoHardware")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("تعذر إنشاء الملف في مجلد التنزيلات")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(pdfFile).use { input -> input.copyTo(out) }
                } ?: error("تعذر الكتابة في مجلد التنزيلات")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
            "التنزيلات/MamoHardware/$fileName"
        } else {
            val appDownloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val targetDir = File(appDownloads, "MamoHardware").apply { mkdirs() }
            val destFile = File(targetDir, fileName)
            FileInputStream(pdfFile).use { input ->
                FileOutputStream(destFile).use { output -> input.copyTo(output) }
            }
            destFile.absolutePath
        }
    }

    private tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }

    private fun drawPdfTableHeader(
        canvas: Canvas,
        leftX: Float,
        rightX: Float,
        top: Float,
        height: Float,
        colEdges: FloatArray,
        titles: List<String>,
        navy: Int,
        cairoBold: Typeface
    ) {
        val radius = 7f
        val headerPath = Path().apply {
            addRoundRect(
                RectF(leftX, top, rightX, top + height),
                floatArrayOf(radius, radius, radius, radius, 0f, 0f, 0f, 0f),
                Path.Direction.CW
            )
        }
        canvas.drawPath(headerPath, Paint().apply { color = navy; style = Paint.Style.FILL; isAntiAlias = true })

        val headerTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 10.5f
            typeface = cairoBold
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val divPaint = Paint().apply {
            color = Color.argb(185, 255, 255, 255)
            strokeWidth = 0.9f
        }
        for (c in titles.indices) {
            val cx = (colEdges[c] + colEdges[c + 1]) / 2f
            canvas.drawText(titles[c], cx, top + height * 0.65f, headerTextPaint)
            if (c > 0) {
                canvas.drawLine(colEdges[c], top + 1f, colEdges[c], top + height, divPaint)
            }
        }
    }

    private fun drawPdfTableRow(
        canvas: Canvas,
        rowIndex: Int,
        item: com.example.data.local.InvoiceItemEntity?,
        top: Float,
        height: Float,
        colEdges: FloatArray,
        gridBorder: Int,
        navyDark: Int,
        fonts: InvoicePdfFonts
    ) {
        val leftX = colEdges.first()
        val rightX = colEdges.last()
        canvas.drawRect(leftX, top, rightX, top + height, Paint().apply {
            color = Color.WHITE; style = Paint.Style.FILL
        })
        val borderPaint = Paint().apply { color = gridBorder; strokeWidth = 0.85f; style = Paint.Style.STROKE }
        canvas.drawRect(leftX, top, rightX, top + height, borderPaint)
        for (c in 1 until colEdges.size - 1) {
            canvas.drawLine(colEdges[c], top, colEdges[c], top + height, borderPaint)
        }

        val centerPaint = TextPaint().apply {
            color = navyDark; textSize = 9.5f; typeface = fonts.ibmRegular; textAlign = Paint.Align.CENTER; isAntiAlias = true
        }
        val boldCenterPaint = TextPaint().apply {
            color = navyDark; textSize = 9.5f; typeface = fonts.ibmBold; textAlign = Paint.Align.CENTER; isAntiAlias = true
        }
        val textBaselineY = top + height * 0.66f

        // Serial (Arabic-Indic numerals ١..١٠)
        canvas.drawText(toArabicDigits(rowIndex), (colEdges[4] + colEdges[5]) / 2f, textBaselineY, centerPaint)

        if (item != null) {
            val nameDetail = if (item.unitName.isNotBlank()) "${item.productName} (${item.unitName})" else item.productName
            drawRtlSingleLine(canvas, nameDetail, colEdges[4] - 7f, textBaselineY, colEdges[4] - colEdges[3] - 14f, TextPaint().apply {
                color = navyDark; textSize = 9.5f; typeface = fonts.ibmBold; isAntiAlias = true
            })
            canvas.drawText(ArabicFormatters.formatNumber(item.quantity), (colEdges[2] + colEdges[3]) / 2f, textBaselineY, centerPaint)
            canvas.drawText(ArabicFormatters.formatNumber(item.unitPrice), (colEdges[1] + colEdges[2]) / 2f, textBaselineY, centerPaint)
            canvas.drawText(ArabicFormatters.formatNumber(item.lineTotal), (colEdges[0] + colEdges[1]) / 2f, textBaselineY, boldCenterPaint)
        }
    }

    private fun drawPdfInvoiceFooterSections(
        canvas: Canvas,
        topY: Float,
        inv: com.example.data.local.InvoiceEntity,
        cur: String,
        settings: StoreSettingsEntity,
        displayStoreName: String,
        displayManagerName: String,
        navy: Int,
        navyDark: Int,
        copper: Int,
        copperLight: Int,
        ruleMuted: Int,
        fonts: InvoicePdfFonts
    ) {
        // Notes Box (Right: 292..561)
        val notesRect = RectF(292f, topY, 561f, topY + 114f)
        canvas.drawRoundRect(notesRect, 7f, 7f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(notesRect, 7f, 7f, Paint().apply {
            color = navy; style = Paint.Style.STROKE; strokeWidth = 1.1f; isAntiAlias = true
        })

        drawPdfCopperIcon(canvas, "notes", 547f, topY + 14f, copper)
        drawRtlText(canvas, "ملاحظات:", 535f, topY + 6f, 80, TextPaint().apply {
            color = navyDark; textSize = 10.5f; typeface = fonts.cairoBold; isAntiAlias = true
        })

        val notesSummary = buildString {
            if (inv.notes.isNotBlank()) append(inv.notes)
            if (inv.discountAmount > 0.0) {
                if (isNotEmpty()) append(" • ")
                append("الخصم: ${ArabicFormatters.formatMoney(inv.discountAmount, cur)}")
            }
            if (inv.taxAmount > 0.0) {
                if (isNotEmpty()) append(" • ")
                append("ضريبة: ${ArabicFormatters.formatMoney(inv.taxAmount, cur)}")
            }
            if (isEmpty()) {
                append("الدفع: ${ArabicFormatters.paymentMethodLabel(inv.paymentMethod)}")
            }
        }
        drawRtlText(canvas, notesSummary, 551f, topY + 28f, 248, TextPaint().apply {
            color = navy; textSize = 9.2f; typeface = fonts.ibmRegular; isAntiAlias = true
        })

        val ruledPaint = Paint().apply { color = ruleMuted; strokeWidth = 0.9f }
        for (lineIdx in 0 until 3) {
            val ly = topY + 56f + lineIdx * 19f
            canvas.drawLine(302f, ly, 551f, ly, ruledPaint)
        }

        // Left: 3 Stacked Summary Pill Bars (34..276)
        val bars = listOf(
            Triple("coins", "الإجمالي النهائي", ArabicFormatters.formatMoney(inv.netTotal, cur)),
            Triple("paid", "المدفوع", ArabicFormatters.formatMoney(inv.paidAmount, cur)),
            Triple("bag", "المتبقي", ArabicFormatters.formatMoney(inv.remainingAmount, cur))
        )
        val barH = 33f
        val barGap = 7.5f
        bars.forEachIndexed { idx, (iconType, lbl, value) ->
            val by = topY + idx * (barH + barGap)
            drawPdfSummaryPillBar(
                canvas = canvas,
                left = 34f,
                top = by,
                right = 276f,
                bottom = by + barH,
                splitX = 148f,
                iconType = iconType,
                label = lbl,
                value = value,
                navy = navy,
                navyDark = navyDark,
                copperLight = copperLight,
                fonts = fonts
            )
        }

        // Seller & Buyer Signatures Row + Optional Store Stamp
        val sigBaselineY = maxOf(topY + 158f, 756f)
        val sigLabelPaint = TextPaint().apply {
            color = navyDark; textSize = 10.5f; typeface = fonts.cairoBold; isAntiAlias = true
        }
        val sigRulePaint = Paint().apply { color = navy; strokeWidth = 1.2f; isAntiAlias = true }

        // Right: Seller signature
        drawPdfCopperIcon(canvas, "person", 554f, sigBaselineY - 22f, copper)
        drawRtlText(canvas, "توقيع البائع:", 542f, sigBaselineY - 30f, 84, sigLabelPaint)
        if (settings.printShowSignature) {
            drawRtlText(canvas, displayManagerName, 456f, sigBaselineY - 29f, 110, TextPaint().apply {
                color = navy; textSize = 11.5f; typeface = fonts.amiriItalic; isAntiAlias = true
            })
        }
        canvas.drawLine(348f, sigBaselineY, 561f, sigBaselineY, sigRulePaint)

        // Center Stamp
        if (settings.printShowStamp) {
            drawPdfOfficialStamp(canvas, 297.5f, sigBaselineY - 14f, 27f, displayStoreName, displayManagerName, navy)
        }

        // Left: Buyer signature
        drawRtlText(canvas, "توقيع المشتري:", 246f, sigBaselineY - 30f, 100, sigLabelPaint)
        canvas.drawLine(34f, sigBaselineY, 248f, sigBaselineY, sigRulePaint)
    }

    private fun drawPdfSummaryPillBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        splitX: Float,
        iconType: String,
        label: String,
        value: String,
        navy: Int,
        navyDark: Int,
        copperLight: Int,
        fonts: InvoicePdfFonts
    ) {
        val radius = 6f
        val fullRect = RectF(left, top, right, bottom)
        // White value half (left)
        canvas.drawRoundRect(fullRect, radius, radius, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL; isAntiAlias = true })
        // Navy label half (right)
        val navyPath = Path().apply {
            addRoundRect(
                RectF(splitX, top, right, bottom),
                floatArrayOf(0f, 0f, radius, radius, radius, radius, 0f, 0f),
                Path.Direction.CW
            )
        }
        canvas.drawPath(navyPath, Paint().apply { color = navy; style = Paint.Style.FILL; isAntiAlias = true })
        canvas.drawRoundRect(fullRect, radius, radius, Paint().apply {
            color = navy; style = Paint.Style.STROKE; strokeWidth = 1.1f; isAntiAlias = true
        })

        // Copper badge icon on far right inside navy segment
        drawPdfCopperIcon(canvas, iconType, right - 14f, (top + bottom) / 2f, copperLight)

        val lblPaint = TextPaint().apply {
            color = Color.WHITE; textSize = 10f; typeface = fonts.cairoBold; isAntiAlias = true
        }
        drawRtlSingleLine(canvas, label, right - 26f, (top + bottom) / 2f + 3.8f, right - splitX - 30f, lblPaint)

        val valPaint = TextPaint().apply {
            color = navyDark; textSize = 10f; typeface = fonts.cairoBold; textAlign = Paint.Align.CENTER; isAntiAlias = true
        }
        canvas.drawText(value, (left + splitX) / 2f, (top + bottom) / 2f + 4f, valPaint)
    }

    private fun drawPdfCurrencyCheckbox(
        canvas: Canvas,
        rightBoxX: Float,
        topY: Float,
        label: String,
        checked: Boolean,
        navy: Int,
        labelPaint: TextPaint
    ) {
        val size = 12f
        val box = RectF(rightBoxX - size, topY, rightBoxX, topY + size)
        if (checked) {
            canvas.drawRoundRect(box, 2.5f, 2.5f, Paint().apply { color = navy; style = Paint.Style.FILL; isAntiAlias = true })
            canvas.drawText("✓", rightBoxX - size / 2f, topY + 9.5f, TextPaint().apply {
                color = Color.WHITE; textSize = 9.5f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER; isAntiAlias = true
            })
        }
        canvas.drawRoundRect(box, 2.5f, 2.5f, Paint().apply {
            color = navy; style = Paint.Style.STROKE; strokeWidth = 1.1f; isAntiAlias = true
        })
        drawRtlSingleLine(canvas, label, rightBoxX - size - 6f, topY + 9.5f, 75f, labelPaint)
    }

    private fun drawPdfCrossedToolsCluster(
        canvas: Canvas,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        paperBg: Int,
        navy: Int,
        navyDark: Int,
        copper: Int
    ) {
        val cx = left + w / 2f
        val cy = top + h / 2f

        drawPdfCopperHexNut(canvas, left + w * 0.14f, top + h * 0.44f, w * 0.065f, copper, paperBg)
        drawPdfCopperHexNut(canvas, left + w * 0.86f, top + h * 0.44f, w * 0.065f, copper, paperBg)

        // Copper-handle hammer tilted -42°
        canvas.save()
        canvas.rotate(-42f, cx, cy)
        canvas.drawRoundRect(
            RectF(cx - w * 0.045f, cy - h * 0.25f, cx + w * 0.045f, cy + h * 0.37f),
            2f, 2f, Paint().apply { color = copper; style = Paint.Style.FILL; isAntiAlias = true }
        )
        canvas.drawRoundRect(
            RectF(cx - w * 0.21f, cy - h * 0.40f, cx + w * 0.21f, cy - h * 0.22f),
            2.5f, 2.5f, Paint().apply { color = navy; style = Paint.Style.FILL; isAntiAlias = true }
        )
        canvas.restore()

        // Open-end navy wrench tilted +42°
        canvas.save()
        canvas.rotate(42f, cx, cy)
        val wrenchPaint = Paint().apply { color = navyDark; style = Paint.Style.FILL; isAntiAlias = true }
        val holePaint = Paint().apply { color = paperBg; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawRoundRect(
            RectF(cx - w * 0.042f, cy - h * 0.34f, cx + w * 0.042f, cy + h * 0.38f),
            2f, 2f, wrenchPaint
        )
        canvas.drawCircle(cx, cy - h * 0.34f, w * 0.105f, wrenchPaint)
        canvas.drawCircle(cx, cy - h * 0.40f, w * 0.045f, holePaint)
        canvas.drawCircle(cx, cy + h * 0.36f, w * 0.085f, wrenchPaint)
        canvas.drawCircle(cx, cy + h * 0.36f, w * 0.036f, holePaint)
        canvas.restore()
    }

    private fun drawPdfGearWithBoltsCluster(
        canvas: Canvas,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        paperBg: Int,
        navy: Int,
        navyDark: Int,
        copper: Int,
        copperLight: Int
    ) {
        val cx = left + w / 2f
        val cy = top + h / 2f

        drawPdfVerticalBolt(canvas, left + w * 0.16f, cy, h * 0.56f, w * 0.085f, copper, copperLight, navyDark)
        drawPdfVerticalBolt(canvas, left + w * 0.84f, cy, h * 0.56f, w * 0.085f, copper, copperLight, navyDark)

        val gearR = minOf(w * 0.28f, h * 0.44f)
        val teeth = 10
        val step = (2f * PI.toFloat()) / teeth
        val gearPath = Path().apply {
            for (i in 0 until teeth) {
                val a0 = i * step
                val x0 = cx + cos(a0) * gearR * 0.78f
                val y0 = cy + sin(a0) * gearR * 0.78f
                val x1 = cx + cos(a0 + step * 0.14f) * gearR
                val y1 = cy + sin(a0 + step * 0.14f) * gearR
                val x2 = cx + cos(a0 + step * 0.44f) * gearR
                val y2 = cy + sin(a0 + step * 0.44f) * gearR
                val x3 = cx + cos(a0 + step * 0.58f) * gearR * 0.78f
                val y3 = cy + sin(a0 + step * 0.58f) * gearR * 0.78f
                if (i == 0) moveTo(x0, y0) else lineTo(x0, y0)
                lineTo(x1, y1)
                lineTo(x2, y2)
                lineTo(x3, y3)
            }
            close()
        }
        canvas.drawPath(gearPath, Paint().apply { color = navy; style = Paint.Style.FILL; isAntiAlias = true })
        canvas.drawCircle(cx, cy, gearR * 0.44f, Paint().apply { color = paperBg; style = Paint.Style.FILL; isAntiAlias = true })
        drawPdfCopperHexNut(canvas, cx, cy, gearR * 0.34f, copper, paperBg)
    }

    private fun drawPdfVerticalBolt(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        height: Float,
        width: Float,
        copper: Int,
        copperLight: Int,
        navyDark: Int
    ) {
        canvas.drawRect(
            cx - width, cy - height * 0.46f, cx + width, cy - height * 0.24f,
            Paint().apply { color = copper; style = Paint.Style.FILL; isAntiAlias = true }
        )
        canvas.drawRect(
            cx - width * 0.48f, cy - height * 0.24f, cx + width * 0.48f, cy + height * 0.44f,
            Paint().apply { color = copperLight; style = Paint.Style.FILL; isAntiAlias = true }
        )
        val threadPaint = Paint().apply { color = Color.argb(145, Color.red(navyDark), Color.green(navyDark), Color.blue(navyDark)); strokeWidth = 1f }
        var y = cy - height * 0.16f
        while (y < cy + height * 0.40f) {
            canvas.drawLine(cx - width * 0.50f, y, cx + width * 0.50f, y + 1.6f, threadPaint)
            y += 4.5f
        }
    }

    private fun drawPdfCopperHexNut(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        copper: Int,
        paperBg: Int
    ) {
        val hex = Path().apply {
            for (i in 0 until 6) {
                val a = (i * 60.0) * PI / 180.0
                val x = cx + r * cos(a).toFloat()
                val y = cy + r * sin(a).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        canvas.drawPath(hex, Paint().apply { color = copper; style = Paint.Style.FILL; isAntiAlias = true })
        canvas.drawCircle(cx, cy, r * 0.44f, Paint().apply { color = paperBg; style = Paint.Style.FILL; isAntiAlias = true })
    }

    private fun drawPdfBottomHardwareBanner(
        canvas: Canvas,
        w: Float,
        pageH: Float,
        paperBg: Int,
        navy: Int,
        copper: Int
    ) {
        val bannerH = 34f
        val top = pageH - bannerH
        canvas.drawRect(0f, top, w, pageH, Paint().apply { color = navy; style = Paint.Style.FILL })

        val chevW = 52f
        val leftWhite = Path().apply {
            moveTo(0f, top)
            lineTo(chevW * 0.35f, top)
            lineTo(chevW * 0.80f, pageH)
            lineTo(chevW * 0.45f, pageH)
            close()
        }
        val leftCopper = Path().apply {
            moveTo(chevW * 0.35f, top)
            lineTo(chevW * 0.72f, top)
            lineTo(chevW * 1.18f, pageH)
            lineTo(chevW * 0.80f, pageH)
            close()
        }
        canvas.drawPath(leftWhite, Paint().apply { color = paperBg; style = Paint.Style.FILL; isAntiAlias = true })
        canvas.drawPath(leftCopper, Paint().apply { color = copper; style = Paint.Style.FILL; isAntiAlias = true })

        val rightWhite = Path().apply {
            moveTo(w, top)
            lineTo(w - chevW * 0.35f, top)
            lineTo(w - chevW * 0.80f, pageH)
            lineTo(w - chevW * 0.45f, pageH)
            close()
        }
        val rightCopper = Path().apply {
            moveTo(w - chevW * 0.35f, top)
            lineTo(w - chevW * 0.72f, top)
            lineTo(w - chevW * 1.18f, pageH)
            lineTo(w - chevW * 0.80f, pageH)
            close()
        }
        canvas.drawPath(rightWhite, Paint().apply { color = paperBg; style = Paint.Style.FILL; isAntiAlias = true })
        canvas.drawPath(rightCopper, Paint().apply { color = copper; style = Paint.Style.FILL; isAntiAlias = true })

        val cy = top + bannerH / 2f
        val rulePaint = Paint().apply { color = copper; strokeWidth = 2f; strokeCap = Paint.Cap.ROUND; isAntiAlias = true }
        canvas.drawLine(w * 0.24f, cy, w * 0.46f, cy, rulePaint)
        canvas.drawLine(w * 0.54f, cy, w * 0.76f, cy, rulePaint)
        drawPdfCopperHexNut(canvas, w / 2f, cy, 8.5f, copper, navy)
    }

    private fun drawPdfCopperIcon(canvas: Canvas, type: String, cx: Float, cy: Float, color: Int) {
        val fill = Paint().apply { this.color = color; style = Paint.Style.FILL; isAntiAlias = true }
        val whiteStroke = Paint().apply { this.color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 1.1f; isAntiAlias = true }
        when (type) {
            "receipt", "notes" -> {
                canvas.drawRoundRect(RectF(cx - 5f, cy - 6f, cx + 5f, cy + 6f), 1.5f, 1.5f, fill)
                canvas.drawLine(cx - 3f, cy - 2.5f, cx + 3f, cy - 2.5f, whiteStroke)
                canvas.drawLine(cx - 3f, cy + 0.5f, cx + 3f, cy + 0.5f, whiteStroke)
                canvas.drawLine(cx - 3f, cy + 3.5f, cx + 1.5f, cy + 3.5f, whiteStroke)
            }
            "calendar" -> {
                canvas.drawRoundRect(RectF(cx - 5.5f, cy - 5f, cx + 5.5f, cy + 5.5f), 1.5f, 1.5f, fill)
                canvas.drawLine(cx - 3f, cy - 6.5f, cx - 3f, cy - 4f, fill)
                canvas.drawLine(cx + 3f, cy - 6.5f, cx + 3f, cy - 4f, fill)
                canvas.drawLine(cx - 3.5f, cy - 1.5f, cx + 3.5f, cy - 1.5f, whiteStroke)
                canvas.drawCircle(cx - 2f, cy + 2f, 0.9f, Paint().apply { this.color = Color.WHITE })
                canvas.drawCircle(cx + 2f, cy + 2f, 0.9f, Paint().apply { this.color = Color.WHITE })
            }
            "person" -> {
                canvas.drawCircle(cx, cy - 3f, 2.7f, fill)
                canvas.drawArc(RectF(cx - 5.2f, cy + 0.5f, cx + 5.2f, cy + 7.5f), 180f, 180f, true, fill)
            }
            "phone" -> {
                canvas.drawRoundRect(RectF(cx - 4f, cy - 6f, cx + 4f, cy + 6f), 2f, 2f, fill)
                canvas.drawCircle(cx, cy + 3.5f, 1f, Paint().apply { this.color = Color.WHITE })
            }
            "location" -> {
                canvas.drawCircle(cx, cy - 1.5f, 4.3f, fill)
                val tip = Path().apply {
                    moveTo(cx - 3.6f, cy + 0.2f)
                    lineTo(cx, cy + 6f)
                    lineTo(cx + 3.6f, cy + 0.2f)
                    close()
                }
                canvas.drawPath(tip, fill)
                canvas.drawCircle(cx, cy - 1.5f, 1.6f, Paint().apply { this.color = Color.WHITE })
            }
            "coins", "paid", "bag" -> {
                canvas.drawCircle(cx, cy, 5.5f, fill)
                canvas.drawCircle(cx, cy, 3.2f, whiteStroke)
            }
        }
    }

    private fun drawPdfOfficialStamp(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        storeName: String,
        managerName: String,
        navy: Int
    ) {
        canvas.drawCircle(cx, cy, r, Paint().apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 2f; isAntiAlias = true })
        canvas.drawCircle(cx, cy, r - 4f, Paint().apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 1f; isAntiAlias = true })
        canvas.drawCircle(cx, cy, r * 0.45f, Paint().apply { color = navy; style = Paint.Style.STROKE; strokeWidth = 1f; isAntiAlias = true })
        val stampPaint = Paint().apply {
            color = navy; textSize = r * 0.23f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true
        }
        canvas.drawText(storeName.take(15), cx, cy - r * 0.52f, stampPaint)
        canvas.drawText(managerName.take(16), cx, cy + r * 0.68f, stampPaint)
    }

    private fun drawRtlSingleLine(
        canvas: Canvas,
        text: String,
        rightX: Float,
        baselineY: Float,
        maxWidth: Float,
        paint: TextPaint
    ) {
        val clipped = android.text.TextUtils.ellipsize(text, paint, maxWidth, android.text.TextUtils.TruncateAt.END).toString()
        val p = TextPaint(paint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(clipped, rightX, baselineY, p)
    }

    private fun toArabicDigits(n: Int): String {
        val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return n.toString().map { ch ->
            if (ch in '0'..'9') arabicChars[ch - '0'] else ch
        }.joinToString("")
    }

    fun generateReportPdfFile(
        context: Context,
        reportTitle: String,
        periodLabel: String,
        rows: List<Pair<String, String>>,
        settings: StoreSettingsEntity
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = reportTitle.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
        val outFile = File(dir, "report_${safeName}_${System.currentTimeMillis()}.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val navy = Color.rgb(11, 25, 44)
        val gold = Color.rgb(200, 155, 60)
        val headerPaint = Paint().apply { color = navy; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, 595f, 96f, headerPaint)
        canvas.drawRect(0f, 92f, 595f, 96f, Paint().apply { color = gold })

        val titlePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        val subtitlePaint = TextPaint().apply {
            color = Color.rgb(226, 232, 240)
            textSize = 11.5f
            isAntiAlias = true
        }
        drawRtlText(canvas, "${settings.storeName} — $reportTitle", 560f, 22f, 520, titlePaint)
        drawRtlText(canvas, "الفترة: $periodLabel  |  الإدارة: ${settings.managerName}", 560f, 56f, 520, subtitlePaint)

        val rowLabelPaint = TextPaint().apply { color = navy; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        val rowValPaint = TextPaint().apply { color = Color.rgb(30, 41, 59); textSize = 12f; isAntiAlias = true }
        val divider = Paint().apply { color = Color.rgb(220, 227, 237); strokeWidth = 1f }

        var y = 120f
        rows.forEach { (label, value) ->
            if (y > 785f) return@forEach
            drawRtlText(canvas, label, 560f, y, 320, rowLabelPaint)
            drawRtlText(canvas, value, 230f, y, 195, rowValPaint)
            y += 28f
            canvas.drawLine(32f, y - 6f, 563f, y - 6f, divider)
        }

        doc.finishPage(page)
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun generateCsvFile(
        context: Context,
        fileNamePrefix: String,
        headers: List<String>,
        rows: List<List<String>>
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, "${fileNamePrefix}_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel reads Arabic columns cleanly
        sb.append('\uFEFF')
        sb.append(headers.joinToString(",") { escapeCsv(it) }).append('\n')
        rows.forEach { row ->
            sb.append(row.joinToString(",") { escapeCsv(it) }).append('\n')
        }
        outFile.writeText(sb.toString(), Charsets.UTF_8)
        return outFile
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String, targetPackage: String? = null) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
        try {
            if (!targetPackage.isNullOrBlank()) {
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, chooserTitle))
            }
        } catch (_: Exception) {
            // Fallback to generic chooser if WhatsApp is not installed on emulator
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(fallback, chooserTitle))
        }
    }

    fun shareInvoiceWhatsAppText(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        settings: StoreSettingsEntity
    ) {
        val inv = invoiceWithItems.invoice
        val text = buildString {
            appendLine("*${settings.storeName}* (إدارة: ${settings.managerName})")
            appendLine("${ArabicFormatters.invoiceTypeLabel(inv.invoiceType)} رقم: *${inv.invoiceNumber}*")
            appendLine("الطرف: ${inv.partyName}")
            appendLine("التاريخ: ${ArabicFormatters.formatDateTime(inv.invoiceDateMs, settings.dateFormatPattern)}")
            appendLine("------------------")
            invoiceWithItems.items.forEach { item ->
                appendLine("• ${item.productName} × ${ArabicFormatters.formatNumber(item.quantity)} ${item.unitName} = ${ArabicFormatters.formatMoney(item.lineTotal, settings.currencySymbol)}")
            }
            appendLine("------------------")
            appendLine("الصافي: *${ArabicFormatters.formatMoney(inv.netTotal, settings.currencySymbol)}*")
            appendLine("المدفوع: ${ArabicFormatters.formatMoney(inv.paidAmount, settings.currencySymbol)} | المتبقي: ${ArabicFormatters.formatMoney(inv.remainingAmount, settings.currencySymbol)}")
        }
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(waIntent)
        } catch (_: Exception) {
            val generic = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(generic, "مشاركة الفاتورة عبر واتساب"))
        }
    }

    private fun escapeCsv(cell: String): String {
        val cleaned = cell.replace("\"", "\"\"")
        return "\"$cleaned\""
    }

    private fun drawRtlText(
        canvas: Canvas,
        text: String,
        rightX: Float,
        topY: Float,
        width: Int,
        paint: TextPaint
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .build()
        canvas.save()
        canvas.translate(rightX - width, topY)
        layout.draw(canvas)
        canvas.restore()
    }

    fun createTempCameraImageUri(context: Context, prefix: String = "scan_"): Uri {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "${prefix}${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
