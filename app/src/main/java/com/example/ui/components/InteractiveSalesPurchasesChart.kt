package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AreaChart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FirestoreReportsUiState
import com.example.ui.SalesPurchasesBucket
import com.example.ui.theme.LocalMamoColors
import com.example.utils.ArabicFormatters
import kotlin.math.roundToInt

enum class InteractiveChartMode(val titleAr: String, val icon: ImageVector) {
    BAR("أعمدة", Icons.Default.BarChart),
    AREA("مساحة", Icons.Default.AreaChart),
    LINE("خطي", Icons.AutoMirrored.Filled.ShowChart)
}

@Composable
fun InteractiveSalesPurchasesChartCard(
    reportState: FirestoreReportsUiState,
    periodLabel: String,
    currencySymbol: String,
    isSyncing: Boolean,
    pendingSyncCount: Int,
    localInvoicesCount: Int,
    onSyncNow: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mamoColors = LocalMamoColors.current
    var chartMode by remember { mutableStateOf(InteractiveChartMode.BAR) }
    var showSales by remember { mutableStateOf(true) }
    var showPurchases by remember { mutableStateOf(true) }
    var selectedBucketIndex by remember { mutableIntStateOf(-1) }

    val salesColor = mamoColors.profit
    val purchasesColor = mamoColors.gold

    GlassCard(
        highlightGold = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("firestore_interactive_chart_card")
    ) {
        // Header: Cloud Firestore Badge & Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "الرسوم البيانية التفاعلية للمبيعات والمشتريات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isLive = reportState is FirestoreReportsUiState.Ready
                    val isUnauth = reportState is FirestoreReportsUiState.Unauthenticated
                    Icon(
                        imageVector = when {
                            isUnauth -> Icons.Default.CloudOff
                            isLive -> Icons.Default.CloudDone
                            else -> Icons.Default.CloudSync
                        },
                        contentDescription = "حالة الاتصال بـ Firestore",
                        tint = when {
                            isLive -> salesColor
                            isUnauth -> mamoColors.warning
                            else -> mamoColors.gold
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (reportState) {
                            is FirestoreReportsUiState.Ready -> "مباشر من Firestore • الفترة: $periodLabel"
                            FirestoreReportsUiState.Loading -> "جاري قراءة Firestore • $periodLabel"
                            FirestoreReportsUiState.Unauthenticated -> "غير مسجل بحساب Google"
                            is FirestoreReportsUiState.Error -> "تعذر الاتصال بـ Firestore"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (reportState !is FirestoreReportsUiState.Unauthenticated) {
                    IconButton(
                        onClick = onSyncNow,
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("chart_sync_firestore_btn")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = mamoColors.gold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "مزامنة الفواتير مع Firestore",
                                tint = mamoColors.gold
                            )
                        }
                    }
                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("chart_refresh_firestore_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تحديث بيانات Firestore",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (reportState) {
            FirestoreReportsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = mamoColors.gold)
                        Text(
                            text = "جاري تحميل بيانات المبيعات والمشتريات من Firestore...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            FirestoreReportsUiState.Unauthenticated -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, mamoColors.warning.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("firestore_unauthenticated_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "تسجيل الدخول مطلوب",
                            tint = mamoColors.warning,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "الرسوم السحابية تعتمد على بيانات Firestore",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "يرجى ربط حساب Google من شاشة الدخول أو الإعدادات لعرض تقارير المبيعات والمشتريات الحية من قاعدة بيانات Firestore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is FirestoreReportsUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = mamoColors.loss.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, mamoColors.loss.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = reportState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = mamoColors.loss
                        )
                        OutlinedButton(
                            onClick = onRetry,
                            modifier = Modifier.testTag("firestore_report_retry_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعادة المحاولة")
                        }
                    }
                }
            }

            is FirestoreReportsUiState.Ready -> {
                val buckets = reportState.buckets
                LaunchedEffect(buckets) {
                    selectedBucketIndex = buckets.indexOfLast { it.salesTotal > 0.0 || it.purchasesTotal > 0.0 }
                        .takeIf { it >= 0 }
                        ?: if (buckets.isNotEmpty()) buckets.lastIndex else -1
                }

                // Chart Mode Selector (Bar / Area / Line)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InteractiveChartMode.entries.forEach { mode ->
                        FilterChip(
                            selected = chartMode == mode,
                            onClick = { chartMode = mode },
                            leadingIcon = {
                                Icon(
                                    imageVector = mode.icon,
                                    contentDescription = mode.titleAr,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(mode.titleAr, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chart_mode_${mode.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive Legend Toggles (like Recharts <Legend />)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartSeriesLegendToggle(
                        label = "المبيعات (${reportState.salesInvoiceCount})",
                        color = salesColor,
                        selected = showSales,
                        tag = "legend_toggle_sales",
                        onClick = {
                            if (!showSales || showPurchases) showSales = !showSales
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ChartSeriesLegendToggle(
                        label = "المشتريات (${reportState.purchasesInvoiceCount})",
                        color = purchasesColor,
                        selected = showPurchases,
                        tag = "legend_toggle_purchases",
                        onClick = {
                            if (!showPurchases || showSales) showPurchases = !showPurchases
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive Crosshair Tooltip Banner (like Recharts <Tooltip />)
                val activeBucket = buckets.getOrNull(selectedBucketIndex)
                AnimatedVisibility(visible = activeBucket != null) {
                    if (activeBucket != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, mamoColors.gold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("chart_active_tooltip")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeBucket.periodDetail,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TouchApp,
                                            contentDescription = null,
                                            tint = mamoColors.gold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "اسحب للمقارنة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (showSales) {
                                        Text(
                                            text = "مبيعات (${activeBucket.salesCount}): ${ArabicFormatters.formatMoney(activeBucket.salesTotal, currencySymbol)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = salesColor
                                        )
                                    }
                                    if (showPurchases) {
                                        Text(
                                            text = "مشتريات (${activeBucket.purchasesCount}): ${ArabicFormatters.formatMoney(activeBucket.purchasesTotal, currencySymbol)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = purchasesColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Main Interactive Chart Canvas
                val salesScale by animateFloatAsState(
                    targetValue = if (showSales) 1f else 0f,
                    animationSpec = tween(320, easing = FastOutSlowInEasing),
                    label = "salesSeriesScale"
                )
                val purchasesScale by animateFloatAsState(
                    targetValue = if (showPurchases) 1f else 0f,
                    animationSpec = tween(320, easing = FastOutSlowInEasing),
                    label = "purchasesSeriesScale"
                )
                val chartSweepProgress by animateFloatAsState(
                    targetValue = if (buckets.isNotEmpty()) 1f else 0f,
                    animationSpec = tween(480, easing = FastOutSlowInEasing),
                    label = "chartReveal"
                )

                val textMeasurer = rememberTextMeasurer()
                val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                val highlightLineColor = mamoColors.gold
                val dotBorderColor = MaterialTheme.colorScheme.surface

                val hasCloudData = buckets.any { it.salesTotal > 0.0 || it.purchasesTotal > 0.0 }
                if (!hasCloudData && localInvoicesCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = mamoColors.gold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, mamoColors.gold.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "لا توجد فواتير في Firestore لهذه الفترة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (pendingSyncCount > 0) "لديك $pendingSyncCount سجلات جاهزة للمزامنة السحابية" else "قم برفع فواتيرك الحالية لتظهر بالرسم البياني السحابي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onSyncNow,
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = mamoColors.gold,
                                    contentColor = Color(0xFF0A192F)
                                ),
                                modifier = Modifier.testTag("empty_chart_sync_now_btn")
                            ) {
                                Text("مزامنة الآن", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f))
                        .padding(top = 10.dp, bottom = 6.dp, start = 6.dp, end = 6.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("sales_purchases_chart_canvas")
                            .pointerInput(buckets) {
                                if (buckets.isEmpty()) return@pointerInput
                                val leftPadPx = 46.dp.toPx()
                                val rightPadPx = 12.dp.toPx()
                                fun indexFromX(x: Float): Int {
                                    val chartW = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)
                                    val frac = ((x - leftPadPx) / chartW).coerceIn(0f, 1f)
                                    return (frac * (buckets.size - 1)).roundToInt().coerceIn(0, buckets.lastIndex)
                                }
                                detectTapGestures { offset ->
                                    selectedBucketIndex = indexFromX(offset.x)
                                }
                            }
                            .pointerInput(buckets) {
                                if (buckets.isEmpty()) return@pointerInput
                                val leftPadPx = 46.dp.toPx()
                                val rightPadPx = 12.dp.toPx()
                                fun indexFromX(x: Float): Int {
                                    val chartW = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)
                                    val frac = ((x - leftPadPx) / chartW).coerceIn(0f, 1f)
                                    return (frac * (buckets.size - 1)).roundToInt().coerceIn(0, buckets.lastIndex)
                                }
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    selectedBucketIndex = indexFromX(change.position.x)
                                }
                            }
                    ) {
                        if (buckets.isEmpty()) return@Canvas
                        val leftPad = 46.dp.toPx()
                        val rightPad = 12.dp.toPx()
                        val topPad = 10.dp.toPx()
                        val bottomPad = 24.dp.toPx()
                        val plotWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                        val bottomY = topPad + plotHeight

                        val maxVal = buckets.maxOf { b ->
                            val s = if (showSales) b.salesTotal else 0.0
                            val p = if (showPurchases) b.purchasesTotal else 0.0
                            maxOf(s, p)
                        }.coerceAtLeast(100.0)

                        // CartesianGrid horizontal dashed lines + Y-axis labels
                        val gridSteps = 4
                        val axisStyle = TextStyle(color = labelColor, fontSize = 10.sp)
                        for (i in 0..gridSteps) {
                            val ratio = i / gridSteps.toFloat()
                            val y = bottomY - plotHeight * ratio
                            drawLine(
                                color = gridColor,
                                start = Offset(leftPad, y),
                                end = Offset(leftPad + plotWidth, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (i == 0) null else PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                            )
                            val tickValue = maxVal * ratio
                            val tickText = formatCompactAxisValue(tickValue)
                            val measured = textMeasurer.measure(tickText, style = axisStyle)
                            drawText(
                                textLayoutResult = measured,
                                topLeft = Offset(
                                    x = (leftPad - measured.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                                    y = (y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height)
                                )
                            )
                        }

                        // Compute X positions
                        val n = buckets.size
                        val slotWidth = plotWidth / n.coerceAtLeast(1)
                        fun centerX(index: Int): Float =
                            if (n == 1) leftPad + plotWidth / 2f else leftPad + slotWidth * index + slotWidth / 2f

                        // Crosshair vertical line for active bucket
                        if (selectedBucketIndex in buckets.indices) {
                            val cx = centerX(selectedBucketIndex)
                            drawLine(
                                color = highlightLineColor.copy(alpha = 0.75f),
                                start = Offset(cx, topPad),
                                end = Offset(cx, bottomY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                            )
                        }

                        // Render Series based on selected Chart Mode
                        when (chartMode) {
                            InteractiveChartMode.BAR -> {
                                val dualVisible = salesScale > 0.05f && purchasesScale > 0.05f
                                val rawBarW = if (dualVisible) {
                                    (slotWidth * 0.34f).coerceIn(4.dp.toPx(), 18.dp.toPx())
                                } else {
                                    (slotWidth * 0.56f).coerceIn(6.dp.toPx(), 26.dp.toPx())
                                }
                                val barGap = if (dualVisible) (slotWidth * 0.08f).coerceIn(2.dp.toPx(), 6.dp.toPx()) else 0f

                                buckets.forEachIndexed { idx, bucket ->
                                    val cx = centerX(idx)
                                    val isSelected = idx == selectedBucketIndex
                                    if (isSelected) {
                                        drawRoundRect(
                                            color = highlightLineColor.copy(alpha = 0.10f),
                                            topLeft = Offset(cx - slotWidth * 0.46f, topPad),
                                            size = Size(slotWidth * 0.92f, plotHeight),
                                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                        )
                                    }

                                    if (salesScale > 0.02f) {
                                        val sHeight = ((bucket.salesTotal / maxVal).toFloat() * plotHeight * chartSweepProgress * salesScale)
                                            .coerceIn(0f, plotHeight)
                                        if (sHeight > 0.5f) {
                                            val x = if (dualVisible) cx - barGap / 2f - rawBarW else cx - rawBarW / 2f
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(salesColor, salesColor.copy(alpha = 0.68f)),
                                                    startY = bottomY - sHeight,
                                                    endY = bottomY
                                                ),
                                                topLeft = Offset(x, bottomY - sHeight),
                                                size = Size(rawBarW, sHeight),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                            )
                                        }
                                    }

                                    if (purchasesScale > 0.02f) {
                                        val pHeight = ((bucket.purchasesTotal / maxVal).toFloat() * plotHeight * chartSweepProgress * purchasesScale)
                                            .coerceIn(0f, plotHeight)
                                        if (pHeight > 0.5f) {
                                            val x = if (dualVisible) cx + barGap / 2f else cx - rawBarW / 2f
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(purchasesColor, purchasesColor.copy(alpha = 0.68f)),
                                                    startY = bottomY - pHeight,
                                                    endY = bottomY
                                                ),
                                                topLeft = Offset(x, bottomY - pHeight),
                                                size = Size(rawBarW, pHeight),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                            )
                                        }
                                    }
                                }
                            }

                            InteractiveChartMode.AREA, InteractiveChartMode.LINE -> {
                                val fillArea = chartMode == InteractiveChartMode.AREA
                                if (salesScale > 0.02f) {
                                    val points = buckets.mapIndexed { idx, bucket ->
                                        val ratio = (bucket.salesTotal / maxVal).toFloat() * chartSweepProgress * salesScale
                                        Offset(centerX(idx), bottomY - ratio.coerceIn(0f, 1f) * plotHeight)
                                    }
                                    drawSmoothRechartsSeries(
                                        points = points,
                                        bottomY = bottomY,
                                        strokeColor = salesColor,
                                        fillGradient = fillArea,
                                        selectedIndex = selectedBucketIndex,
                                        dotBorderColor = dotBorderColor
                                    )
                                }
                                if (purchasesScale > 0.02f) {
                                    val points = buckets.mapIndexed { idx, bucket ->
                                        val ratio = (bucket.purchasesTotal / maxVal).toFloat() * chartSweepProgress * purchasesScale
                                        Offset(centerX(idx), bottomY - ratio.coerceIn(0f, 1f) * plotHeight)
                                    }
                                    drawSmoothRechartsSeries(
                                        points = points,
                                        bottomY = bottomY,
                                        strokeColor = purchasesColor,
                                        fillGradient = fillArea,
                                        selectedIndex = selectedBucketIndex,
                                        dotBorderColor = dotBorderColor
                                    )
                                }
                            }
                        }

                        // X-Axis Labels with smart skip so labels never collide
                        val step = when {
                            n <= 7 -> 1
                            n <= 15 -> 2
                            n <= 24 -> 4
                            else -> 5
                        }
                        buckets.forEachIndexed { idx, bucket ->
                            val shouldDraw = idx % step == 0 || idx == n - 1
                            if (shouldDraw) {
                                val measured = textMeasurer.measure(
                                    bucket.label,
                                    style = axisStyle.copy(
                                        fontWeight = if (idx == selectedBucketIndex) FontWeight.Bold else FontWeight.Normal,
                                        color = if (idx == selectedBucketIndex) highlightLineColor else labelColor
                                    )
                                )
                                val labelX = (centerX(idx) - measured.size.width / 2f)
                                    .coerceIn(leftPad, size.width - measured.size.width - 2f)
                                drawText(
                                    textLayoutResult = measured,
                                    topLeft = Offset(labelX, bottomY + 5.dp.toPx())
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Period Summary Totals Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMetricTile(
                        title = "إجمالي المبيعات",
                        value = ArabicFormatters.formatMoney(reportState.totalSales, currencySymbol),
                        color = salesColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricTile(
                        title = "إجمالي المشتريات",
                        value = ArabicFormatters.formatMoney(reportState.totalPurchases, currencySymbol),
                        color = purchasesColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricTile(
                        title = "صافي الفرق",
                        value = ArabicFormatters.formatMoney(reportState.netMargin, currencySymbol),
                        color = if (reportState.netMargin >= 0.0) mamoColors.profit else mamoColors.loss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSmoothRechartsSeries(
    points: List<Offset>,
    bottomY: Float,
    strokeColor: Color,
    fillGradient: Boolean,
    selectedIndex: Int,
    dotBorderColor: Color
) {
    if (points.isEmpty()) return
    val strokePath = Path()
    strokePath.moveTo(points.first().x, points.first().y)
    for (i in 0 until points.lastIndex) {
        val p0 = points[i]
        val p1 = points[i + 1]
        val midX = (p0.x + p1.x) / 2f
        strokePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
    }

    if (fillGradient) {
        val areaPath = Path().apply {
            addPath(strokePath)
            lineTo(points.last().x, bottomY)
            lineTo(points.first().x, bottomY)
            close()
        }
        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    strokeColor.copy(alpha = 0.34f),
                    strokeColor.copy(alpha = 0.03f)
                ),
                startY = points.minOf { it.y },
                endY = bottomY
            )
        )
    }

    drawPath(
        path = strokePath,
        color = strokeColor,
        style = Stroke(
            width = 2.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    points.forEachIndexed { idx, pt ->
        val isSel = idx == selectedIndex
        val outerR = if (isSel) 5.5.dp.toPx() else 3.dp.toPx()
        drawCircle(color = dotBorderColor, radius = outerR + 1.5.dp.toPx(), center = pt)
        drawCircle(color = strokeColor, radius = outerR, center = pt)
    }
}

@Composable
private fun ChartSeriesLegendToggle(
    label: String,
    color: Color,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (selected) color.copy(alpha = 0.65f) else Color.Transparent),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (selected) color else color.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryMetricTile(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatCompactAxisValue(value: Double): String {
    return when {
        value <= 0.0 -> "0"
        value >= 1_000_000.0 -> String.format("%.1fM", value / 1_000_000.0)
        value >= 1_000.0 -> String.format("%.0fK", value / 1_000.0)
        else -> value.roundToInt().toString()
    }
}
