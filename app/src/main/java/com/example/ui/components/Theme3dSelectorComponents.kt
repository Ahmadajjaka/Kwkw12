package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalMamoColors
import com.example.ui.theme.LocalMamoIcons
import com.example.ui.theme.Mamo3dThemeStyle
import com.example.ui.theme.fontPairingFor
import com.example.ui.theme.mamoIconsFor
import com.example.ui.theme.mamoShapesFor
import com.example.ui.theme.shapeStyleLabelAr

@Composable
fun Theme3dStudioSectionCard(
    currentTheme: Mamo3dThemeStyle,
    onSelectTheme: (Mamo3dThemeStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val mamoColors = LocalMamoColors.current
    val mamoIcons = LocalMamoIcons.current
    val currentPairing = fontPairingFor(currentTheme)

    GlassCard(
        highlightGold = true,
        modifier = modifier.fillMaxWidth().testTag("theme_3d_studio_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = mamoColors.gold.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = mamoIcons.themePalette,
                    contentDescription = null,
                    tint = mamoColors.gold,
                    modifier = Modifier.padding(10.dp).size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "استوديو السمات والخطوط والأشكال (3D)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "النشط: ${currentTheme.titleAr} • ${currentPairing.displayLabelAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${shapeStyleLabelAr(currentTheme)} • ${mamoIcons.styleLabelAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = mamoColors.gold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(Mamo3dThemeStyle.entries, key = { it.id }) { style ->
                Theme3dPreviewTile(
                    style = style,
                    isSelected = style == currentTheme,
                    onClick = { onSelectTheme(style) },
                    modifier = Modifier.width(194.dp)
                )
            }
        }
    }
}

@Composable
fun Theme3dPickerDialog(
    currentTheme: Mamo3dThemeStyle,
    onSelectTheme: (Mamo3dThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val mamoColors = LocalMamoColors.current
    val mamoIcons = LocalMamoIcons.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = mamoIcons.themePalette,
                    contentDescription = null,
                    tint = mamoColors.gold
                )
                Text(
                    text = "السمات والخطوط والأشكال",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "كل سمة تغيّر الخطوط العربية، زوايا الأشكال الهندسية، والأيقونات الخاصة بها فوراً:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Mamo3dThemeStyle.entries.forEach { style ->
                    Theme3dPreviewRowCard(
                        style = style,
                        isSelected = style == currentTheme,
                        onClick = {
                            onSelectTheme(style)
                            onDismiss()
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun Theme3dPreviewTile(
    style: Mamo3dThemeStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val styleShapes = mamoShapesFor(style)
    val styleFonts = fontPairingFor(style)
    val styleIcons = mamoIconsFor(style)

    Surface(
        shape = styleShapes.medium,
        color = style.previewBackdrop,
        shadowElevation = if (isSelected) 10.dp else 4.dp,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) style.previewPrimary else style.previewSecondary.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .clip(styleShapes.medium)
            .clickable(onClick = onClick)
            .testTag("theme_tile_${style.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 3D Live Canvas Miniature Stage + Theme Icons Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(styleShapes.small)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                style.previewBackdrop,
                                style.previewSecondary.copy(alpha = if (style.isDark) 0.35f else 0.25f)
                            )
                        )
                    )
                    // 3D Lit Sphere
                    val sphereR = h * 0.34f
                    val center = Offset(w * 0.22f, h * 0.38f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                style.previewGlow,
                                style.previewPrimary.copy(alpha = 0.4f)
                            ),
                            center = Offset(center.x - sphereR * 0.3f, center.y - sphereR * 0.3f),
                            radius = sphereR * 1.4f
                        ),
                        radius = sphereR,
                        center = center
                    )
                    // 3D Frosted Mini Card Bevel
                    drawRoundRect(
                        color = if (style.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.82f),
                        topLeft = Offset(w * 0.40f, h * 0.18f),
                        size = Size(w * 0.52f, h * 0.64f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = style.previewPrimary,
                        topLeft = Offset(w * 0.46f, h * 0.32f),
                        size = Size(w * 0.34f, h * 0.14f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = style.previewSecondary.copy(alpha = 0.7f),
                        topLeft = Offset(w * 0.46f, h * 0.56f),
                        size = Size(w * 0.22f, h * 0.10f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }

                // Theme-specific icons strip
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(styleIcons.store, styleIcons.sales, styleIcons.inventory).forEach { ic ->
                        Surface(
                            shape = styleShapes.small,
                            color = if (style.isDark) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.85f)
                        ) {
                            Icon(
                                imageVector = ic,
                                contentDescription = null,
                                tint = style.previewPrimary,
                                modifier = Modifier.padding(3.dp).size(13.dp)
                            )
                        }
                    }
                }

                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = style.previewPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "محدد",
                                tint = if (style.isDark) Color(0xFF060E1B) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = style.titleAr,
                    fontFamily = styleFonts.headingFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (style.isDark) Color.White else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = styleFonts.displayLabelAr,
                    fontFamily = styleFonts.bodyFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = style.previewPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = shapeStyleLabelAr(style),
                    fontFamily = styleFonts.bodyFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (style.isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Theme3dPreviewRowCard(
    style: Mamo3dThemeStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val styleShapes = mamoShapesFor(style)
    val styleFonts = fontPairingFor(style)
    val styleIcons = mamoIconsFor(style)

    Surface(
        shape = styleShapes.medium,
        color = style.previewBackdrop,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) style.previewPrimary else style.previewSecondary.copy(alpha = 0.38f)
        ),
        shadowElevation = if (isSelected) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(styleShapes.medium)
            .clickable(onClick = onClick)
            .testTag("theme_dialog_option_${style.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Theme emblem shaped box with theme icon
            Surface(
                shape = styleShapes.small,
                color = style.previewPrimary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, style.previewPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = styleIcons.store,
                        contentDescription = null,
                        tint = style.previewPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = style.titleAr,
                        fontFamily = styleFonts.headingFamily,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (style.isDark) Color.White else Color(0xFF0F172A)
                    )
                    Surface(
                        shape = styleShapes.small,
                        color = style.previewPrimary.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = style.badgeLabel,
                            fontFamily = styleFonts.bodyFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = style.previewPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${styleFonts.displayLabelAr} • ${shapeStyleLabelAr(style)}",
                    fontFamily = styleFonts.bodyFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (style.isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "الثيم النشط",
                    tint = style.previewPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
