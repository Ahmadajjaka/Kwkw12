package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Calibrated industrial hardware material tokens — brushed titanium, anodized graphite,
 * machined brass, and matte industrial copper-amber (no neon/AI-style glows).
 */
object HardwarePalette {
    val ObsidianGraphite = Color(0xFF0E1014)
    val BrushedGunmetal = Color(0xFF151820)
    val SlatePanel = Color(0xE8161A22)
    val FieldSurface = Color(0xFF101319)
    val TitaniumSilver = Color(0xFFE5E9F0)
    val MachinedSteel = Color(0xFF9AA4B2)
    val MutedSteel = Color(0xFF6B7482)
    val BrushedBrass = Color(0xFFD9AE64)
    val WarmBronze = Color(0xFFB37D2E)
    val IndustrialAmber = Color(0xFFE8640C)
    val IndustrialAmberHighlight = Color(0xFFFF8533)
    val HairlineBorder = Color(0x26FFFFFF)
    val SubtleRule = Color(0x18FFFFFF)
}

/**
 * Authentic dark industrial hardware studio backdrop featuring real CNC-machined gears,
 * subtle architectural drafting caliper scales, and ultra-crisp machined steel depth.
 */
@Composable
fun HardwareStudioBackdrop(
    shift: Float,
    reduceMotion: Boolean = false,
    parallax: Offset = Offset.Zero,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "hardware_studio")
    val animMachinedSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(42000, easing = LinearEasing)),
        label = "hardware_bg_spin"
    )
    val spinDeg = if (reduceMotion) 0f else animMachinedSpin

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HardwarePalette.ObsidianGraphite)
    ) {
        // Real macro photography of CNC-machined steel gears on brushed graphite steel
        Image(
            painter = painterResource(id = R.drawable.img_workshop_studio_splash),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = if (reduceMotion) 1.02f else (1.03f + shift * 0.06f)
                    scaleX = scale
                    scaleY = scale
                    if (!reduceMotion) {
                        translationX = parallax.x * 10.dp.toPx()
                        translationY = (parallax.y * 8.dp.toPx()) - (shift * 14.dp.toPx())
                    }
                }
        )

        // Calibrated studio matte vignette for sharp legibility + subtle machined drafting lines
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val vignette = Brush.verticalGradient(
                        0.0f to Color(0xED0B0D11),
                        0.42f to Color(0xCC11141B),
                        0.74f to Color(0x96141820),
                        1.0f to Color(0xE80A0C10)
                    )
                    val warmForgeGlow = Brush.radialGradient(
                        colors = listOf(
                            HardwarePalette.WarmBronze.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.80f),
                        radius = maxOf(size.width, size.height) * 0.60f
                    )
                    onDrawBehind {
                        drawRect(brush = vignette)
                        drawCircle(
                            brush = warmForgeGlow,
                            radius = maxOf(size.width, size.height) * 0.60f,
                            center = Offset(size.width * 0.5f, size.height * 0.80f)
                        )
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Subtle architectural engineering drafting lines (non-distracting, 3.5% opacity)
            val gridColor = Color.White.copy(alpha = 0.032f)
            val tickColor = HardwarePalette.BrushedBrass.copy(alpha = 0.14f)
            val step = 48.dp.toPx()
            var yPos = step * 1.5f
            while (yPos < h * 0.72f) {
                drawLine(gridColor, Offset(0f, yPos), Offset(w, yPos), strokeWidth = 1f)
                yPos += step * 2f
            }

            // Minimal caliper millimeter tick scale along outer left margin
            val tickX = 14.dp.toPx()
            val startTickY = h * 0.22f
            val endTickY = h * 0.64f
            var ty = startTickY
            var idx = 0
            while (ty <= endTickY) {
                val len = if (idx % 5 == 0) 10.dp.toPx() else 5.dp.toPx()
                drawLine(
                    color = if (idx % 5 == 0) tickColor else gridColor,
                    start = Offset(tickX, ty),
                    end = Offset(tickX + len, ty),
                    strokeWidth = 1.dp.toPx()
                )
                ty += 10.dp.toPx()
                idx++
            }

            // Subtle precision machined hex-bolt & helical gear watermark silhouette at upper corner
            val watermarkCenter = Offset(w * (0.86f - shift * 0.04f), h * (0.16f - shift * 0.03f))
            drawPrecisionGearSilhouette(
                center = watermarkCenter,
                radius = w * 0.16f,
                teeth = 14,
                rotationDeg = spinDeg,
                strokeColor = Color.White.copy(alpha = 0.055f),
                innerRingColor = HardwarePalette.BrushedBrass.copy(alpha = 0.08f)
            )
            drawHexNutSilhouette(
                center = Offset(w * (0.14f + shift * 0.03f), h * (0.21f + shift * 0.02f)),
                radius = w * 0.055f,
                rotationDeg = -spinDeg * 0.65f,
                strokeColor = Color.White.copy(alpha = 0.06f)
            )
        }
    }
}

private fun DrawScope.drawPrecisionGearSilhouette(
    center: Offset,
    radius: Float,
    teeth: Int,
    rotationDeg: Float,
    strokeColor: Color,
    innerRingColor: Color
) {
    val step = (2f * PI.toFloat()) / teeth
    fun pt(angle: Float, rad: Float) = Offset(center.x + cos(angle) * rad, center.y + sin(angle) * rad)

    val path = Path().apply {
        for (i in 0 until teeth) {
            val a0 = i * step
            val p0 = pt(a0, radius * 0.82f)
            val p1 = pt(a0 + step * 0.14f, radius)
            val p2 = pt(a0 + step * 0.44f, radius)
            val p3 = pt(a0 + step * 0.58f, radius * 0.82f)
            if (i == 0) moveTo(p0.x, p0.y) else lineTo(p0.x, p0.y)
            lineTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            lineTo(p3.x, p3.y)
        }
        close()
    }

    rotate(rotationDeg, center) {
        drawPath(path, color = strokeColor, style = Stroke(width = 1.4.dp.toPx()))
    }
    drawCircle(color = innerRingColor, radius = radius * 0.56f, center = center, style = Stroke(1.dp.toPx()))
    drawCircle(color = strokeColor, radius = radius * 0.28f, center = center, style = Stroke(1.dp.toPx()))
}

private fun DrawScope.drawHexNutSilhouette(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    strokeColor: Color
) {
    val hexPath = Path().apply {
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            val x = center.x + radius * cos(a).toFloat()
            val y = center.y + radius * sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    rotate(rotationDeg, center) {
        drawPath(hexPath, color = strokeColor, style = Stroke(width = 1.2.dp.toPx()))
        drawCircle(color = strokeColor, radius = radius * 0.46f, center = center, style = Stroke(1.dp.toPx()))
    }
}

/* ───────────────────────── CNC Machined Hardware Emblem ───────────────────────── */

/**
 * Precision CNC-machined spur gear + brushed bronze hexagonal flange crest with bespoke
 * Arabic monogram in Reem Kufi. Crisp physical metal contrast without neon halos.
 */
@Composable
fun HardwarePrecisionCrest(
    size: Dp,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "machined_crest")
    val animAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "crest_gear_rot"
    )
    val rotationDeg = if (reduceMotion) 0f else animAngle

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "شعار متجر خردوات المامو" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val radius = this.size.minDimension / 2f * 0.94f
            val teeth = 12
            val step = (2f * PI.toFloat()) / teeth

            fun pt(ang: Float, rad: Float) = Offset(c.x + cos(ang) * rad, c.y + sin(ang) * rad)

            val gearPath = Path().apply {
                for (i in 0 until teeth) {
                    val a0 = i * step
                    val p0 = pt(a0, radius * 0.82f)
                    val p1 = pt(a0 + step * 0.14f, radius)
                    val p2 = pt(a0 + step * 0.44f, radius)
                    val p3 = pt(a0 + step * 0.58f, radius * 0.82f)
                    if (i == 0) moveTo(p0.x, p0.y) else lineTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                }
                close()
            }

            // Brushed stainless steel outer spur gear
            rotate(rotationDeg, c) {
                drawPath(
                    path = gearPath,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFDCE3EC),
                            Color(0xFF7B8696),
                            Color(0xFF2D3440),
                            Color(0xFF9AA5B4),
                            Color(0xFFF1F5F9),
                            Color(0xFF566070),
                            Color(0xFF2D3440),
                            Color(0xFFDCE3EC)
                        ),
                        center = c
                    )
                )
                drawPath(
                    path = gearPath,
                    color = Color.Black.copy(alpha = 0.45f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            // Inner chamfered brass/bronze collar
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF3D59B),
                        HardwarePalette.BrushedBrass,
                        Color(0xFF6B4713)
                    ),
                    start = Offset(c.x - radius * 0.65f, c.y - radius * 0.65f),
                    end = Offset(c.x + radius * 0.65f, c.y + radius * 0.65f)
                ),
                radius = radius * 0.68f,
                center = c
            )

            // Recessed matte dark anodized steel core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F242D), Color(0xFF0E1015)),
                    center = Offset(c.x - radius * 0.16f, c.y - radius * 0.16f),
                    radius = radius * 0.72f
                ),
                radius = radius * 0.58f,
                center = c
            )

            // Crisp hexagonal nut inner chamfer line
            val hexR = radius * 0.51f
            val hexPath = Path().apply {
                for (i in 0 until 6) {
                    val a = (i * 60.0 + 30.0) * PI / 180.0
                    val x = c.x + hexR * cos(a).toFloat()
                    val y = c.y + hexR * sin(a).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(
                path = hexPath,
                color = HardwarePalette.BrushedBrass.copy(alpha = 0.42f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Subtle specular rim glint
            drawArc(
                color = Color.White.copy(alpha = 0.28f),
                startAngle = 205f,
                sweepAngle = 78f,
                useCenter = false,
                topLeft = Offset(c.x - radius * 0.55f, c.y - radius * 0.55f),
                size = androidx.compose.ui.geometry.Size(radius * 1.10f, radius * 1.10f),
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Text(
            text = "م",
            style = TextStyle(
                fontFamily = ReemKufiFontFamily,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF94A3B8))
                ),
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

/* ───────────────────────── Realistic Hardware Editorial Splash Stage ───────────────────────── */

@Composable
fun HardwareEditorialSplashStage(
    reduceMotion: Boolean = false,
    isEnglish: Boolean = false,
    onSkip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val logoIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val titleIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val subtitleIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val managerIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    var showSkip by remember { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            logoIn.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(450)
            titleIn.animateTo(1f, tween(780, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(950)
            subtitleIn.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(1350)
            managerIn.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(400)
            progress.animateTo(1f, tween(3400, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(onSkip) {
        if (onSkip != null) {
            delay(WorkshopMotionDurations.SKIP_APPEAR_DELAY_MS)
            showSkip = true
        }
    }

    val infinite = rememberInfiniteTransition(label = "splash_sheen")
    val sheenSlide by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metallic_sheen"
    )
    val effectiveSweep = if (reduceMotion) 0.5f else sheenSlide

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Center editorial lockup positioned over the studio negative space
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                HardwarePrecisionCrest(
                    size = 128.dp,
                    reduceMotion = reduceMotion,
                    modifier = Modifier.graphicsLayer {
                        alpha = logoIn.value
                        val scale = 0.88f + 0.12f * logoIn.value
                        scaleX = scale
                        scaleY = scale
                        if (!reduceMotion) {
                            translationY = (1f - logoIn.value) * 18.dp.toPx()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Engraved metallic Arabic brand title in Reem Kufi
                val brushedMetalSweep = Brush.linearGradient(
                    colors = listOf(
                        HardwarePalette.TitaniumSilver,
                        Color.White,
                        HardwarePalette.BrushedBrass,
                        HardwarePalette.TitaniumSilver
                    ),
                    start = Offset(effectiveSweep * 620f - 220f, 0f),
                    end = Offset(effectiveSweep * 620f + 160f, 90f)
                )

                Text(
                    text = if (isEnglish) "AL-MAMO HARDWARE" else "متجر خردوات المامو",
                    modifier = Modifier.graphicsLayer {
                        alpha = titleIn.value
                        translationY = if (reduceMotion) 0f else (1f - titleIn.value) * 20.dp.toPx()
                    },
                    style = TextStyle(
                        fontFamily = ReemKufiFontFamily,
                        brush = brushedMetalSweep,
                        fontSize = if (isEnglish) 28.sp else 36.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 4f),
                            blurRadius = 10f
                        )
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Crisp precision tagline with hairline flanking rules
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .widthIn(max = 290.dp)
                        .alpha(subtitleIn.value)
                        .graphicsLayer {
                            translationY = if (reduceMotion) 0f else (1f - subtitleIn.value) * 12.dp.toPx()
                        }
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = HardwarePalette.BrushedBrass.copy(alpha = 0.40f)
                    )
                    Text(
                        text = if (isEnglish) "PRO TOOLS & HARDWARE" else "عدد صناعية • معدات • خردوات",
                        style = TextStyle(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = if (isEnglish) 1.6.sp else 0.4.sp
                        ),
                        color = HardwarePalette.MachinedSteel,
                        textAlign = TextAlign.Center
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = HardwarePalette.BrushedBrass.copy(alpha = 0.40f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Dignified management signature in classical Amiri calligraphy
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(managerIn.value)
                        .graphicsLayer {
                            translationY = if (reduceMotion) 0f else (1f - managerIn.value) * 12.dp.toPx()
                        }
                ) {
                    Text(
                        text = if (isEnglish) "Managed by" else "بإدارة",
                        style = TextStyle(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = HardwarePalette.MutedSteel
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isEnglish) "Ahmad Nawwar Al-Mamo" else "أحمد نوار المامو",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = HardwarePalette.BrushedBrass
                    )
                }
            }

            // Bottom calibrated brushed-steel progress gauge (no glowing neon spheres)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(bottom = 26.dp)
                    .alpha(subtitleIn.value)
            ) {
                Box(
                    modifier = Modifier
                        .width(184.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        HardwarePalette.IndustrialAmber,
                                        HardwarePalette.BrushedBrass,
                                        HardwarePalette.TitaniumSilver
                                    )
                                )
                            )
                    )
                }
                Text(
                    text = if (isEnglish) "Preparing workspace..." else "جاري تجهيز بوابة العمل...",
                    style = TextStyle(
                        fontFamily = IbmPlexArabicFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = HardwarePalette.MutedSteel
                )
            }
        }

        if (onSkip != null) {
            AnimatedVisibility(
                visible = showSkip,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HardwarePalette.BrushedGunmetal.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, HardwarePalette.HairlineBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSkip)
                        .minimumInteractiveComponentSize()
                        .testTag("workshop_skip_splash_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEnglish) "Skip" else "تخطي",
                            color = HardwarePalette.TitaniumSilver,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/* ───────────────────────── Matte Industrial Hardware Inputs & CTA ───────────────────────── */

@Composable
fun HardwareInputField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: @Composable () -> Unit,
    keyboardType: KeyboardType,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    visual: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = {
            Text(
                text = label,
                fontFamily = IbmPlexArabicFontFamily,
                fontSize = 13.sp
            )
        },
        leadingIcon = icon,
        trailingIcon = trailing,
        singleLine = true,
        visualTransformation = visual,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onNext = { onImeAction?.invoke() }
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HardwarePalette.IndustrialAmber,
            unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
            focusedLabelColor = HardwarePalette.IndustrialAmberHighlight,
            unfocusedLabelColor = HardwarePalette.MachinedSteel,
            cursorColor = HardwarePalette.IndustrialAmberHighlight,
            focusedTextColor = HardwarePalette.TitaniumSilver,
            unfocusedTextColor = HardwarePalette.TitaniumSilver,
            focusedContainerColor = HardwarePalette.FieldSurface,
            unfocusedContainerColor = HardwarePalette.FieldSurface.copy(alpha = 0.86f)
        )
    )
}

@Composable
fun HardwarePrimaryButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hardware_btn_press"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        HardwarePalette.IndustrialAmberHighlight,
                        HardwarePalette.IndustrialAmber,
                        Color(0xFFC24D00)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(interactionSource = interactionSource, indication = null, enabled = !loading) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = text,
                color = Color.White,
                fontFamily = CairoFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* ───────────────────── Realistic 3D Al-Mamo Services Store Welcome Splash ───────────────────── */

@Composable
fun AlMamoServicesStudioBackdrop(
    shift: Float,
    reduceMotion: Boolean = false,
    parallax: Offset = Offset.Zero,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "almamo_studio_backdrop")
    val ambientDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "almamo_ambient_drift"
    )
    val drift = if (reduceMotion) 0f else ambientDrift

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HardwarePalette.ObsidianGraphite)
    ) {
        // Photorealistic Al-Mamo precision steel gears & workshop studio macro photography
        Image(
            painter = painterResource(id = R.drawable.img_workshop_studio_splash),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = if (reduceMotion) 1.02f else (1.03f + drift * 0.03f + shift * 0.05f)
                    scaleX = scale
                    scaleY = scale
                    if (!reduceMotion) {
                        translationX = parallax.x * 12.dp.toPx()
                        translationY = (parallax.y * 9.dp.toPx()) - (shift * 14.dp.toPx())
                    }
                }
        )

        // Architectural studio depth vignette + warm forged brass & steel studio rim accents
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val studioVignette = Brush.verticalGradient(
                        0.0f to Color(0xE8090B10),
                        0.38f to Color(0xBD0D1017),
                        0.68f to Color(0x7811151E),
                        1.0f to Color(0xEC080A0E)
                    )
                    val warmStudioKey = Brush.radialGradient(
                        colors = listOf(
                            HardwarePalette.BrushedBrass.copy(alpha = 0.11f),
                            HardwarePalette.WarmBronze.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.34f),
                        radius = maxOf(size.width, size.height) * 0.54f
                    )
                    onDrawBehind {
                        drawRect(brush = studioVignette)
                        drawCircle(
                            brush = warmStudioKey,
                            radius = maxOf(size.width, size.height) * 0.54f,
                            center = Offset(size.width * 0.5f, size.height * 0.34f)
                        )
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val subtleBrass = HardwarePalette.BrushedBrass.copy(alpha = 0.075f)
            val subtleWhite = Color.White.copy(alpha = 0.035f)

            drawLine(subtleWhite, Offset(w * 0.10f, h * 0.14f), Offset(w * 0.90f, h * 0.14f), strokeWidth = 1f)
            drawHexNutSilhouette(
                center = Offset(w * (0.16f + drift * 0.015f), h * 0.22f),
                radius = w * 0.055f,
                rotationDeg = drift * 18f,
                strokeColor = subtleBrass
            )
            drawPrecisionGearSilhouette(
                center = Offset(w * (0.85f - drift * 0.015f), h * 0.19f),
                radius = w * 0.11f,
                teeth = 12,
                rotationDeg = -drift * 16f,
                strokeColor = subtleWhite,
                innerRingColor = subtleBrass
            )
        }
    }
}

@Composable
fun AlMamoPrecision3dCrest(
    size: Dp,
    reduceMotion: Boolean = false,
    parallax: Offset = Offset.Zero,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "almamo_3d_crest")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "almamo_gear_spin"
    )
    val rotDeg = if (reduceMotion) 0f else spin

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                cameraDistance = 18f * density
                if (!reduceMotion) {
                    rotationY = parallax.x * 7.5f
                    rotationX = -parallax.y * 5.5f
                }
            }
            .semantics { contentDescription = "شعار متجر خدمات المامو" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val radius = this.size.minDimension / 2f * 0.92f
            val teeth = 12
            val step = (2f * PI.toFloat()) / teeth

            fun pt(ang: Float, rad: Float, cx: Float = c.x, cy: Float = c.y) =
                Offset(cx + cos(ang) * rad, cy + sin(ang) * rad)

            fun buildGear(cx: Float = c.x, cy: Float = c.y, scaleRad: Float = radius) = Path().apply {
                for (i in 0 until teeth) {
                    val a0 = i * step
                    val p0 = pt(a0, scaleRad * 0.82f, cx, cy)
                    val p1 = pt(a0 + step * 0.14f, scaleRad, cx, cy)
                    val p2 = pt(a0 + step * 0.44f, scaleRad, cx, cy)
                    val p3 = pt(a0 + step * 0.58f, scaleRad * 0.82f, cx, cy)
                    if (i == 0) moveTo(p0.x, p0.y) else lineTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                }
                close()
            }

            // Physical 3D gear drop shadow & thickness extrusion underneath
            val shadowGear = buildGear(c.x + 3.dp.toPx(), c.y + 6.dp.toPx(), radius)
            rotate(rotDeg, Offset(c.x + 3.dp.toPx(), c.y + 6.dp.toPx())) {
                drawPath(shadowGear, color = Color.Black.copy(alpha = 0.58f))
            }

            // Brushed stainless steel outer spur gear
            val gearPath = buildGear()
            rotate(rotDeg, c) {
                drawPath(
                    path = gearPath,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFDCE3EC),
                            Color(0xFF7B8696),
                            Color(0xFF2D3440),
                            Color(0xFF9AA5B4),
                            Color(0xFFF1F5F9),
                            Color(0xFF566070),
                            Color(0xFF2D3440),
                            Color(0xFFDCE3EC)
                        ),
                        center = c
                    )
                )
                drawPath(
                    path = gearPath,
                    color = Color.Black.copy(alpha = 0.45f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            // Inner chamfered brass/bronze collar
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF3D59B),
                        HardwarePalette.BrushedBrass,
                        Color(0xFF6B4713)
                    ),
                    start = Offset(c.x - radius * 0.65f, c.y - radius * 0.65f),
                    end = Offset(c.x + radius * 0.65f, c.y + radius * 0.65f)
                ),
                radius = radius * 0.68f,
                center = c
            )

            // Recessed matte dark anodized steel core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F242D), Color(0xFF0E1015)),
                    center = Offset(c.x - radius * 0.16f, c.y - radius * 0.16f),
                    radius = radius * 0.72f
                ),
                radius = radius * 0.58f,
                center = c
            )

            // Crisp hexagonal nut inner chamfer line
            val hexR = radius * 0.51f
            val hexPath = Path().apply {
                for (i in 0 until 6) {
                    val a = (i * 60.0 + 30.0) * PI / 180.0
                    val x = c.x + hexR * cos(a).toFloat()
                    val y = c.y + hexR * sin(a).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(
                path = hexPath,
                color = HardwarePalette.BrushedBrass.copy(alpha = 0.48f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Specular rim reflection arc
            drawArc(
                color = Color.White.copy(alpha = 0.30f),
                startAngle = 205f,
                sweepAngle = 78f,
                useCenter = false,
                topLeft = Offset(c.x - radius * 0.55f, c.y - radius * 0.55f),
                size = androidx.compose.ui.geometry.Size(radius * 1.10f, radius * 1.10f),
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Text(
            text = "م",
            style = TextStyle(
                fontFamily = ReemKufiFontFamily,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), HardwarePalette.BrushedBrass)
                ),
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.7f),
                    offset = Offset(2f, 4f),
                    blurRadius = 8f
                )
            )
        )
    }
}

@Composable
private fun Realistic3dExtrudedText(
    text: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSizeSp: Float,
    letterSpacingSp: Float = 0f,
    sheenOffset: Float,
    frontGradient: List<Color>,
    extrudeColors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient drop shadow cast behind the extruded 3D lettering
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = letterSpacingSp.sp,
                color = Color.Black.copy(alpha = 0.65f),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(4f, 12f),
                    blurRadius = 22f
                )
            ),
            modifier = Modifier.graphicsLayer {
                translationX = 3.5.dp.toPx()
                translationY = 6.dp.toPx()
            }
        )

        // Stacked physical 3D metallic extrusion layers (back-to-front beveled depth)
        val depthLayers = extrudeColors.size
        extrudeColors.forEachIndexed { idx, depthColor ->
            val factor = (depthLayers - idx).toFloat() / depthLayers.toFloat()
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = letterSpacingSp.sp,
                    color = depthColor
                ),
                modifier = Modifier.graphicsLayer {
                    translationX = factor * 2.8.dp.toPx()
                    translationY = factor * 4.4.dp.toPx()
                }
            )
        }

        // Front brushed metallic chrome-titanium face with diagonal studio light sweep
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = letterSpacingSp.sp,
                brush = Brush.linearGradient(
                    colors = frontGradient,
                    start = Offset(sheenOffset * 680f - 240f, -20f),
                    end = Offset(sheenOffset * 680f + 190f, 110f)
                ),
                shadow = Shadow(
                    color = Color(0xFF000000).copy(alpha = 0.45f),
                    offset = Offset(0f, 2f),
                    blurRadius = 6f
                )
            )
        )
    }
}

@Composable
fun AlMamoWelcomeSplashStage(
    reduceMotion: Boolean = false,
    isEnglish: Boolean = false,
    parallax: Offset = Offset.Zero,
    onSkip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val crestIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val welcome3dIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val subtitleIn = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    var showSkip by remember { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            crestIn.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(360)
            welcome3dIn.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(900)
            subtitleIn.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(300)
            progress.animateTo(1f, tween(3400, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(onSkip) {
        if (onSkip != null) {
            delay(WorkshopMotionDurations.SKIP_APPEAR_DELAY_MS)
            showSkip = true
        }
    }

    val infinite = rememberInfiniteTransition(label = "almamo_welcome_sheen")
    val sheenSlide by infinite.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "almamo_3d_sheen"
    )
    val effectiveSweep = if (reduceMotion) 0.5f else sheenSlide

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 26.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Centerpiece: Realistic 3D Al-Mamo Crest + Sculpted 3D "Welcome to متجر خدمات المامو"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                AlMamoPrecision3dCrest(
                    size = 118.dp,
                    reduceMotion = reduceMotion,
                    parallax = parallax,
                    modifier = Modifier.graphicsLayer {
                        alpha = crestIn.value
                        val scale = 0.86f + 0.14f * crestIn.value
                        scaleX = scale
                        scaleY = scale
                        if (!reduceMotion) {
                            translationY = (1f - crestIn.value) * 18.dp.toPx()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // True 3D perspective lockup with gentle parallax depth response
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            cameraDistance = 22f * density
                            alpha = welcome3dIn.value
                            val introScale = 0.88f + 0.12f * welcome3dIn.value
                            scaleX = introScale
                            scaleY = introScale
                            if (!reduceMotion) {
                                rotationX = (1f - welcome3dIn.value) * 16f - parallax.y * 5.5f
                                rotationY = parallax.x * 7.5f
                                translationY = (1f - welcome3dIn.value) * 20.dp.toPx()
                            }
                        }
                ) {
                    Realistic3dExtrudedText(
                        text = "Welcome to",
                        fontFamily = CairoFontFamily,
                        fontSizeSp = 21f,
                        letterSpacingSp = 2.4f,
                        sheenOffset = effectiveSweep,
                        frontGradient = listOf(
                            HardwarePalette.TitaniumSilver,
                            Color.White,
                            HardwarePalette.BrushedBrass,
                            HardwarePalette.TitaniumSilver
                        ),
                        extrudeColors = listOf(
                            Color(0xFF07090D),
                            Color(0xFF141922),
                            Color(0xFF232C3B),
                            Color(0xFF364256)
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Realistic3dExtrudedText(
                        text = "متجر خدمات المامو",
                        fontFamily = ReemKufiFontFamily,
                        fontSizeSp = 34f,
                        letterSpacingSp = 0f,
                        sheenOffset = effectiveSweep,
                        frontGradient = listOf(
                            Color(0xFFE2E8F0),
                            Color.White,
                            Color(0xFFF3D59B),
                            HardwarePalette.BrushedBrass,
                            Color(0xFFF8FAFC)
                        ),
                        extrudeColors = listOf(
                            Color(0xFF06070B),
                            Color(0xFF10141C),
                            Color(0xFF1D2330),
                            Color(0xFF2C3445),
                            Color(0xFF47371D),
                            Color(0xFF6B4F24)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .alpha(subtitleIn.value)
                        .graphicsLayer {
                            translationY = if (reduceMotion) 0f else (1f - subtitleIn.value) * 10.dp.toPx()
                        }
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = HardwarePalette.BrushedBrass.copy(alpha = 0.42f)
                    )
                    Text(
                        text = if (isEnglish) {
                            "AL-MAMO SERVICES & PRO TOOLS"
                        } else {
                            "خدمات المامو الاحترافية والعدد الصناعية"
                        },
                        style = TextStyle(
                            fontFamily = IbmPlexArabicFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = if (isEnglish) 1.2.sp else 0.3.sp
                        ),
                        color = HardwarePalette.MachinedSteel,
                        textAlign = TextAlign.Center
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = HardwarePalette.BrushedBrass.copy(alpha = 0.42f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isEnglish) "Managed by Ahmad Nawwar Al-Mamo" else "بإدارة أحمد نوار المامو",
                    style = TextStyle(
                        fontFamily = AmiriFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = HardwarePalette.BrushedBrass,
                    modifier = Modifier.alpha(subtitleIn.value)
                )
            }

            // Bottom calibrated brushed-steel progress bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(bottom = 26.dp)
                    .alpha(subtitleIn.value)
            ) {
                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.06f, 1f))
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        HardwarePalette.IndustrialAmber,
                                        HardwarePalette.BrushedBrass,
                                        HardwarePalette.TitaniumSilver
                                    )
                                )
                            )
                    )
                }
                Text(
                    text = if (isEnglish) "Preparing sign in..." else "جاري تجهيز بوابة الدخول...",
                    style = TextStyle(
                        fontFamily = IbmPlexArabicFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = HardwarePalette.MutedSteel
                )
            }
        }

        if (onSkip != null) {
            AnimatedVisibility(
                visible = showSkip,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HardwarePalette.BrushedGunmetal.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, HardwarePalette.HairlineBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSkip)
                        .minimumInteractiveComponentSize()
                        .testTag("workshop_skip_splash_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEnglish) "Skip" else "تخطي",
                            color = HardwarePalette.TitaniumSilver,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

