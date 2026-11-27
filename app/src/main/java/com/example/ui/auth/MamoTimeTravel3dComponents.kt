package com.example.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StaffUserEntity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val WarpDeepSpace = Color(0xFF050E1E)
private val WarpRoyalNavy = Color(0xFF0A1D3D)
private val WarpElectricBlue = Color(0xFF1E88FF)
private val WarpCyanGlow = Color(0xFF38BDF8)
private val WarpGoldWarm = Color(0xFFE5B84B)
private val WarpPearlWhite = Color(0xFFF8FAFC)
private val WarpAmberAccent = Color(0xFFF59E0B)

private data class WarpStarParticle(
    val angleRad: Float,
    val radialOffset: Float,
    val initialDepth: Float,
    val speedFactor: Float,
    val colorKind: Int,
    val baseRadius: Float
)

@Composable
fun TimeTravel3dWarpBackdrop(
    isDarkTheme: Boolean,
    slowZoomScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "mamo_time_travel_warp")

    // Continuous linear phase driving slow cosmic space-time zoom from the vanishing point
    val warpTimeline by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "warp_timeline"
    )
    val twinkleAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "warp_twinkle"
    )
    val gearDegrees by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "warp_gear_spin"
    )

    val warpStars = remember {
        List(58) { idx ->
            val goldenAngle = 2.399963f * idx
            WarpStarParticle(
                angleRad = goldenAngle,
                radialOffset = 0.08f + ((idx * 17) % 100) / 110f,
                initialDepth = ((idx * 31) % 100) / 100f,
                speedFactor = 0.75f + ((idx % 5) * 0.14f),
                colorKind = idx % 3,
                baseRadius = 1.6f + (idx % 4) * 0.9f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = slowZoomScale
                scaleY = slowZoomScale
            }
    ) {
        // Depth 3D Hardware Studio Wallpaper gently zooming
        Image(
            painter = painterResource(id = R.drawable.img_mamo_3d_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDarkTheme) 0.24f else 0.16f)
        )

        // Volumetric cosmic radial glows
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val portalCenter = Offset(w * 0.5f, h * 0.34f)
                    val portalBrush = Brush.radialGradient(
                        colors = listOf(
                            WarpCyanGlow.copy(alpha = 0.24f),
                            WarpElectricBlue.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = portalCenter,
                        radius = maxOf(w, h) * 0.62f
                    )
                    val goldCenter = Offset(w * 0.85f, h * 0.20f)
                    val goldBrush = Brush.radialGradient(
                        colors = listOf(
                            WarpAmberAccent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f),
                            Color.Transparent
                        ),
                        center = goldCenter,
                        radius = w * 0.48f
                    )
                    onDrawBehind {
                        drawCircle(brush = portalBrush, radius = maxOf(w, h) * 0.62f, center = portalCenter)
                        drawCircle(brush = goldBrush, radius = w * 0.48f, center = goldCenter)
                    }
                }
        )

        // Slow Time-Travel Warp Field Canvas:
        // 1) Expanding Concentric Chrono-Portal Rings
        // 2) 3D Perspective Star & Light-Streak Tunnel radiating smoothly outward
        // 3) Luminous 3D Moon & Rotating 3D Hardware Gears/Hex Nuts/Wrench
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val vanishX = w * 0.50f
            val vanishY = h * 0.33f
            val maxSpread = maxOf(w, h) * 0.92f

            // A) Concentric 3D Time-Portal Rings expanding slowly outward
            val ringCount = 5
            for (rIdx in 0 until ringCount) {
                val p = (warpTimeline + rIdx.toFloat() / ringCount) % 1f
                // Exponential perspective expansion mimics moving smoothly forward through depth
                val scaleCurve = p * p * 1.15f + 0.06f
                val radius = maxSpread * scaleCurve
                val fadeAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.28f
                val ringColor = if (rIdx % 2 == 0) WarpCyanGlow else WarpGoldWarm

                drawCircle(
                    color = ringColor.copy(alpha = fadeAlpha),
                    radius = radius,
                    center = Offset(vanishX, vanishY),
                    style = Stroke(width = (1.2f + 2.4f * p).dp.toPx())
                )
            }

            // B) Slow Time-Travel 3D Starfield & Light Trails
            warpStars.forEach { star ->
                val depthProgress = (star.initialDepth + warpTimeline * star.speedFactor) % 1f
                // Depth factor accelerates smoothly as particle gets closer to camera
                val zPerspective = depthProgress * depthProgress
                val headDist = (star.radialOffset * 0.18f + zPerspective * 1.12f) * maxSpread
                val tailDist = (headDist - (14f + zPerspective * 48f).dp.toPx()).coerceAtLeast(0f)

                val cosA = cos(star.angleRad)
                val sinA = sin(star.angleRad)
                val headPos = Offset(vanishX + cosA * headDist, vanishY + sinA * headDist)
                val tailPos = Offset(vanishX + cosA * tailDist, vanishY + sinA * tailDist)

                val starAlpha = sin(depthProgress * PI).toFloat().coerceIn(0f, 1f)
                val starTint = when (star.colorKind) {
                    0 -> WarpCyanGlow
                    1 -> WarpGoldWarm
                    else -> WarpPearlWhite
                }

                // Soft cosmic trail behind each zooming star
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, starTint.copy(alpha = 0.65f * starAlpha)),
                        start = tailPos,
                        end = headPos
                    ),
                    start = tailPos,
                    end = headPos,
                    strokeWidth = (star.baseRadius * (0.5f + depthProgress)).coerceIn(1f, 4.2f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = starTint.copy(alpha = 0.9f * starAlpha),
                    radius = (star.baseRadius * (0.55f + depthProgress * 0.9f)),
                    center = headPos
                )
            }

            // C) Luminous 3D Moon gently bobbing in upper sky
            val moonRadius = (minOf(w, h) * 0.082f).coerceIn(26f, 42f)
            val moonCx = w * 0.85f
            val moonCy = h * 0.12f + sin(twinkleAngle) * 5f
            val moonPulse = 0.86f + 0.14f * sin(twinkleAngle)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.34f * moonPulse),
                        WarpGoldWarm.copy(alpha = 0.12f * moonPulse),
                        Color.Transparent
                    ),
                    center = Offset(moonCx, moonCy),
                    radius = moonRadius * 2.5f
                ),
                radius = moonRadius * 2.5f,
                center = Offset(moonCx, moonCy)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFD99B26), Color(0xFF475569)),
                    center = Offset(moonCx - moonRadius * 0.3f, moonCy - moonRadius * 0.3f),
                    radius = moonRadius * 1.4f
                ),
                radius = moonRadius,
                center = Offset(moonCx, moonCy)
            )
            drawCircle(
                color = Color(0xAAFFFBEB),
                radius = moonRadius,
                center = Offset(moonCx, moonCy),
                style = Stroke(width = 1.4f)
            )

            // D) Floating 3D Hardware Gears & Hex-Nuts
            drawFloating3dGear(
                center = Offset(w * 0.13f, h * 0.15f + sin(twinkleAngle) * 6f),
                outerR = (minOf(w, h) * 0.08f).coerceIn(24f, 40f),
                teeth = 8,
                rotationDeg = gearDegrees,
                tint = WarpGoldWarm
            )
            drawFloating3dHexNut(
                center = Offset(w * 0.10f, h * 0.50f + cos(twinkleAngle) * 7f),
                radius = 22f,
                depth = Offset(6f, 7f),
                tint = WarpCyanGlow
            )
            drawFloating3dGear(
                center = Offset(w * 0.88f, h * 0.86f + cos(twinkleAngle) * 5f),
                outerR = 30f,
                teeth = 10,
                rotationDeg = -gearDegrees * 0.8f,
                tint = WarpCyanGlow
            )
            drawFloating3dHexNut(
                center = Offset(w * 0.12f, h * 0.88f + sin(twinkleAngle + 2f) * 6f),
                radius = 19f,
                depth = Offset(-5f, 6f),
                tint = WarpGoldWarm
            )
        }
    }
}

@Composable
fun Mamo3dCodeKeypadPanel(
    code: String,
    codeVisible: Boolean,
    onToggleCodeVisible: () -> Unit,
    staffList: List<StaffUserEntity>,
    selectedStaffId: Long?,
    onSelectStaffId: (Long?) -> Unit,
    onAppendDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearCode: () -> Unit,
    onSubmitCode: () -> Unit,
    isDarkTheme: Boolean,
    isEnglish: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val approvedStaff = remember(staffList) {
        staffList.filter { it.isActive && it.approvalStatus == com.example.data.local.ApprovalStatus.APPROVED }
    }
    val textPrimary = if (isDarkTheme) WarpPearlWhite else WarpRoyalNavy
    val textSecondary = if (isDarkTheme) Color(0xFFB3C4DB) else Color(0xFF475569)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mamo_3d_code_keypad_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Optional Staff Selector Pills so user can choose an account OR auto-match code
        if (approvedStaff.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedStaffId == null,
                        onClick = { onSelectStaffId(null) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (isEnglish) "Auto by Code" else "دخول تلقائي بالكود",
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarpGoldWarm.copy(alpha = 0.22f),
                            selectedLabelColor = if (isDarkTheme) WarpGoldWarm else WarpRoyalNavy
                        ),
                        modifier = Modifier.testTag("code_staff_auto_chip")
                    )
                }
                items(approvedStaff, key = { it.id }) { staff ->
                    FilterChip(
                        selected = selectedStaffId == staff.id,
                        onClick = { onSelectStaffId(staff.id) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(staff.name, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarpElectricBlue.copy(alpha = 0.24f),
                            selectedLabelColor = if (isDarkTheme) WarpCyanGlow else WarpElectricBlue
                        ),
                        modifier = Modifier.testTag("code_staff_chip_${staff.id}")
                    )
                }
            }
        }

        // 3D Holographic Code Vault Display
        val slotCount = maxOf(6, code.length)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDarkTheme) Color(0xAA07162E) else Color(0xFFF1F6FF),
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        WarpCyanGlow.copy(alpha = 0.75f),
                        WarpGoldWarm.copy(alpha = 0.85f),
                        WarpCyanGlow.copy(alpha = 0.75f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    cameraDistance = 12f * density
                    rotationX = 4f
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val displayChars = code.take(8)
                    val shownSlots = maxOf(4, displayChars.length).coerceAtMost(8)
                    for (idx in 0 until shownSlots) {
                        val filled = idx < displayChars.length
                        val nodeBorder by animateColorAsState(
                            targetValue = if (filled) WarpGoldWarm else textSecondary.copy(alpha = 0.35f),
                            animationSpec = tween(180),
                            label = "code_node_border"
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (filled) {
                                WarpElectricBlue.copy(alpha = if (isDarkTheme) 0.34f else 0.16f)
                            } else {
                                Color.Transparent
                            },
                            border = BorderStroke(1.3.dp, nodeBorder),
                            shadowElevation = if (filled) 6.dp else 0.dp,
                            modifier = Modifier.size(width = 36.dp, height = 42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (filled) {
                                    Text(
                                        text = if (codeVisible) displayChars[idx].toString() else "●",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDarkTheme) WarpGoldWarm else WarpRoyalNavy
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(textSecondary.copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleCodeVisible,
                    modifier = Modifier.testTag("code_toggle_visibility_btn")
                ) {
                    Icon(
                        imageVector = if (codeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (codeVisible) "إخفاء الكود" else "إظهار الكود",
                        tint = textSecondary
                    )
                }
            }
        }

        // Keep numeric grid LTR so 1-2-3 is always natural left-to-right even in Arabic UI
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { rowDigits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        rowDigits.forEach { digit ->
                            Keypad3dButton(
                                label = digit,
                                isDarkTheme = isDarkTheme,
                                accentColor = WarpCyanGlow,
                                onClick = { onAppendDigit(digit) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pin_key_$digit")
                            )
                        }
                    }
                }

                // Bottom Row: Backspace | 0 | Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Keypad3dActionButton(
                        contentDescription = if (isEnglish) "Backspace" else "مسح خانة",
                        isDarkTheme = isDarkTheme,
                        tint = WarpAmberAccent,
                        onClick = onBackspace,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_key_backspace")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = null,
                            tint = WarpAmberAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Keypad3dButton(
                        label = "0",
                        isDarkTheme = isDarkTheme,
                        accentColor = WarpCyanGlow,
                        onClick = { onAppendDigit("0") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_key_0")
                    )

                    Keypad3dButton(
                        label = if (isEnglish) "CLR" else "مسح",
                        isDarkTheme = isDarkTheme,
                        accentColor = WarpGoldWarm,
                        onClick = onClearCode,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_key_clear")
                    )
                }
            }
        }

        // Primary 3D Unlock by Code CTA
        val unlockLabel = if (isEnglish) "Unlock with 3D Code" else "دخول فوري بالكود 3D"
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressOffset by animateDpAsState(
            targetValue = if (isPressed) 4.dp else 0.dp,
            animationSpec = spring(stiffness = Spring.StiffnessHigh),
            label = "unlock_3d_press"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onSubmitCode
                )
                .testTag("login_code_submit_3d_btn")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF061634), Color(0xFF9A6B12))),
                        shape = RoundedCornerShape(16.dp)
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .offset(y = pressOffset)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(WarpRoyalNavy, WarpElectricBlue, Color(0xFF0B5ED7))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(
                        width = 1.3.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(WarpCyanGlow, WarpGoldWarm, WarpCyanGlow)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = WarpGoldWarm,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = unlockLabel,
                        color = WarpPearlWhite,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun Keypad3dButton(
    label: String,
    isDarkTheme: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressY by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "key_press_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "key_scale"
    )

    Box(
        modifier = modifier
            .height(54.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D Bottom Lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.BottomCenter)
                .background(
                    color = if (isDarkTheme) Color(0xFF040D1C) else Color(0xFF94A3B8),
                    shape = RoundedCornerShape(14.dp)
                )
        )
        // Top Metallic Key Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .offset(y = pressY)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDarkTheme) {
                            listOf(Color(0xFF173566), Color(0xFF0E2346))
                        } else {
                            listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))
                        }
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = if (isDarkTheme) 0.48f else 0.35f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = if (label.length > 1) 14.sp else 20.sp),
                fontWeight = FontWeight.ExtraBold,
                color = if (isDarkTheme) WarpPearlWhite else WarpRoyalNavy,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Keypad3dActionButton(
    contentDescription: String,
    isDarkTheme: Boolean,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressY by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "action_key_press_y"
    )
    Box(
        modifier = modifier
            .height(54.dp)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = contentDescription,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.BottomCenter)
                .background(
                    color = if (isDarkTheme) Color(0xFF040D1C) else Color(0xFF94A3B8),
                    shape = RoundedCornerShape(14.dp)
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .offset(y = pressY)
                .background(
                    color = if (isDarkTheme) Color(0xFF152C52) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(14.dp)
                )
                .border(
                    width = 1.dp,
                    color = tint.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFloating3dGear(
    center: Offset,
    outerR: Float,
    teeth: Int,
    rotationDeg: Float,
    tint: Color
) {
    val innerR = outerR * 0.76f
    val holeR = outerR * 0.34f
    rotate(degrees = rotationDeg, pivot = center) {
        val gearPath = Path()
        val steps = teeth * 2
        for (i in 0 until steps) {
            val a1 = (i * 360.0 / steps) * PI / 180.0
            val a2 = ((i + 0.72) * 360.0 / steps) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val p1x = center.x + r * cos(a1).toFloat()
            val p1y = center.y + r * sin(a1).toFloat()
            val p2x = center.x + r * cos(a2).toFloat()
            val p2y = center.y + r * sin(a2).toFloat()
            if (i == 0) gearPath.moveTo(p1x, p1y) else gearPath.lineTo(p1x, p1y)
            gearPath.lineTo(p2x, p2y)
        }
        gearPath.close()
        drawPath(gearPath, color = Color(0x55020814), style = Stroke(width = 4.5f))
        drawPath(gearPath, color = tint.copy(alpha = 0.20f))
        drawPath(gearPath, color = tint.copy(alpha = 0.55f), style = Stroke(width = 1.6f))
        drawCircle(color = tint.copy(alpha = 0.45f), radius = holeR, center = center, style = Stroke(width = 1.5f))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFloating3dHexNut(
    center: Offset,
    radius: Float,
    depth: Offset,
    tint: Color
) {
    val front = Path()
    val back = Path()
    for (i in 0 until 6) {
        val ang = (i * 60.0 - 30.0) * PI / 180.0
        val fx = center.x + radius * cos(ang).toFloat()
        val fy = center.y + radius * sin(ang).toFloat()
        val bx = fx + depth.x
        val by = fy + depth.y
        if (i == 0) {
            front.moveTo(fx, fy)
            back.moveTo(bx, by)
        } else {
            front.lineTo(fx, fy)
            back.lineTo(bx, by)
        }
        drawLine(tint.copy(alpha = 0.42f), Offset(fx, fy), Offset(bx, by), strokeWidth = 1.5f)
    }
    front.close()
    back.close()
    drawPath(back, color = tint.copy(alpha = 0.14f))
    drawPath(back, color = tint.copy(alpha = 0.35f), style = Stroke(width = 1.2f))
    drawPath(front, color = tint.copy(alpha = 0.22f))
    drawPath(front, color = tint.copy(alpha = 0.65f), style = Stroke(width = 1.8f))
    drawCircle(color = tint.copy(alpha = 0.55f), radius = radius * 0.42f, center = center, style = Stroke(width = 1.5f))
}
