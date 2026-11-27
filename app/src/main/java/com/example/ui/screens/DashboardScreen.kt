package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.InvoiceStatus
import com.example.data.local.InvoiceType
import com.example.data.local.ProductEntity
import com.example.ui.MamoMainUiState
import com.example.ui.MamoViewModel
import com.example.ui.components.PdfExportCenterDialog
import com.example.ui.theme.LocalMamoColors
import com.example.ui.theme.LocalMamoIcons
import com.example.utils.ArabicFormatters
import com.example.utils.PdfExportScope
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val PosCharcoal = Color(0xFF1E282D)
private val PosLime = Color(0xFF9CD827)
private val PosLimeDark = Color(0xFF4CAF50)
private val PosOrange = Color(0xFFF59E2D)
private val PosForest = Color(0xFF2E8B47)
private val PosTileDark = Color(0xFF263238)
private val PosMutedText = Color(0xFF64748B)
private val PosHairline = Color(0xFFECEFF1)
private val PosLowStockBg = Color(0xFFFCE8E6)
private val PosLowStockRed = Color(0xFFD93829)
private val PosAlertMintBg = Color(0xFFE4F2E7)

@Composable
fun DashboardScreen(
    state: MamoMainUiState,
    viewModel: MamoViewModel,
    onQuickNewSale: () -> Unit,
    onQuickNewPurchase: () -> Unit,
    onQuickAddItem: () -> Unit = onQuickNewSale,
    onQuickStocktake: () -> Unit = onQuickNewSale,
    onQuickNewExpense: () -> Unit,
    onQuickDebtPayment: () -> Unit,
    onNavigateInventoryAlerts: () -> Unit,
    onNavigateDebts: () -> Unit,
    onOpenSales: () -> Unit = onQuickNewSale,
    onOpenPurchases: () -> Unit = onQuickNewPurchase,
    onOpenReports: () -> Unit = {}
) {
    val mamoColors = LocalMamoColors.current
    val mamoIcons = LocalMamoIcons.current
    val isDark = mamoColors.isDark
    val cur = state.settings.currencySymbol
    val m = state.dashboardMetrics
    var showPdfExportDialog by remember { mutableStateOf(false) }

    val cardBg = mamoColors.glassSurface
    val cardBorder = mamoColors.glassBorder
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textMuted = MaterialTheme.colorScheme.onSurfaceVariant

    val formattedTodayHeader = remember {
        SimpleDateFormat("EEEE، d MMMM yyyy", Locale.forLanguageTag("ar")).format(Date())
    }

    // Calculate yesterday's net sales for live % delta comparison
    val yesterdayDelta = remember(state.invoices, m.todaySales) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStart = cal.timeInMillis
        val yesterdaySales = state.invoices.map { it.invoice }
            .filter {
                it.invoiceType == InvoiceType.SALE &&
                    it.status == InvoiceStatus.POSTED &&
                    it.invoiceDateMs in yesterdayStart until todayStart
            }
            .sumOf { it.netTotal }

        when {
            yesterdaySales > 0.0 -> {
                val pct = (((m.todaySales - yesterdaySales) / yesterdaySales) * 100.0).roundToInt()
                val sign = if (pct >= 0) "+" else ""
                "$sign$pct% مقارنة بيوم أمس" to (pct >= 0)
            }
            m.todaySales > 0.0 -> "+100% مقارنة بيوم أمس" to true
            else -> "${m.todayInvoiceCount} فواتير اليوم" to true
        }
    }

    // Featured inventory rows: prioritize low stock first, then most active/recent items
    val movementProducts = remember(state.products) {
        state.products
            .sortedWith(
                compareByDescending<ProductEntity> { it.quantity <= it.minStockLevel }
                    .thenBy { it.quantity }
            )
            .take(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1) "ملخص اليوم" Heading + Date Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = mamoIcons.dashboard,
                        contentDescription = null,
                        tint = if (isDark) mamoColors.gold else PosLimeDark,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "ملخص اليوم",
                        color = textPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onOpenReports() }
                ) {
                    Text(
                        text = formattedTodayHeader,
                        color = textMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 2) Dark Hammer & Rising Chart Hero Sales Card ("صافي المبيعات")
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = PosCharcoal,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onOpenSales() }
                    .testTag("dashboard_net_sales_hero_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Left-half dark workshop hammer photography fading seamlessly into charcoal
                    Image(
                        painter = painterResource(id = R.drawable.img_sales_hammer_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                    )

                    // Smooth horizontal charcoal blend over the photo into the right stats half
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to PosCharcoal,
                                    0.48f to PosCharcoal.copy(alpha = 0.94f),
                                    0.72f to PosCharcoal.copy(alpha = 0.45f),
                                    1.0f to Color.Transparent
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start (Right in RTL): Net Sales figures
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1.25f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = mamoIcons.cash,
                                    contentDescription = null,
                                    tint = if (isDark) mamoColors.gold else PosLime,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "صافي المبيعات",
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ArabicFormatters.formatNumber(m.todaySales),
                                    color = Color.White,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = cur,
                                    color = Color(0xFFCBD5E1),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (yesterdayDelta.second) "▲" else "▼",
                                    color = if (yesterdayDelta.second) PosLime else PosOrange,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = yesterdayDelta.first,
                                    color = Color(0xFFCBD5E1),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }
                        }

                        // End (Left in RTL): Rising lime-green bar chart graphic
                        RisingLimeBarChartGraphic(
                            modifier = Modifier
                                .size(width = 96.dp, height = 74.dp)
                                .padding(end = 10.dp)
                        )
                    }
                }
            }
        }

        // 3) 4 Solid Quick-Action Tiles Row: بيع جديد | شراء | إضافة صنف | جرد
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PosQuickTile(
                    label = "بيع جديد",
                    icon = mamoIcons.sales,
                    container = PosLime,
                    contentColor = Color(0xFF182226),
                    tag = "quick_sale_btn",
                    onClick = onQuickNewSale,
                    modifier = Modifier.weight(1f)
                )
                PosQuickTile(
                    label = "شراء",
                    icon = mamoIcons.purchases,
                    container = PosOrange,
                    contentColor = Color.White,
                    tag = "quick_purchase_btn",
                    onClick = onQuickNewPurchase,
                    modifier = Modifier.weight(1f)
                )
                PosQuickTile(
                    label = "إضافة صنف",
                    icon = Icons.Default.AddCircle,
                    container = PosTileDark,
                    contentColor = Color.White,
                    tag = "quick_add_item_btn",
                    onClick = onQuickAddItem,
                    modifier = Modifier.weight(1f)
                )
                PosQuickTile(
                    label = "جرد",
                    icon = mamoIcons.inventory,
                    container = PosForest,
                    contentColor = Color.White,
                    tag = "quick_stocktake_btn",
                    onClick = onQuickStocktake,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4) "حركة المخزون" Header + Product Movement List Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = mamoIcons.inventory,
                            contentDescription = null,
                            tint = if (isDark) mamoColors.gold else PosLimeDark,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = "حركة المخزون",
                            color = textPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onNavigateInventoryAlerts() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "عرض الكل",
                            color = PosForest,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = PosForest,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (movementProducts.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = mamoIcons.store,
                                contentDescription = null,
                                tint = textMuted,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "لا توجد أصناف مضافة في المخزون بعد",
                                color = textPrimary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "اضغط على «إضافة صنف» لإدخال أول مادة خردوات.",
                                color = textMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            movementProducts.forEachIndexed { idx, product ->
                                val isLow = product.quantity <= product.minStockLevel
                                InventoryMovementRow(
                                    product = product,
                                    isLowStock = isLow,
                                    isDark = isDark,
                                    textPrimary = textPrimary,
                                    textMuted = textMuted,
                                    onClick = onNavigateInventoryAlerts
                                )
                                if (idx < movementProducts.lastIndex) {
                                    HorizontalDivider(
                                        color = if (isDark) Color(0xFF28343B) else PosHairline,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5) Bottom Low-Stock Megaphone Alert Banner
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (isDark) Color(0xFF1A2E23) else PosAlertMintBg,
                border = BorderStroke(1.dp, if (isDark) Color(0xFF2B4D39) else Color(0xFFD0E7D5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onNavigateInventoryAlerts() }
                    .testTag("dashboard_low_stock_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (m.lowStockCount > 0) Color(0xFF4CAF50) else PosForest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = if (m.lowStockCount > 0) {
                                "لديك ${m.lowStockCount} أصناف بمخزون منخفض يجب إعادة طلبها."
                            } else {
                                "جميع أصناف المخزون متوفرة بكميات آمنة."
                            },
                            color = if (isDark) Color(0xFFE2F4E6) else Color(0xFF1D3324),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFA7D7B2) else Color(0xFF2E5B3A),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 6) Compact Real-World Accounting Summary & Shortcuts Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactAccountTile(
                    title = "رصيد الصندوق",
                    value = ArabicFormatters.formatMoney(m.cashboxBalance, cur),
                    accent = PosForest,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    textPrimary = textPrimary,
                    textMuted = textMuted,
                    onClick = onQuickNewExpense,
                    modifier = Modifier.weight(1f)
                )
                CompactAccountTile(
                    title = "ديون العملاء",
                    value = ArabicFormatters.formatMoney(m.receivablesFromCustomers, cur),
                    accent = PosOrange,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    textPrimary = textPrimary,
                    textMuted = textMuted,
                    onClick = onNavigateDebts,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onOpenReports() }
                        .minimumInteractiveComponentSize()
                        .testTag("welcome_open_reports_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = mamoIcons.reports,
                            contentDescription = null,
                            tint = PosForest,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "التقارير والرسوم",
                            color = textPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { showPdfExportDialog = true }
                        .minimumInteractiveComponentSize()
                        .testTag("quick_pdf_export_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = mamoIcons.pdfExport,
                            contentDescription = null,
                            tint = if (isDark) mamoColors.gold else PosCharcoal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تصدير التقارير PDF",
                            color = textPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (showPdfExportDialog) {
                PdfExportCenterDialog(
                    viewModel = viewModel,
                    initialScope = PdfExportScope.FULL_ALL,
                    onDismiss = { showPdfExportDialog = false }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun PosQuickTile(
    label: String,
    icon: ImageVector,
    container: Color,
    contentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = container,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(84.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(28.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun InventoryMovementRow(
    product: ProductEntity,
    isLowStock: Boolean,
    isDark: Boolean,
    textPrimary: Color,
    textMuted: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = if (isDark) Color(0xFF243036) else Color(0xFFF3F5F4),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (product.imageUri.isNotBlank()) {
                    AsyncImage(
                        model = Uri.parse(product.imageUri),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val fallbackIcon = when {
                        product.category.contains("سباك") || product.name.contains("أنبوب") -> Icons.Default.Plumbing
                        product.category.contains("معد") || product.category.contains("يدو") -> Icons.Default.Build
                        else -> Icons.Default.Hardware
                    }
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = product.name,
                        tint = if (isDark) Color(0xFFCBD5E1) else Color(0xFF455A64),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = product.name,
                color = textPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = product.category.ifBlank { "أدوات ومعدات" },
                    color = textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isLowStock) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PosLowStockBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = PosLowStockRed,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "مخزون منخفض",
                                color = PosLowStockRed,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "الكمية المتوفرة",
                    color = textMuted,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = ArabicFormatters.formatNumber(product.quantity),
                    color = textPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = product.baseUnit.ifBlank { "قطعة" },
                    color = textMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CompactAccountTile(
    title: String,
    value: String,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textMuted: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = textMuted,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = value,
                color = textPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

@Composable
private fun RisingLimeBarChartGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barCount = 4
        val gap = w * 0.08f
        val barW = (w - gap * (barCount - 1)) / barCount
        val heights = floatArrayOf(0.28f, 0.45f, 0.62f, 0.80f)

        heights.forEachIndexed { idx, ratio ->
            val bh = h * ratio
            val x = idx * (barW + gap)
            val y = h - bh
            drawRoundRect(
                color = PosLime,
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }

        // Ascending green arrow line above the bars
        val start = Offset(w * 0.14f, h * 0.56f)
        val mid = Offset(w * 0.48f, h * 0.36f)
        val end = Offset(w * 0.90f, h * 0.08f)
        val arrowPath = Path().apply {
            moveTo(start.x, start.y)
            lineTo(mid.x, mid.y)
            lineTo(end.x, end.y)
        }
        drawPath(
            path = arrowPath,
            color = Color(0xFFB5EC46),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Arrowhead
        drawLine(
            color = Color(0xFFB5EC46),
            start = end,
            end = Offset(end.x - 10.dp.toPx(), end.y + 1.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFB5EC46),
            start = end,
            end = Offset(end.x - 2.dp.toPx(), end.y + 10.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
