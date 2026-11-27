package com.example.ui.auth

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Provides smoothed normalized [-1f, 1f] XY parallax driven by device gyroscope
 * (with accelerometer fallback) combined with optional touch pointer drag offset.
 */
@Composable
fun rememberWorkshopParallax(
    enabled: Boolean,
    touchOffset: Offset
): State<Offset> {
    val context = LocalContext.current
    val sensorOffset = remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(enabled, context) {
        if (!enabled) {
            sensorOffset.value = Offset.Zero
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyro = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val accel = if (gyro == null) sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null
        val targetSensor = gyro ?: accel

        if (sensorManager == null || targetSensor == null) {
            return@DisposableEffect onDispose {}
        }

        val listener = object : SensorEventListener {
            private var px = 0f
            private var py = 0f

            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    px = (px * 0.92f + event.values[1] * 0.14f).coerceIn(-1f, 1f)
                    py = (py * 0.92f + event.values[0] * 0.14f).coerceIn(-1f, 1f)
                } else {
                    val nx = (-event.values[0] / 6.5f).coerceIn(-1f, 1f)
                    val ny = (event.values[1] / 6.5f).coerceIn(-1f, 1f)
                    px = px * 0.88f + nx * 0.12f
                    py = py * 0.88f + ny * 0.12f
                }
                sensorOffset.value = Offset(px, py)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, targetSensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val combinedX = (sensorOffset.value.x + touchOffset.x).coerceIn(-1.1f, 1.1f)
    val combinedY = (sensorOffset.value.y + touchOffset.y).coerceIn(-1.1f, 1.1f)

    val animX by animateFloatAsState(
        targetValue = if (enabled) combinedX else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 180f),
        label = "parallax_x"
    )
    val animY by animateFloatAsState(
        targetValue = if (enabled) combinedY else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 180f),
        label = "parallax_y"
    )
    return remember(animX, animY) { mutableStateOf(Offset(animX, animY)) }
}

/**
 * Photorealistic #16181D dark studio hardware backdrop using our medium-format
 * studio hardware asset (`img_workshop_studio_splash`) with subtle depth parallax,
 * brushed dark aluminum micro-grain, and calibrated vignette contrast.
 */
@Composable
fun WorkshopAtmosphereBackdrop(
    reduceMotion: Boolean,
    parallax: Offset = Offset.Zero,
    cameraZoom: Float = 1.03f,
    overlayScrimAlpha: Float = 0.42f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkshopMotionPalette.BackgroundDark)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_workshop_studio_splash),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val effectiveScale = if (reduceMotion) 1.0f else cameraZoom
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                    if (!reduceMotion) {
                        translationX = parallax.x * 12.dp.toPx()
                        translationY = parallax.y * 8.dp.toPx()
                    }
                }
        )

        // Cinematic brushed-titanium atmospheric vignette for sharp Arabic & English legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val topBottomVignette = Brush.verticalGradient(
                        0.0f to WorkshopMotionPalette.BackgroundDeepMetal.copy(alpha = (overlayScrimAlpha + 0.34f).coerceIn(0f, 0.94f)),
                        0.38f to WorkshopMotionPalette.BackgroundDark.copy(alpha = overlayScrimAlpha),
                        0.72f to WorkshopMotionPalette.BackgroundDark.copy(alpha = (overlayScrimAlpha * 0.72f)),
                        1.0f to WorkshopMotionPalette.BackgroundDeepMetal.copy(alpha = (overlayScrimAlpha + 0.38f).coerceIn(0f, 0.94f))
                    )
                    val rimAccent = Brush.radialGradient(
                        colors = listOf(
                            WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.78f),
                        radius = maxOf(w, h) * 0.65f
                    )
                    onDrawBehind {
                        drawRect(brush = topBottomVignette)
                        drawCircle(
                            brush = rimAccent,
                            radius = maxOf(w, h) * 0.65f,
                            center = Offset(w * 0.5f, h * 0.78f)
                        )
                    }
                }
        )
    }
}

/**
 * World-class realistic architectural Splash lockup — zero cartoonish drawings,
 * zero interactive screwdriver hurdles. Automatically transitions smoothly into the login portal.
 */
@Composable
fun WorkshopRealisticSplashStage(
    openingProgress: Float,
    parallax: Offset,
    reduceMotion: Boolean,
    isEnglish: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "realistic_splash_shine")
    val sheenSlide by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metallic_sheen_slide"
    )

    val reveal = if (reduceMotion) 1f else openingProgress.coerceIn(0f, 1f)
    val sweep = if (reduceMotion) 0.5f else ((openingProgress * 1.4f) - 0.15f + sheenSlide * 0.25f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        // Upper-center architectural brand lockup positioned cleanly over the studio negative space
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 112.dp)
                .graphicsLayer {
                    alpha = (reveal * 1.3f).coerceIn(0f, 1f)
                    if (!reduceMotion) {
                        translationX = parallax.x * 5.dp.toPx()
                        translationY = parallax.y * 4.dp.toPx() + (1f - reveal) * 18.dp.toPx()
                        val scale = 0.96f + 0.04f * reveal
                        scaleX = scale
                        scaleY = scale
                    }
                }
        ) {
            // Precision machined titanium monogram crest
            Surface(
                shape = CircleShape,
                color = WorkshopMotionPalette.BackgroundDeepMetal.copy(alpha = 0.78f),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.72f),
                            WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = 0.85f),
                            WorkshopMotionPalette.MetallicSteel.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "M",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 26.sp,
                            letterSpacing = 1.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = WorkshopMotionPalette.MetallicChrome
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            val shineBrush = Brush.linearGradient(
                colors = listOf(
                    WorkshopMotionPalette.MetallicSilver,
                    WorkshopMotionPalette.MetallicChrome,
                    Color.White,
                    WorkshopMotionPalette.IndustrialOrangeBright,
                    WorkshopMotionPalette.MetallicSilver
                ),
                start = Offset(sweep * 520f - 180f, 0f),
                end = Offset(sweep * 520f + 160f, 110f)
            )

            Text(
                text = if (isEnglish) "AL-MAMO HARDWARE" else "خردوات المامو",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    brush = shineBrush
                ),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 260.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.25f)
                )
                Text(
                    text = "MAMO PRECISION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 2.6.sp
                    ),
                    color = WorkshopMotionPalette.IndustrialOrangeBright,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.25f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isEnglish) {
                    "Managed by Ahmad Nawwar Al-Mamo"
                } else {
                    "بإدارة الأستاذ: أحمد نوار المامو"
                },
                style = MaterialTheme.typography.titleSmall,
                color = WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom minimal machined progress hair-line & status label
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp)
                .alpha((reveal * 1.4f).coerceIn(0f, 1f))
        ) {
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopMotionPalette.MetallicDarkSteel.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(reveal.coerceIn(0.08f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    WorkshopMotionPalette.IndustrialOrangeDeep,
                                    WorkshopMotionPalette.IndustrialOrangeBright,
                                    WorkshopMotionPalette.MetallicChrome
                                )
                            )
                        )
                )
            }

            Text(
                text = if (isEnglish) "Preparing secure workspace..." else "جاري تهيئة بيئة العمل...",
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Precision CNC-machined Metallic Circular Progress Indicator designed for
 * post-splash login data loading delays so the screen never appears empty.
 */
@Composable
fun MetallicCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    reduceMotion: Boolean = false,
    contentDescriptionText: String = "جاري التحميل"
) {
    val infinite = rememberInfiniteTransition(label = "metallic_circular_loader")
    val spinDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metallic_loader_spin"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "metallic_loader_pulse"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
            .testTag("metallic_circular_progress_indicator")
    ) {
        // Outer CNC brushed-steel housing, calibrated bezel ticks & rotating chrome-orange arc
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeOuter = 6.dp.toPx()
            val strokeInner = 3.5.dp.toPx()
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = (this.size.minDimension - strokeOuter) / 2f

            // Machined recessed gunmetal track
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        WorkshopMotionPalette.MetallicDarkSteel,
                        WorkshopMotionPalette.MetallicSteel.copy(alpha = 0.55f),
                        WorkshopMotionPalette.BackgroundDeepMetal,
                        WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.35f),
                        WorkshopMotionPalette.MetallicDarkSteel
                    ),
                    center = center
                ),
                radius = outerR,
                center = center,
                style = Stroke(width = strokeOuter)
            )

            // Brushed chrome inner rim
            drawCircle(
                color = WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.16f),
                radius = outerR - strokeOuter * 0.72f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Precision watchmaker dial ticks around inner track
            val tickRadiusOuter = outerR - strokeOuter * 0.9f
            val tickRadiusMinor = tickRadiusOuter - 3.dp.toPx()
            val tickRadiusMajor = tickRadiusOuter - 5.dp.toPx()
            for (i in 0 until 24) {
                val angle = (i * 15.0) * PI / 180.0
                val isMajor = i % 6 == 0
                val startR = if (isMajor) tickRadiusMajor else tickRadiusMinor
                val start = Offset(
                    center.x + startR * cos(angle).toFloat(),
                    center.y + startR * sin(angle).toFloat()
                )
                val end = Offset(
                    center.x + tickRadiusOuter * cos(angle).toFloat(),
                    center.y + tickRadiusOuter * sin(angle).toFloat()
                )
                drawLine(
                    color = if (isMajor) {
                        WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = 0.85f)
                    } else {
                        WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.28f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Rotating brushed titanium & industrial orange energy arc
            val rotationAngle = if (reduceMotion) 0f else spinDeg
            rotate(degrees = rotationAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            WorkshopMotionPalette.IndustrialOrangeDeep.copy(alpha = 0.65f),
                            WorkshopMotionPalette.IndustrialOrange,
                            WorkshopMotionPalette.IndustrialOrangeBright,
                            WorkshopMotionPalette.MetallicChrome
                        ),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 225f,
                    useCenter = false,
                    topLeft = Offset(strokeOuter / 2f, strokeOuter / 2f),
                    size = androidx.compose.ui.geometry.Size(
                        this.size.width - strokeOuter,
                        this.size.height - strokeOuter
                    ),
                    style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                )
            }
        }

        // Authentic Material 3 CircularProgressIndicator nested inside the brushed hub
        CircularProgressIndicator(
            modifier = Modifier.size(size * 0.56f),
            strokeWidth = 2.6.dp,
            color = WorkshopMotionPalette.MetallicChrome.copy(alpha = if (reduceMotion) 0.7f else pulse),
            trackColor = WorkshopMotionPalette.MetallicSteel.copy(alpha = 0.22f)
        )

        // Central brushed titanium rivet cap
        Surface(
            shape = CircleShape,
            color = WorkshopMotionPalette.BackgroundGunmetal,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.65f),
                        WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.7f)
                    )
                )
            ),
            modifier = Modifier.size(size * 0.24f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(size * 0.08f)
                        .clip(CircleShape)
                        .background(WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = pulse))
                )
            }
        }
    }
}
