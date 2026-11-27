package com.example.ui.auth

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily

object SilverNavyPalette {
    val TopPearl = Color(0xFFF6F9FC)
    val TopSilverMid = Color(0xFFE1E8F1)
    val TopSilverEdge = Color(0xFFB5C4D6)
    val HorizonHighlight = Color(0xFFDCE6F2)
    val NavyDeep = Color(0xFF0A172D)
    val NavyMid = Color(0xFF13294B)
    val NavyBottom = Color(0xFF061022)
    val HeaderTextDark = Color(0xFF111C30)
    val HeaderTextSub = Color(0xFF2D405E)
    val FieldContainer = Color(0xBF0E213F)
    val FieldBorder = Color(0x887C97BA)
    val FieldBorderFocused = Color(0xFF93C5FD)
    val LinkIceBlue = Color(0xFF7CB2FF)
    val ButtonSteelLeft = Color(0xFF1C3B69)
    val ButtonSteelCenter = Color(0xFF3A65A3)
    val ButtonSteelRight = Color(0xFF18335B)
    val SignUpSurface = Color(0xD41B3050)
}

/**
 * Full-bleed two-tone Platinum-Silver to Midnight-Navy metallic wave background
 * matching an international industrial hardware showcase portal.
 */
@Composable
fun HardwareSilverNavyLoginBackdrop(
    parallax: Offset = Offset.Zero,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val px = if (reduceMotion) 0f else parallax.x * 16f
                val py = if (reduceMotion) 0f else parallax.y * 10f

                val topSilverBrush = Brush.linearGradient(
                    colors = listOf(
                        SilverNavyPalette.TopPearl,
                        SilverNavyPalette.TopSilverMid,
                        SilverNavyPalette.TopSilverEdge
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.85f, h * 0.50f)
                )

                val silkRibbonBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    start = Offset(w * 0.1f + px, h * 0.12f),
                    end = Offset(w * 0.95f + px, h * 0.44f + py)
                )

                val navyPath = Path().apply {
                    moveTo(0f, h * 0.47f + py * 0.4f)
                    cubicTo(
                        w * 0.28f, h * 0.41f + py * 0.5f,
                        w * 0.68f, h * 0.44f - py * 0.4f,
                        w, h * 0.37f
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }

                val navyBrush = Brush.verticalGradient(
                    0.0f to SilverNavyPalette.NavyMid,
                    0.35f to SilverNavyPalette.NavyDeep,
                    1.0f to SilverNavyPalette.NavyBottom
                )

                val centerAmbientGlow = Brush.radialGradient(
                    colors = listOf(
                        Color(0x3D4C84C9),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.68f),
                    radius = w * 0.78f
                )

                val horizonStrokePath = Path().apply {
                    moveTo(0f, h * 0.47f + py * 0.4f)
                    cubicTo(
                        w * 0.28f, h * 0.41f + py * 0.5f,
                        w * 0.68f, h * 0.44f - py * 0.4f,
                        w, h * 0.37f
                    )
                }

                onDrawBehind {
                    // Upper brushed silver metallic surface
                    drawRect(brush = topSilverBrush)

                    // Subtle diagonal silk highlight ribbon
                    drawRect(
                        brush = silkRibbonBrush,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, h * 0.52f)
                    )

                    // Lower curved Midnight Navy steel foundation
                    drawPath(path = navyPath, brush = navyBrush)

                    // Soft radial studio spotlight behind form
                    drawCircle(
                        brush = centerAmbientGlow,
                        radius = w * 0.78f,
                        center = Offset(w * 0.5f, h * 0.68f)
                    )

                    // Crisp silver-blue metallic horizon rim along the S-curve
                    drawPath(
                        path = horizonStrokePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                SilverNavyPalette.HorizonHighlight.copy(alpha = 0.72f),
                                Color.White.copy(alpha = 0.30f)
                            )
                        ),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
    ) {}
}

/**
 * Photorealistic brushed stainless steel cantilever toolbox hero centerpiece
 * smoothly feathered at its perimeter so it floats naturally over the silver horizon.
 */
@Composable
fun FeatheredHardwareToolboxHero(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Soft ground contact shadow under the toolbox
        Box(
            modifier = Modifier
                .fillMaxWidth(0.74f)
                .height(26.dp)
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x88040B18),
                            Color.Transparent
                        )
                    )
                )
        )

        Image(
            painter = painterResource(id = R.drawable.img_mamo_silver_toolbox),
            contentDescription = "صندوق عدد وأدوات متجر خردوات المامو المعدني",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(176.dp)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    // Smooth elliptical edge feather so light studio edges melt invisibly into the silver backdrop
                    drawRect(
                        brush = Brush.radialGradient(
                            0.0f to Color.White,
                            0.68f to Color.White,
                            0.92f to Color.White.copy(alpha = 0.28f),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = maxOf(size.width, size.height) * 0.53f
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        )
    }
}

/**
 * Pure white pill button with multi-color Google G badge.
 */
@Composable
fun HardwareGoogleContinueButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedButton(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF1F2937),
            disabledContainerColor = Color.White.copy(alpha = 0.88f),
            disabledContentColor = Color(0xFF475569)
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 3.dp
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.4.dp,
                color = SilverNavyPalette.ButtonSteelCenter
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GoogleMulticolorEmblem(modifier = Modifier.size(21.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = text,
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1E293B),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GoogleMulticolorEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.21f
        val r = (size.minDimension - stroke) / 2f
        val tl = Offset(center.x - r, center.y - r)
        val sz = Size(r * 2f, r * 2f)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 205f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = tl,
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow bottom-left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = tl,
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green bottom-right arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 40f,
            sweepAngle = 102f,
            useCenter = false,
            topLeft = tl,
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Blue right arc + horizontal bar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 48f,
            useCenter = false,
            topLeft = tl,
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(center.x, center.y),
            end = Offset(center.x + r, center.y),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * Ornamental brushed-silver metallic flourish flanking the Arabic "أو" / "OR" divider.
 */
@Composable
fun OrnamentalSilverOrDivider(
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(0.76f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SilverFlourishWing(
            mirror = false,
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
        )
        Text(
            text = label,
            color = Color(0xFFE2E8F0),
            fontFamily = CairoFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        SilverFlourishWing(
            mirror = true,
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
        )
    }
}

@Composable
private fun SilverFlourishWing(
    mirror: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = if (mirror) -1f else 1f
        }
    ) {
        val w = size.width
        val h = size.height
        val brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0x99CBD5E1),
                Color(0xEEF8FAFC)
            )
        )
        val mainCurve = Path().apply {
            moveTo(0f, h * 0.55f)
            cubicTo(w * 0.35f, h * 0.15f, w * 0.65f, h * 0.90f, w, h * 0.45f)
        }
        val secondaryCurve = Path().apply {
            moveTo(w * 0.18f, h * 0.72f)
            cubicTo(w * 0.45f, h * 0.42f, w * 0.72f, h * 0.95f, w * 0.96f, h * 0.58f)
        }
        drawPath(mainCurve, brush = brush, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        drawPath(secondaryCurve, brush = brush, style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Sleek dark-navy machined input field with luminous brushed-steel outline and dual AR/EN placeholder.
 */
@Composable
fun SilverNavyLoginField(
    value: String,
    onChange: (String) -> Unit,
    arabicLabel: String,
    englishHint: String,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    visual: VisualTransformation = VisualTransformation.None,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = arabicLabel,
                    color = Color(0xFFDCE6F4),
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Text(
                    text = englishHint,
                    color = Color(0xFFA9BCD6),
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = true,
        visualTransformation = visual,
        textStyle = TextStyle(
            color = Color.White,
            fontFamily = IbmPlexArabicFontFamily,
            fontSize = 14.5.sp
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onNext = { onImeAction?.invoke() }
        ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SilverNavyPalette.FieldBorderFocused,
            unfocusedBorderColor = SilverNavyPalette.FieldBorder,
            cursorColor = SilverNavyPalette.FieldBorderFocused,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0xD811274B),
            unfocusedContainerColor = SilverNavyPalette.FieldContainer
        )
    )
}

/**
 * Brushed steel-blue metallic primary CTA button with luminous silver rim and bilingual stacked title.
 */
@Composable
fun BrushedSteelPrimaryButton(
    primaryTitle: String,
    secondarySubtitle: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "steel_btn_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .minimumInteractiveComponentSize()
            .scale(sc)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color(0xFF7CB2FF),
                spotColor = Color(0xFF7CB2FF)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        SilverNavyPalette.ButtonSteelLeft,
                        SilverNavyPalette.ButtonSteelCenter,
                        SilverNavyPalette.ButtonSteelRight
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color(0x9993C5FD),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(interactionSource = src, indication = null, enabled = !loading) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.4.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = primaryTitle,
                    color = Color.White,
                    fontFamily = CairoFontFamily,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = secondarySubtitle,
                    color = Color(0xFFDCE8FA),
                    fontFamily = IbmPlexArabicFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
