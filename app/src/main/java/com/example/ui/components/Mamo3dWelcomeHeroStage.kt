package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMamoColors
import com.example.ui.theme.ReemKufiFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Mamo3dWelcomeHeroStage(
    storeName: String,
    managerName: String,
    activeStaffName: String?,
    currencyCode: String,
    isCashboxReconciled: Boolean,
    isSyncing: Boolean,
    lastSyncAtMs: Long,
    onSyncCloudNow: () -> Unit,
    onOpenReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mamoColors = LocalMamoColors.current
    val density = LocalDensity.current.density

    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }
    val animRotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "welcomeTiltX"
    )
    val animRotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "welcomeTiltY"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "welcome3dStage")
    val gearAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gearSpin"
    )
    val floatWave by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatWave"
    )
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    val effectiveStoreTitle = storeName.trim().ifBlank { "خردوات المامو" }
    val effectiveManager = managerName.trim().ifBlank { "أحمد نوار المامو" }

    // Outer extruded 3D pedestal shadow frame
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mamo_3d_welcome_stage")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDragCancel = {
                        targetRotX = 0f
                        targetRotY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    targetRotY = (targetRotY + dragAmount.x * 0.08f).coerceIn(-10f, 10f)
                    targetRotX = (targetRotX - dragAmount.y * 0.08f).coerceIn(-8f, 8f)
                }
            }
            .graphicsLayer {
                cameraDistance = 14f * density
                rotationX = animRotX + floatWave * 1.1f
                rotationY = animRotY
                translationY = floatWave * 3.dp.toPx()
            }
    ) {
        // 3D Bottom extrusion rim for genuine dimensional thickness
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = mamoColors.gold.copy(alpha = 0.28f),
            modifier = Modifier
                .matchParentSize()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
        ) {}

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF081933),
            shadowElevation = 16.dp,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        mamoColors.gold,
                        Color(0xFFFFF1B8),
                        mamoColors.gold.copy(alpha = 0.45f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Hero hardware artwork depth background
                Image(
                    painter = painterResource(id = R.drawable.img_mamo_3d_hero),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.32f)
                )

                // Animated 3D Hardware Gears, Isometric Hex-Nut & Specular Lighting Canvas
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@Canvas

                    // Moving metallic spotlight sheen
                    val sheenCenter = Offset(w * shimmerShift, h * 0.28f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                mamoColors.gold.copy(alpha = 0.20f),
                                Color(0xFF1F4D8F).copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = sheenCenter,
                            radius = maxOf(w, h) * 0.72f
                        )
                    )

                    // Depth Gradient Overlay
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD6051226),
                                Color(0xC20C2449),
                                Color(0xEE06142B)
                            )
                        )
                    )

                    // Large primary 3D rotating gear in corner
                    val bigCenter = Offset(w * 0.14f, h * 0.26f)
                    rotate(degrees = gearAngle, pivot = bigCenter) {
                        draw3dMetallicGear(
                            center = bigCenter,
                            outerRadius = 46.dp.toPx(),
                            innerRadius = 18.dp.toPx(),
                            teeth = 12,
                            primary = mamoColors.gold.copy(alpha = 0.26f),
                            highlight = Color(0x66FFF0B3)
                        )
                    }

                    // Interlocking counter-rotating steel gear
                    val smallCenter = Offset(w * 0.27f, h * 0.42f)
                    rotate(degrees = -gearAngle * 1.4f, pivot = smallCenter) {
                        draw3dMetallicGear(
                            center = smallCenter,
                            outerRadius = 26.dp.toPx(),
                            innerRadius = 10.dp.toPx(),
                            teeth = 8,
                            primary = Color(0x3370A5F8),
                            highlight = Color(0x44CBE0FF)
                        )
                    }

                    // Isometric 3D extruded hex-nut emblem floating on opposite corner
                    val hexCenter = Offset(w * 0.87f, h * 0.25f)
                    rotate(degrees = floatWave * 10f, pivot = hexCenter) {
                        drawIsometricHexNut(
                            center = hexCenter,
                            radius = 24.dp.toPx(),
                            color = mamoColors.gold.copy(alpha = 0.34f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Welcome Eyebrow & 3D Emblem Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = mamoColors.gold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, mamoColors.gold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = mamoColors.gold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "شاشة الترحيب ثلاثية الأبعاد 3D",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = mamoColors.gold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Floating 3D Hardware Crest Medallion
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF102A54),
                            shadowElevation = 10.dp,
                            border = BorderStroke(
                                1.6.dp,
                                Brush.verticalGradient(listOf(Color(0xFFFFE69A), mamoColors.gold))
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .graphicsLayer {
                                    rotationZ = floatWave * 4f
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Handyman,
                                    contentDescription = "شعار متجر خردوات المامو",
                                    tint = mamoColors.gold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    // Prominent Welcome Store Title & Management Signature
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "أهلاً وسهلاً بكم في",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFCDE0F9)
                        )
                        Text(
                            text = "متجر $effectiveStoreTitle",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = ReemKufiFontFamily,
                                fontSize = 25.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0x28E5B84B),
                            border = BorderStroke(1.dp, mamoColors.gold.copy(alpha = 0.50f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "الإدارة المعتمدة",
                                    tint = mamoColors.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "بإدارة الأستاذ: $effectiveManager",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFE8A3)
                                )
                            }
                        }
                    }

                    // Store Live Status Pills
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!activeStaffName.isNullOrBlank()) {
                            StatusPill(
                                text = "الموظف: $activeStaffName",
                                color = Color(0xFFE2ECFA),
                                backgroundColor = Color(0x22FFFFFF)
                            )
                        }
                        StatusPill(
                            text = if (isCashboxReconciled) "الصندوق مطابق 100%" else "تنبيه مطابقة الصندوق",
                            color = if (isCashboxReconciled) Color(0xFF6EE7B7) else mamoColors.warning,
                            backgroundColor = Color(0x22FFFFFF)
                        )
                        StatusPill(
                            text = "العملة: $currencyCode",
                            color = mamoColors.gold,
                            backgroundColor = Color(0x22FFFFFF)
                        )
                    }

                    // Interactive Actions Row: Firestore Reports + Cloud Sync
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onOpenReports,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = mamoColors.gold,
                                contentColor = Color(0xFF0A192F)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("welcome_open_reports_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = "فتح تقارير المبيعات والمشتريات",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تقارير المبيعات والمشتريات",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onSyncCloudNow,
                            enabled = !isSyncing,
                            border = BorderStroke(1.2.dp, mamoColors.gold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = mamoColors.gold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("dashboard_sync_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = mamoColors.gold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (lastSyncAtMs > 0L) Icons.Default.CloudDone else Icons.Default.CloudSync,
                                    contentDescription = "مزامنة سحابية",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مزامنة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.draw3dMetallicGear(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    teeth: Int,
    primary: Color,
    highlight: Color
) {
    val bodyRadius = outerRadius * 0.80f
    val toothPath = Path()
    val step = (2.0 * PI / teeth)
    for (i in 0 until teeth) {
        val a0 = i * step
        val a1 = a0 + step * 0.22
        val a2 = a0 + step * 0.50
        val a3 = a0 + step * 0.72
        val p0 = Offset(center.x + (bodyRadius * cos(a0)).toFloat(), center.y + (bodyRadius * sin(a0)).toFloat())
        val p1 = Offset(center.x + (outerRadius * cos(a1)).toFloat(), center.y + (outerRadius * sin(a1)).toFloat())
        val p2 = Offset(center.x + (outerRadius * cos(a2)).toFloat(), center.y + (outerRadius * sin(a2)).toFloat())
        val p3 = Offset(center.x + (bodyRadius * cos(a3)).toFloat(), center.y + (bodyRadius * sin(a3)).toFloat())
        if (i == 0) toothPath.moveTo(p0.x, p0.y) else toothPath.lineTo(p0.x, p0.y)
        toothPath.lineTo(p1.x, p1.y)
        toothPath.lineTo(p2.x, p2.y)
        toothPath.lineTo(p3.x, p3.y)
    }
    toothPath.close()

    drawPath(path = toothPath, color = primary)
    drawPath(path = toothPath, color = highlight, style = Stroke(width = 1.4.dp.toPx()))
    drawCircle(
        color = Color(0xFF0A1B38).copy(alpha = 0.85f),
        radius = innerRadius,
        center = center
    )
    drawCircle(
        color = highlight,
        radius = innerRadius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawIsometricHexNut(
    center: Offset,
    radius: Float,
    color: Color
) {
    val depthOffset = Offset(4.dp.toPx(), 6.dp.toPx())
    val backPath = Path()
    val frontPath = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0) * i
        val fx = center.x + (radius * cos(angle)).toFloat()
        val fy = center.y + (radius * sin(angle) * 0.82f).toFloat()
        val bx = fx + depthOffset.x
        val by = fy + depthOffset.y
        if (i == 0) {
            frontPath.moveTo(fx, fy)
            backPath.moveTo(bx, by)
        } else {
            frontPath.lineTo(fx, fy)
            backPath.lineTo(bx, by)
        }
    }
    frontPath.close()
    backPath.close()

    drawPath(path = backPath, color = color.copy(alpha = color.alpha * 0.55f))
    drawPath(path = frontPath, color = color)
    drawPath(path = frontPath, color = Color(0x88FFF3C4), style = Stroke(width = 1.5.dp.toPx()))
    drawCircle(
        color = Color(0xFF0A1B38).copy(alpha = 0.8f),
        radius = radius * 0.42f,
        center = center
    )
}
