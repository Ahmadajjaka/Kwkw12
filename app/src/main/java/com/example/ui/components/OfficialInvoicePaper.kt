package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.InvoiceStatus
import com.example.data.local.InvoiceType
import com.example.data.local.InvoiceWithItems
import com.example.data.local.StoreSettingsEntity
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import com.example.utils.ArabicFormatters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val InvPaperBg = Color(0xFFFAF9F6)
private val InvNavy = Color(0xFF0E334E)
private val InvNavyDark = Color(0xFF0A263C)
private val InvCopper = Color(0xFFB4622C)
private val InvCopperLight = Color(0xFFC97B44)
private val InvGridBorder = Color(0xFF234B67)
private val InvRuleMuted = Color(0xFFD5DCE3)
private val InvCancelledRed = Color(0xFFC62828)

@Composable
fun OfficialInvoicePaperCard(
    invoiceWithItems: InvoiceWithItems,
    settings: StoreSettingsEntity,
    modifier: Modifier = Modifier
) {
    val inv = invoiceWithItems.invoice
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = InvPaperBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.2.dp, InvNavy.copy(alpha = 0.25f)),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Main Printable Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1) Header: Right = Gear + Bolts | Center = Store Name & Manager | Left = Crossed Hammer & Wrench
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Right side visually (Start in RTL): Spur Gear flanked by two vertical copper bolts
                    GearWithBoltsCluster(modifier = Modifier.size(width = 66.dp, height = 50.dp))

                    // Center Brand Title + Management Rule
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = displayStoreName,
                            color = InvNavyDark,
                            fontFamily = ReemKufiFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.dp,
                                color = InvCopper.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "بادارة $displayManagerName",
                                color = InvCopper,
                                fontFamily = AmiriFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.dp,
                                color = InvCopper.copy(alpha = 0.75f)
                            )
                        }

                        if (!isSale || isCancelled) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isSale) {
                                    Surface(
                                        color = InvNavy.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "فاتورة شراء",
                                            color = InvNavy,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                if (isCancelled) {
                                    Surface(
                                        color = InvCancelledRed.copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, InvCancelledRed),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "ملغاة (قيد عكسي)",
                                            color = InvCancelledRed,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Left side visually (End in RTL): Crossed Hammer & Wrench + Hex Nuts
                    CrossedToolsCluster(modifier = Modifier.size(width = 66.dp, height = 50.dp))
                }

                // 2) Double Header Divider with Centered Copper Hex Nut
                HeaderHexNutDivider(modifier = Modifier.fillMaxWidth().height(16.dp))

                // 3) Metadata Pill Fields (Right) + Currency Selector Box (Left)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Right: 5 Metadata rows with copper icon + label + rounded pill box
                    Column(
                        modifier = Modifier.weight(1.45f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InvoiceMetaPillRow(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            label = "رقم الفاتورة:",
                            value = inv.invoiceNumber
                        )
                        InvoiceMetaPillRow(
                            icon = Icons.Default.CalendarMonth,
                            label = "التاريخ:",
                            value = ArabicFormatters.formatDate(inv.invoiceDateMs, settings.dateFormatPattern)
                        )
                        InvoiceMetaPillRow(
                            icon = Icons.Default.Person,
                            label = if (isSale) "اسم العميل:" else "اسم المورد:",
                            value = inv.partyName
                        )
                        InvoiceMetaPillRow(
                            icon = Icons.Default.Phone,
                            label = "رقم الهاتف:",
                            value = inv.partyPhone.ifBlank { "—" }
                        )
                        InvoiceMetaPillRow(
                            icon = Icons.Default.LocationOn,
                            label = "العنوان:",
                            value = inv.notes.ifBlank { "—" }
                        )
                    }

                    // Left: Currency Selection Rounded Box
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, InvNavy),
                        modifier = Modifier
                            .weight(0.95f)
                            .padding(top = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "العملة:",
                                color = InvNavyDark,
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CurrencyOptionCheck(label = "ليرة سورية", checked = isSypCurrency)
                                CurrencyOptionCheck(label = "دولار", checked = isUsdCurrency)
                            }
                            if (!isSypCurrency && !isUsdCurrency && settings.currencySymbol.isNotBlank()) {
                                CurrencyOptionCheck(label = settings.currencySymbol, checked = true)
                            }
                        }
                    }
                }

                // 4) 5-Column RTL Table (10 rows minimum, matching reference layout)
                val rowCount = maxOf(10, invoiceWithItems.items.size)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                        .border(1.dp, InvNavy, RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                ) {
                    // Dark Navy Header Bar with white bold text & crisp white dividers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .background(InvNavy)
                    ) {
                        InvTableHeaderCell("م", 0.52f)
                        InvTableHeaderCell("اسم الصنف / التفاصيل", 2.55f)
                        InvTableHeaderCell("الكمية", 0.85f)
                        InvTableHeaderCell("سعر الوحدة", 1.0f)
                        InvTableHeaderCell("الإجمالي", 1.05f, showDivider = false)
                    }

                    for (idx in 0 until rowCount) {
                        val item = invoiceWithItems.items.getOrNull(idx)
                        val nameDetail = item?.let {
                            if (it.unitName.isNotBlank()) "${it.productName} (${it.unitName})" else it.productName
                        }.orEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(Color.White)
                                .border(0.5.dp, InvGridBorder)
                        ) {
                            InvTableBodyCell(toArabicDigits(idx + 1), 0.52f)
                            InvTableBodyCell(nameDetail, 2.55f, alignStart = true)
                            InvTableBodyCell(item?.let { ArabicFormatters.formatNumber(it.quantity) }.orEmpty(), 0.85f)
                            InvTableBodyCell(item?.let { ArabicFormatters.formatNumber(it.unitPrice) }.orEmpty(), 1.0f)
                            InvTableBodyCell(
                                text = item?.let { ArabicFormatters.formatNumber(it.lineTotal) }.orEmpty(),
                                weight = 1.05f,
                                isBold = true,
                                showDivider = false
                            )
                        }
                    }
                }

                // 5) Notes Box (Right) + 3 Stacked Total Pill Bars (Left)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Right: Notes Rounded Box with horizontal lined paper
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
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, InvNavy),
                        modifier = Modifier.weight(1.05f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = InvCopper,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "ملاحظات:",
                                        color = InvNavyDark,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = notesSummary,
                                color = InvNavy,
                                fontFamily = IbmPlexArabicFontFamily,
                                fontSize = 9.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            repeat(3) {
                                HorizontalDivider(thickness = 0.8.dp, color = InvRuleMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }

                    // Left: 3 Stacked Navy-Label + White-Value Summary Bars
                    Column(
                        modifier = Modifier.weight(1.05f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        InvoiceSummaryPillBar(
                            icon = Icons.Default.MonetizationOn,
                            label = "الإجمالي النهائي",
                            value = ArabicFormatters.formatMoney(inv.netTotal, cur)
                        )
                        InvoiceSummaryPillBar(
                            icon = Icons.Default.Payments,
                            label = "المدفوع",
                            value = ArabicFormatters.formatMoney(inv.paidAmount, cur)
                        )
                        InvoiceSummaryPillBar(
                            icon = Icons.Default.AttachMoney,
                            label = "المتبقي",
                            value = ArabicFormatters.formatMoney(inv.remainingAmount, cur)
                        )
                    }
                }

                // 6) Seller & Buyer Signatures Row (+ Optional Official Store Stamp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Right: Seller Signature
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = InvCopper,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "توقيع البائع:",
                                color = InvNavyDark,
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (settings.printShowSignature) {
                                Text(
                                    text = displayManagerName,
                                    color = InvNavy.copy(alpha = 0.85f),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 10.5.sp,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = InvNavy)
                    }

                    if (settings.printShowStamp) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OfficialStoreStamp(
                                storeName = displayStoreName,
                                managerName = displayManagerName,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(18.dp))
                    }

                    // Left: Buyer Signature
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "توقيع المشتري:",
                            color = InvNavyDark,
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        HorizontalDivider(thickness = 1.dp, color = InvNavy)
                    }
                }
            }

            // 7) Bottom Geometric Navy & Copper Chevron Banner with Centered Hex Nut
            BottomGeometricHardwareBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            )
        }
    }
}

@Composable
private fun InvoiceMetaPillRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InvCopper,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = InvNavyDark,
            fontFamily = CairoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.White,
            border = BorderStroke(1.dp, InvNavy),
            modifier = Modifier
                .weight(1f)
                .height(21.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = value,
                    color = InvNavyDark,
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CurrencyOptionCheck(label: String, checked: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .border(1.1.dp, InvNavy, RoundedCornerShape(2.5.dp))
                .background(if (checked) InvNavy else Color.Transparent, RoundedCornerShape(2.5.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text("✓", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = label,
            color = InvNavyDark,
            fontFamily = IbmPlexArabicFontFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.InvTableHeaderCell(
    text: String,
    weight: Float,
    showDivider: Boolean = true
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(vertical = 6.dp, horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontFamily = CairoFontFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
    if (showDivider) {
        Box(modifier = Modifier.width(0.8.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.72f)))
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.InvTableBodyCell(
    text: String,
    weight: Float,
    alignStart: Boolean = false,
    isBold: Boolean = false,
    showDivider: Boolean = true
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(21.dp)
            .padding(horizontal = 4.dp),
        contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            color = InvNavyDark,
            fontFamily = IbmPlexArabicFontFamily,
            fontSize = 8.5.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (alignStart) TextAlign.Start else TextAlign.Center
        )
    }
    if (showDivider) {
        Box(modifier = Modifier.width(0.8.dp).height(21.dp).background(InvGridBorder))
    }
}

@Composable
private fun InvoiceSummaryPillBar(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(27.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, InvNavy, RoundedCornerShape(6.dp))
    ) {
        // Right side (Start in RTL): Dark Navy Label + Small Copper Icon
        Row(
            modifier = Modifier
                .weight(1.08f)
                .fillMaxHeight()
                .background(InvNavy)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = InvCopperLight,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontFamily = CairoFontFamily,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // Left side (End in RTL): White Value Box
        Box(
            modifier = Modifier
                .weight(0.92f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                color = InvNavyDark,
                fontFamily = CairoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CrossedToolsCluster(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Two small side copper hex nuts
        drawCopperHexNut(Offset(w * 0.14f, h * 0.44f), r = w * 0.065f)
        drawCopperHexNut(Offset(w * 0.86f, h * 0.44f), r = w * 0.065f)

        // Copper-handle hammer tilted -42°
        rotate(-42f, Offset(cx, cy)) {
            drawRoundRect(
                color = InvCopper,
                topLeft = Offset(cx - w * 0.045f, cy - h * 0.25f),
                size = Size(w * 0.09f, h * 0.62f)
            )
            // Navy hammer head
            drawRoundRect(
                color = InvNavy,
                topLeft = Offset(cx - w * 0.21f, cy - h * 0.40f),
                size = Size(w * 0.42f, h * 0.18f)
            )
        }

        // Open-end steel-navy wrench tilted +42°
        rotate(42f, Offset(cx, cy)) {
            drawRoundRect(
                color = InvNavyDark,
                topLeft = Offset(cx - w * 0.042f, cy - h * 0.34f),
                size = Size(w * 0.084f, h * 0.72f)
            )
            drawCircle(color = InvNavyDark, radius = w * 0.105f, center = Offset(cx, cy - h * 0.34f))
            drawCircle(color = InvPaperBg, radius = w * 0.045f, center = Offset(cx, cy - h * 0.40f))
            drawCircle(color = InvNavyDark, radius = w * 0.085f, center = Offset(cx, cy + h * 0.36f))
            drawCircle(color = InvPaperBg, radius = w * 0.036f, center = Offset(cx, cy + h * 0.36f))
        }
    }
}

@Composable
private fun GearWithBoltsCluster(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Left & Right Copper Vertical Bolts
        drawVerticalBolt(Offset(w * 0.16f, cy), h * 0.56f, w * 0.085f)
        drawVerticalBolt(Offset(w * 0.84f, cy), h * 0.56f, w * 0.085f)

        // Centered Dark Navy Spur Gear with inner copper hex nut ring
        val gearR = min(w * 0.28f, h * 0.44f)
        val teeth = 10
        val step = (2f * PI.toFloat()) / teeth
        val gearPath = Path().apply {
            for (i in 0 until teeth) {
                val a0 = i * step
                val p0 = Offset(cx + cos(a0) * gearR * 0.78f, cy + sin(a0) * gearR * 0.78f)
                val p1 = Offset(cx + cos(a0 + step * 0.14f) * gearR, cy + sin(a0 + step * 0.14f) * gearR)
                val p2 = Offset(cx + cos(a0 + step * 0.44f) * gearR, cy + sin(a0 + step * 0.44f) * gearR)
                val p3 = Offset(cx + cos(a0 + step * 0.58f) * gearR * 0.78f, cy + sin(a0 + step * 0.58f) * gearR * 0.78f)
                if (i == 0) moveTo(p0.x, p0.y) else lineTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
            }
            close()
        }
        drawPath(gearPath, color = InvNavy)
        drawCircle(color = InvPaperBg, radius = gearR * 0.44f, center = Offset(cx, cy))
        drawCopperHexNut(Offset(cx, cy), r = gearR * 0.34f)
    }
}

private fun DrawScope.drawVerticalBolt(center: Offset, height: Float, width: Float) {
    // Bolt head
    drawRect(
        color = InvCopper,
        topLeft = Offset(center.x - width, center.y - height * 0.46f),
        size = Size(width * 2f, height * 0.22f)
    )
    // Threaded shaft
    drawRect(
        color = InvCopperLight,
        topLeft = Offset(center.x - width * 0.48f, center.y - height * 0.24f),
        size = Size(width * 0.96f, height * 0.68f)
    )
    var y = center.y - height * 0.16f
    while (y < center.y + height * 0.40f) {
        drawLine(
            color = InvNavyDark.copy(alpha = 0.55f),
            start = Offset(center.x - width * 0.50f, y),
            end = Offset(center.x + width * 0.50f, y + 1.5f),
            strokeWidth = 1f
        )
        y += 4.dp.toPx()
    }
}

private fun DrawScope.drawCopperHexNut(center: Offset, r: Float) {
    val hex = Path().apply {
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            val x = center.x + r * cos(a).toFloat()
            val y = center.y + r * sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(hex, color = InvCopper)
    drawCircle(color = InvPaperBg, radius = r * 0.44f, center = center)
}

@Composable
private fun HeaderHexNutDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val cy = size.height / 2f
        val gap = 14.dp.toPx()

        // Thick Navy line + thin Copper parallel accent rule
        drawLine(InvNavy, Offset(0f, cy - 1.5.dp.toPx()), Offset(w / 2f - gap, cy - 1.5.dp.toPx()), strokeWidth = 2.dp.toPx())
        drawLine(InvNavy, Offset(w / 2f + gap, cy - 1.5.dp.toPx()), Offset(w, cy - 1.5.dp.toPx()), strokeWidth = 2.dp.toPx())
        drawLine(InvCopper, Offset(0f, cy + 2.dp.toPx()), Offset(w / 2f - gap, cy + 2.dp.toPx()), strokeWidth = 1.dp.toPx())
        drawLine(InvCopper, Offset(w / 2f + gap, cy + 2.dp.toPx()), Offset(w, cy + 2.dp.toPx()), strokeWidth = 1.dp.toPx())

        drawCopperHexNut(Offset(w / 2f, cy), r = 7.dp.toPx())
    }
}

@Composable
private fun BottomGeometricHardwareBanner(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(color = InvNavy, topLeft = Offset.Zero, size = size)

        // Symmetrical left & right copper & ivory diagonal chevrons
        val chevW = 36.dp.toPx()
        val leftWhite = Path().apply {
            moveTo(0f, 0f)
            lineTo(chevW * 0.35f, 0f)
            lineTo(chevW * 0.80f, h)
            lineTo(chevW * 0.45f, h)
            close()
        }
        val leftCopper = Path().apply {
            moveTo(chevW * 0.35f, 0f)
            lineTo(chevW * 0.72f, 0f)
            lineTo(chevW * 1.18f, h)
            lineTo(chevW * 0.80f, h)
            close()
        }
        drawPath(leftWhite, color = InvPaperBg)
        drawPath(leftCopper, color = InvCopper)

        val rightWhite = Path().apply {
            moveTo(w, 0f)
            lineTo(w - chevW * 0.35f, 0f)
            lineTo(w - chevW * 0.80f, h)
            lineTo(w - chevW * 0.45f, h)
            close()
        }
        val rightCopper = Path().apply {
            moveTo(w - chevW * 0.35f, 0f)
            lineTo(w - chevW * 0.72f, 0f)
            lineTo(w - chevW * 1.18f, h)
            lineTo(w - chevW * 0.80f, h)
            close()
        }
        drawPath(rightWhite, color = InvPaperBg)
        drawPath(rightCopper, color = InvCopper)

        // Centered Copper rule + Hex Nut medallion
        drawLine(
            color = InvCopper,
            start = Offset(w * 0.24f, h / 2f),
            end = Offset(w * 0.46f, h / 2f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = InvCopper,
            start = Offset(w * 0.54f, h / 2f),
            end = Offset(w * 0.76f, h / 2f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCopperHexNut(Offset(w / 2f, h / 2f), r = 7.dp.toPx())
    }
}

@Composable
private fun OfficialStoreStamp(
    storeName: String,
    managerName: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(InvNavy, radius = r - 1.5f, center = center, style = Stroke(width = 2f))
        drawCircle(InvNavy, radius = r - 5f, center = center, style = Stroke(width = 1f))
        drawCircle(InvCopper, radius = r * 0.46f, center = center, style = Stroke(width = 1f))

        val textPaint = Paint().apply {
            color = android.graphics.Color.rgb(14, 51, 78)
            textSize = r * 0.22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText(storeName.take(15), center.x, center.y - r * 0.52f, textPaint)
        drawContext.canvas.nativeCanvas.drawText(managerName.take(16), center.x, center.y + r * 0.66f, textPaint)
    }
}

private fun toArabicDigits(n: Int): String {
    val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return n.toString().map { ch ->
        if (ch in '0'..'9') arabicChars[ch - '0'] else ch
    }.joinToString("")
}
