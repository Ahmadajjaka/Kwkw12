package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val ReemKufiFontFamily = FontFamily(
    Font(R.font.reem_kufi, FontWeight.Normal),
    Font(R.font.reem_kufi, FontWeight.Medium),
    Font(R.font.reem_kufi, FontWeight.SemiBold),
    Font(R.font.reem_kufi, FontWeight.Bold)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.SemiBold),
    Font(R.font.tajawal, FontWeight.Bold)
)

val ReadexProFontFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Medium),
    Font(R.font.readex_pro, FontWeight.SemiBold),
    Font(R.font.readex_pro, FontWeight.Bold)
)

val ChangaFontFamily = FontFamily(
    Font(R.font.changa, FontWeight.Normal),
    Font(R.font.changa, FontWeight.Medium),
    Font(R.font.changa, FontWeight.SemiBold),
    Font(R.font.changa, FontWeight.Bold)
)

val ElMessiriFontFamily = FontFamily(
    Font(R.font.el_messiri, FontWeight.Normal),
    Font(R.font.el_messiri, FontWeight.Medium),
    Font(R.font.el_messiri, FontWeight.SemiBold),
    Font(R.font.el_messiri, FontWeight.Bold)
)

data class MamoThemeFontPairing(
    val displayLabelAr: String,
    val headingFamily: FontFamily,
    val bodyFamily: FontFamily,
    val headingWeight: FontWeight = FontWeight.Bold
)

fun fontPairingFor(style: Mamo3dThemeStyle): MamoThemeFontPairing = when (style) {
    Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> MamoThemeFontPairing(
        displayLabelAr = "Amiri + Tajawal (كلاسيكي ملكي)",
        headingFamily = AmiriFontFamily,
        bodyFamily = TajawalFontFamily
    )
    Mamo3dThemeStyle.PLATINUM_PEARL_3D -> MamoThemeFontPairing(
        displayLabelAr = "Readex Pro + IBM Plex (هندسي عصري)",
        headingFamily = ReadexProFontFamily,
        bodyFamily = IbmPlexArabicFontFamily
    )
    Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> MamoThemeFontPairing(
        displayLabelAr = "El Messiri + Cairo (فاخر ليلي)",
        headingFamily = ElMessiriFontFamily,
        bodyFamily = CairoFontFamily
    )
    Mamo3dThemeStyle.TITANIUM_CYBER_3D -> MamoThemeFontPairing(
        displayLabelAr = "Changa + IBM Plex (تقني تيتانيوم)",
        headingFamily = ChangaFontFamily,
        bodyFamily = IbmPlexArabicFontFamily
    )
    Mamo3dThemeStyle.EMERALD_BRONZE_3D -> MamoThemeFontPairing(
        displayLabelAr = "Reem Kufi + Tajawal (كوفي زمردي)",
        headingFamily = ReemKufiFontFamily,
        bodyFamily = TajawalFontFamily
    )
    Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> MamoThemeFontPairing(
        displayLabelAr = "Cairo + Readex Pro (بركاني حاد)",
        headingFamily = CairoFontFamily,
        bodyFamily = ReadexProFontFamily
    )
}

fun mamoTypographyFor(style: Mamo3dThemeStyle): Typography {
    val pair = fontPairingFor(style)
    val h = pair.headingFamily
    val b = pair.bodyFamily
    val w = pair.headingWeight
    return Typography(
        displaySmall = TextStyle(
            fontFamily = h,
            fontWeight = w,
            fontSize = 30.sp,
            lineHeight = 38.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = h,
            fontWeight = w,
            fontSize = 24.sp,
            lineHeight = 32.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = h,
            fontWeight = w,
            fontSize = 20.sp,
            lineHeight = 28.sp
        ),
        titleLarge = TextStyle(
            fontFamily = h,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 25.sp
        ),
        titleMedium = TextStyle(
            fontFamily = h,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = h,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = b,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}

val MamoTypography = mamoTypographyFor(Mamo3dThemeStyle.ROYAL_NAVY_LIGHT)
