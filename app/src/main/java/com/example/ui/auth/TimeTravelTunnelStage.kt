package com.example.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class OpticalLightRay(
    val angleRad: Float,
    val baseRadiusFrac: Float,
    val phaseOffset: Float,
    val speedMul: Float,
    val isWarmAmber: Boolean
)

/**
 * Refined photorealistic optical depth transition:
 * - Precision brushed-titanium aperture rings expanding with FOV growth
 * - Crisp optical light streaks & subtle chromatic refraction (no cartoonish icons/shapes)
 * - Smooth easeInOutCubic acceleration-deceleration leading cleanly into the Glassmorphism login screen
 */
@Composable
fun TimeTravelTunnelStage(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val rays = remember {
        List(36) { idx ->
            OpticalLightRay(
                angleRad = (idx * 2.39996f) % (2f * PI.toFloat()),
                baseRadiusFrac = 0.10f + ((idx * 17) % 100) / 120f,
                phaseOffset = ((idx * 29) % 100) / 100f,
                speedMul = 1.4f + (idx % 4) * 0.35f,
                isWarmAmber = idx % 3 == 0
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val cx = w / 2f
            val cy = h / 2f
            val maxDim = maxOf(w, h)

            val velocityBell = sin(progress.coerceIn(0f, 1f) * PI).toFloat()
            val fovFactor = 1.0f + progress * 1.35f
            val aberrationPx = (velocityBell * 4.5f).dp.toPx()

            // Atmospheric #16181D dark studio depth gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.14f + 0.22f * velocityBell),
                        WorkshopMotionPalette.BackgroundDark.copy(alpha = 0.88f),
                        WorkshopMotionPalette.BackgroundDeepMetal.copy(alpha = 0.96f)
                    ),
                    center = Offset(cx, cy),
                    radius = maxDim * 0.72f
                )
            )

            // 1) Precision thin brushed-steel aperture rings
            val ringCount = 6
            for (i in 0 until ringCount) {
                val zProgress = ((i.toFloat() / ringCount) + progress * 1.75f) % 1f
                val depthScale = zProgress * zProgress * fovFactor
                val radius = (maxDim * 0.68f * depthScale).coerceAtLeast(1f)
                val ringAlpha = (sin(zProgress * PI).toFloat() * (0.25f + 0.35f * velocityBell)).coerceIn(0f, 0.75f)

                if (aberrationPx > 1f) {
                    drawCircle(
                        color = WorkshopMotionPalette.ChromaticCyan.copy(alpha = ringAlpha * 0.24f),
                        radius = (radius - aberrationPx).coerceAtLeast(1f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = ringAlpha * 0.30f),
                        radius = radius + aberrationPx,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                drawCircle(
                    color = WorkshopMotionPalette.MetallicChrome.copy(alpha = ringAlpha),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = (1.1f + 1.4f * zProgress).dp.toPx())
                )
            }

            // 2) Fine specular optical light rays
            rays.forEach { ray ->
                val z = (ray.phaseOffset + progress * ray.speedMul) % 1f
                val zProj = z * z * fovFactor
                val headR = (ray.baseRadiusFrac * 0.14f + zProj * 0.92f) * maxDim
                val tailLen = (22.dp.toPx() + z * 95.dp.toPx()) * (0.5f + 0.7f * velocityBell)
                val tailR = (headR - tailLen).coerceAtLeast(12f)

                val cosA = cos(ray.angleRad)
                val sinA = sin(ray.angleRad)
                val tailPt = Offset(cx + cosA * tailR, cy + sinA * tailR)
                val headPt = Offset(cx + cosA * headR, cy + sinA * headR)
                val alpha = (sin(z * PI).toFloat() * 0.58f).coerceIn(0f, 1f)

                val coreColor = if (ray.isWarmAmber) {
                    WorkshopMotionPalette.IndustrialOrangeBright
                } else {
                    WorkshopMotionPalette.MetallicChrome
                }

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, coreColor.copy(alpha = alpha)),
                        start = tailPt,
                        end = headPt
                    ),
                    start = tailPt,
                    end = headPt,
                    strokeWidth = (1.1f + z * 1.7f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3) Subtle arrival specular veil
            if (progress > 0.76f) {
                val veil = ((progress - 0.76f) / 0.24f).coerceIn(0f, 1f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WorkshopMotionPalette.MetallicChrome.copy(alpha = veil * 0.42f),
                            WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = veil * 0.26f),
                            WorkshopMotionPalette.BackgroundDark.copy(alpha = veil * 0.75f)
                        ),
                        center = Offset(cx, cy),
                        radius = maxDim * (0.38f + veil * 0.65f)
                    )
                )
            }
        }
    }
}
