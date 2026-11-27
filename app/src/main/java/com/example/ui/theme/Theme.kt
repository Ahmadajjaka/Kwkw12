package com.example.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalPrintshop
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class Mamo3dThemeStyle(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val isDark: Boolean,
    val badgeLabel: String,
    val previewBackdrop: Color,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewGlow: Color
) {
    ROYAL_NAVY_LIGHT(
        id = "royal_navy_light",
        titleAr = "الأبيض الملكي 3D",
        subtitleAr = "زجاج لؤلؤي ناصع مع كحلي ملكي ولمسات ذهبية بارزة",
        isDark = false,
        badgeLabel = "فاتح 3D",
        previewBackdrop = Color(0xFFE8EFF8),
        previewPrimary = NavyDeep,
        previewSecondary = GoldAccent,
        previewGlow = Color(0xFF3B82F6)
    ),
    PLATINUM_PEARL_3D(
        id = "platinum_pearl_3d",
        titleAr = "البلاتيني الفضي 3D",
        subtitleAr = "مظهر هندسي نهاري بلون البلاتين والكروم الفضي والأزرق الكوبالت",
        isDark = false,
        badgeLabel = "فاتح 3D",
        previewBackdrop = Color(0xFFE2E8F0),
        previewPrimary = PlatinumCobalt,
        previewSecondary = PlatinumSteel,
        previewGlow = Color(0xFF38BDF8)
    ),
    MIDNIGHT_GOLD_3D(
        id = "midnight_gold_3d",
        titleAr = "الكحلي والذهب الليلي 3D",
        subtitleAr = "استوديو ليلي فاخر بكحلي عميق وحواف ذهبية مصقولة",
        isDark = true,
        badgeLabel = "داكن 3D",
        previewBackdrop = Color(0xFF071326),
        previewPrimary = GoldBright,
        previewSecondary = NavyRoyal,
        previewGlow = GoldBright
    ),
    TITANIUM_CYBER_3D(
        id = "titanium_cyber_3d",
        titleAr = "التيتانيوم السماوي 3D",
        subtitleAr = "معدن تيتانيوم داكن بإضاءة نيون سماوية وتباين هندسي حاد",
        isDark = true,
        badgeLabel = "داكن 3D",
        previewBackdrop = Color(0xFF060E1B),
        previewPrimary = CyberCyan,
        previewSecondary = CyberSilver,
        previewGlow = CyberCyan
    ),
    EMERALD_BRONZE_3D(
        id = "emerald_bronze_3d",
        titleAr = "الزمردي والبرونزي 3D",
        subtitleAr = "خلفية زمردية فخمة مع معدن برونزي دافئ وإضاءة خضراء ثلاثية الأبعاد",
        isDark = true,
        badgeLabel = "داكن 3D",
        previewBackdrop = Color(0xFF051A14),
        previewPrimary = EmeraldBronze,
        previewSecondary = EmeraldMint,
        previewGlow = EmeraldMint
    ),
    OBSIDIAN_CRIMSON_3D(
        id = "obsidian_crimson_3d",
        titleAr = "الأوبسيديان والنحاسي 3D",
        subtitleAr = "عمق بركاني داكن بتوهج نحاسي وياقوتي فاخر للعمل الليلي",
        isDark = true,
        badgeLabel = "داكن 3D",
        previewBackdrop = Color(0xFF120919),
        previewPrimary = ObsidianCopper,
        previewSecondary = ObsidianRuby,
        previewGlow = ObsidianCopper
    );

    companion object {
        fun fromId(id: String?): Mamo3dThemeStyle? =
            entries.firstOrNull { it.id == id }
    }
}

data class MamoThemeIcons(
    val styleLabelAr: String,
    val store: ImageVector,
    val dashboard: ImageVector,
    val sales: ImageVector,
    val purchases: ImageVector,
    val inventory: ImageVector,
    val parties: ImageVector,
    val cash: ImageVector,
    val reports: ImageVector,
    val aiAssistant: ImageVector,
    val settings: ImageVector,
    val security: ImageVector,
    val pdfExport: ImageVector,
    val themePalette: ImageVector
)

fun mamoIconsFor(style: Mamo3dThemeStyle): MamoThemeIcons = when (style) {
    Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> MamoThemeIcons(
        styleLabelAr = "أيقونات ملكية كلاسيكية",
        store = Icons.Default.Store,
        dashboard = Icons.Default.Dashboard,
        sales = Icons.AutoMirrored.Filled.ReceiptLong,
        purchases = Icons.Default.ShoppingBag,
        inventory = Icons.Default.Inventory,
        parties = Icons.Default.People,
        cash = Icons.Default.AccountBalance,
        reports = Icons.Default.Assessment,
        aiAssistant = Icons.Default.AutoAwesome,
        settings = Icons.Default.Settings,
        security = Icons.Default.Shield,
        pdfExport = Icons.Default.PictureAsPdf,
        themePalette = Icons.Default.Palette
    )
    Mamo3dThemeStyle.PLATINUM_PEARL_3D -> MamoThemeIcons(
        styleLabelAr = "أيقونات هندسية مخططة",
        store = Icons.Outlined.Storefront,
        dashboard = Icons.Outlined.Dashboard,
        sales = Icons.AutoMirrored.Outlined.ReceiptLong,
        purchases = Icons.Outlined.ShoppingBag,
        inventory = Icons.Outlined.Inventory2,
        parties = Icons.Outlined.People,
        cash = Icons.Outlined.AccountBalanceWallet,
        reports = Icons.Outlined.Assessment,
        aiAssistant = Icons.Outlined.AutoAwesome,
        settings = Icons.Outlined.Settings,
        security = Icons.Outlined.VerifiedUser,
        pdfExport = Icons.Outlined.PictureAsPdf,
        themePalette = Icons.Default.SpaceDashboard
    )
    Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> MamoThemeIcons(
        styleLabelAr = "أيقونات ذهبية فاخرة",
        store = Icons.Default.Diamond,
        dashboard = Icons.Default.SpaceDashboard,
        sales = Icons.Default.Receipt,
        purchases = Icons.Default.ShoppingCartCheckout,
        inventory = Icons.Default.Category,
        parties = Icons.Default.People,
        cash = Icons.Default.Savings,
        reports = Icons.Default.Assessment,
        aiAssistant = Icons.Default.AutoAwesome,
        settings = Icons.Default.DisplaySettings,
        security = Icons.Default.AdminPanelSettings,
        pdfExport = Icons.Default.LocalPrintshop,
        themePalette = Icons.Default.Diamond
    )
    Mamo3dThemeStyle.TITANIUM_CYBER_3D -> MamoThemeIcons(
        styleLabelAr = "أيقونات تيتانيوم تقنية",
        store = Icons.Default.PrecisionManufacturing,
        dashboard = Icons.Default.GridView,
        sales = Icons.Default.QrCode2,
        purchases = Icons.Default.LocalShipping,
        inventory = Icons.Default.Widgets,
        parties = Icons.Default.People,
        cash = Icons.Default.CurrencyExchange,
        reports = Icons.Default.Assessment,
        aiAssistant = Icons.Default.Memory,
        settings = Icons.Default.Memory,
        security = Icons.Default.Security,
        pdfExport = Icons.Default.Print,
        themePalette = Icons.Default.Widgets
    )
    Mamo3dThemeStyle.EMERALD_BRONZE_3D -> MamoThemeIcons(
        styleLabelAr = "أيقونات زمردية منسابة",
        store = Icons.Default.Storefront,
        dashboard = Icons.Default.Home,
        sales = Icons.AutoMirrored.Outlined.Article,
        purchases = Icons.Default.ShoppingBasket,
        inventory = Icons.Default.Layers,
        parties = Icons.Default.People,
        cash = Icons.Default.Payments,
        reports = Icons.Default.Assessment,
        aiAssistant = Icons.Default.AutoAwesome,
        settings = Icons.Default.Palette,
        security = Icons.Default.VerifiedUser,
        pdfExport = Icons.Default.PictureAsPdf,
        themePalette = Icons.Default.Layers
    )
    Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> MamoThemeIcons(
        styleLabelAr = "أيقونات صناعية قوية",
        store = Icons.Default.Hardware,
        dashboard = Icons.Default.Speed,
        sales = Icons.Default.PointOfSale,
        purchases = Icons.Default.AddBusiness,
        inventory = Icons.Default.Handyman,
        parties = Icons.Default.People,
        cash = Icons.Default.Wallet,
        reports = Icons.Default.Assessment,
        aiAssistant = Icons.Default.AutoAwesome,
        settings = Icons.Default.BuildCircle,
        security = Icons.Default.GppGood,
        pdfExport = Icons.Default.Print,
        themePalette = Icons.Default.Hardware
    )
}

fun shapeStyleLabelAr(style: Mamo3dThemeStyle): String = when (style) {
    Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> "زوايا كلاسيكية متوازنة (14dp)"
    Mamo3dThemeStyle.PLATINUM_PEARL_3D -> "حواف هندسية دقيقة (8dp)"
    Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> "انحناءات فاخرة ناعمة (20dp)"
    Mamo3dThemeStyle.TITANIUM_CYBER_3D -> "حواف مشطوفة تقنية (CutCorner)"
    Mamo3dThemeStyle.EMERALD_BRONZE_3D -> "أشكال عضوية متناظرة (22dp/6dp)"
    Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> "أوجه بركانية مشطوفة (Cut/Asym)"
}

fun mamoShapesFor(style: Mamo3dThemeStyle): Shapes = when (style) {
    Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(26.dp)
    )
    Mamo3dThemeStyle.PLATINUM_PEARL_3D -> Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(18.dp)
    )
    Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> Shapes(
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(26.dp),
        extraLarge = RoundedCornerShape(32.dp)
    )
    Mamo3dThemeStyle.TITANIUM_CYBER_3D -> Shapes(
        small = CutCornerShape(6.dp),
        medium = CutCornerShape(10.dp),
        large = CutCornerShape(14.dp),
        extraLarge = CutCornerShape(18.dp)
    )
    Mamo3dThemeStyle.EMERALD_BRONZE_3D -> Shapes(
        small = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp),
        medium = RoundedCornerShape(topStart = 20.dp, bottomEnd = 20.dp, topEnd = 6.dp, bottomStart = 6.dp),
        large = RoundedCornerShape(topStart = 26.dp, bottomEnd = 26.dp, topEnd = 8.dp, bottomStart = 8.dp),
        extraLarge = RoundedCornerShape(30.dp)
    )
    Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> Shapes(
        small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 2.dp, bottomStart = 2.dp),
        medium = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 4.dp, bottomStart = 4.dp),
        large = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
        extraLarge = CutCornerShape(22.dp)
    )
}

data class MamoExtendedColors(
    val isDark: Boolean,
    val gold: Color,
    val goldContainer: Color,
    val profit: Color,
    val profitContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val themeStyle: Mamo3dThemeStyle = if (isDark) Mamo3dThemeStyle.MIDNIGHT_GOLD_3D else Mamo3dThemeStyle.ROYAL_NAVY_LIGHT,
    val backdropTop: Color = if (isDark) Color(0xFF040B16) else Color(0xFFEEF3FA),
    val backdropMid: Color = if (isDark) Color(0xFF0B1E3B) else Color(0xFFE3ECF7),
    val backdropBottom: Color = if (isDark) Color(0xFF061123) else Color(0xFFF6F9FD),
    val ambientPrimaryGlow: Color = gold,
    val ambientSecondaryGlow: Color = if (isDark) Color(0xFF1E4C8A) else Color(0xFF3B82F6),
    val backdropImageAlpha: Float = if (isDark) 0.36f else 0.13f,
    val bevelTopHighlight: Color = if (isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.95f),
    val bevelBottomShade: Color = glassBorder.copy(alpha = if (isDark) 0.50f else 0.78f),
    val wireframeColor: Color = if (isDark) gold.copy(alpha = 0.09f) else Color(0xFF16325B).copy(alpha = 0.06f),
    val accentBrushStart: Color = gold,
    val accentBrushEnd: Color = if (isDark) Color(0xFF1E4C8A) else NavyRoyal
)

val LocalMamoColors = staticCompositionLocalOf {
    MamoExtendedColors(
        isDark = false,
        gold = GoldAccent,
        goldContainer = GoldLight,
        profit = ProfitGreen,
        profitContainer = ProfitGreenContainerLight,
        loss = LossRed,
        lossContainer = LossRedContainerLight,
        warning = WarningAmber,
        warningContainer = WarningAmberContainerLight,
        glassSurface = Color(0xEBFFFFFF),
        glassBorder = LightBorder
    )
}

val LocalMamoIcons = staticCompositionLocalOf {
    mamoIconsFor(Mamo3dThemeStyle.ROYAL_NAVY_LIGHT)
}

private val LightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = Color.White,
    primaryContainer = NavyRoyal,
    onPrimaryContainer = Color.White,
    secondary = GoldAccent,
    onSecondary = NavyDeep,
    secondaryContainer = GoldLight,
    onSecondaryContainer = NavyDeep,
    tertiary = NavySoft,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = LossRed,
    onError = Color.White
)

private val PlatinumLightColorScheme = lightColorScheme(
    primary = PlatinumCobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = PlatinumTextPrimary,
    secondary = PlatinumSteel,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = PlatinumTextPrimary,
    tertiary = Color(0xFF334155),
    onTertiary = Color.White,
    background = PlatinumBackground,
    onBackground = PlatinumTextPrimary,
    surface = PlatinumSurface,
    onSurface = PlatinumTextPrimary,
    surfaceVariant = PlatinumSurfaceVariant,
    onSurfaceVariant = PlatinumTextSecondary,
    outline = PlatinumBorder,
    error = LossRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyRoyal,
    onPrimaryContainer = DarkTextPrimary,
    secondary = GoldAccent,
    onSecondary = NavyDeep,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = GoldBright,
    tertiary = NavySoft,
    onTertiary = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = LossRed,
    onError = Color.White
)

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = Color(0xFF041320),
    primaryContainer = Color(0xFF0E3A5C),
    onPrimaryContainer = DarkTextPrimary,
    secondary = CyberSilver,
    onSecondary = Color(0xFF060C16),
    secondaryContainer = CyberSurfaceVariant,
    onSecondaryContainer = CyberCyan,
    tertiary = CyberCyanSoft,
    onTertiary = Color.White,
    background = CyberBackground,
    onBackground = DarkTextPrimary,
    surface = CyberSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = Color(0xFF94B2CE),
    outline = CyberBorder,
    error = LossRed,
    onError = Color.White
)

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldBronze,
    onPrimary = Color(0xFF061A14),
    primaryContainer = Color(0xFF134436),
    onPrimaryContainer = DarkTextPrimary,
    secondary = EmeraldMint,
    onSecondary = Color(0xFF041410),
    secondaryContainer = EmeraldSurfaceVariant,
    onSecondaryContainer = EmeraldBronze,
    tertiary = EmeraldMint,
    onTertiary = Color(0xFF041410),
    background = EmeraldBackground,
    onBackground = DarkTextPrimary,
    surface = EmeraldSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = EmeraldSurfaceVariant,
    onSurfaceVariant = EmeraldTextSecondary,
    outline = EmeraldBorder,
    error = LossRed,
    onError = Color.White
)

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = ObsidianCopper,
    onPrimary = Color(0xFF1D0C04),
    primaryContainer = Color(0xFF42214A),
    onPrimaryContainer = DarkTextPrimary,
    secondary = ObsidianRuby,
    onSecondary = Color.White,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = ObsidianCopper,
    tertiary = ObsidianRuby,
    onTertiary = Color.White,
    background = ObsidianBackground,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianBorder,
    error = LossRed,
    onError = Color.White
)

@Composable
fun MamoTheme(
    darkTheme: Boolean = false,
    themeStyle: Mamo3dThemeStyle? = null,
    content: @Composable () -> Unit
) {
    val resolvedStyle = themeStyle
        ?: if (darkTheme) Mamo3dThemeStyle.MIDNIGHT_GOLD_3D else Mamo3dThemeStyle.ROYAL_NAVY_LIGHT

    val colorScheme = when (resolvedStyle) {
        Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> LightColorScheme
        Mamo3dThemeStyle.PLATINUM_PEARL_3D -> PlatinumLightColorScheme
        Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> DarkColorScheme
        Mamo3dThemeStyle.TITANIUM_CYBER_3D -> CyberDarkColorScheme
        Mamo3dThemeStyle.EMERALD_BRONZE_3D -> EmeraldDarkColorScheme
        Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> ObsidianDarkColorScheme
    }

    val extendedColors = when (resolvedStyle) {
        Mamo3dThemeStyle.ROYAL_NAVY_LIGHT -> MamoExtendedColors(
            isDark = false,
            gold = GoldAccent,
            goldContainer = GoldLight,
            profit = ProfitGreen,
            profitContainer = ProfitGreenContainerLight,
            loss = LossRed,
            lossContainer = LossRedContainerLight,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerLight,
            glassSurface = Color(0xEBFFFFFF),
            glassBorder = Color(0xD8CBD6E4),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFFEEF3FA),
            backdropMid = Color(0xFFE3ECF7),
            backdropBottom = Color(0xFFF6F9FD),
            ambientPrimaryGlow = GoldAccent,
            ambientSecondaryGlow = Color(0xFF2563EB),
            backdropImageAlpha = 0.13f,
            bevelTopHighlight = Color.White.copy(alpha = 0.96f),
            bevelBottomShade = Color(0xFFD0DCEB),
            wireframeColor = Color(0xFF16325B).copy(alpha = 0.065f),
            accentBrushStart = GoldAccent,
            accentBrushEnd = NavyRoyal
        )
        Mamo3dThemeStyle.PLATINUM_PEARL_3D -> MamoExtendedColors(
            isDark = false,
            gold = PlatinumSteel,
            goldContainer = Color(0xFFE0F2FE),
            profit = ProfitGreen,
            profitContainer = ProfitGreenContainerLight,
            loss = LossRed,
            lossContainer = LossRedContainerLight,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerLight,
            glassSurface = Color(0xEDF8FBFF),
            glassBorder = Color(0xD8BAC8DC),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFFE7EDF5),
            backdropMid = Color(0xFFDCE5F2),
            backdropBottom = Color(0xFFF3F6FB),
            ambientPrimaryGlow = PlatinumSteel,
            ambientSecondaryGlow = PlatinumCobalt,
            backdropImageAlpha = 0.14f,
            bevelTopHighlight = Color.White,
            bevelBottomShade = Color(0xFFB6C6DC),
            wireframeColor = PlatinumCobalt.copy(alpha = 0.07f),
            accentBrushStart = PlatinumSteel,
            accentBrushEnd = PlatinumCobalt
        )
        Mamo3dThemeStyle.MIDNIGHT_GOLD_3D -> MamoExtendedColors(
            isDark = true,
            gold = GoldBright,
            goldContainer = DarkSurfaceVariant,
            profit = ProfitGreen,
            profitContainer = ProfitGreenContainerDark,
            loss = LossRed,
            lossContainer = LossRedContainerDark,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerDark,
            glassSurface = Color(0xD40B182C),
            glassBorder = Color(0x6BE5B84B),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFF040B16),
            backdropMid = Color(0xFF0B1E3B),
            backdropBottom = Color(0xFF061123),
            ambientPrimaryGlow = GoldBright,
            ambientSecondaryGlow = Color(0xFF1E4C8A),
            backdropImageAlpha = 0.36f,
            bevelTopHighlight = Color(0x4DFDE68A),
            bevelBottomShade = Color(0x55E5B84B),
            wireframeColor = GoldBright.copy(alpha = 0.09f),
            accentBrushStart = GoldBright,
            accentBrushEnd = Color(0xFF1E4C8A)
        )
        Mamo3dThemeStyle.TITANIUM_CYBER_3D -> MamoExtendedColors(
            isDark = true,
            gold = CyberCyan,
            goldContainer = CyberSurfaceVariant,
            profit = Color(0xFF10B981),
            profitContainer = Color(0xFF0B372B),
            loss = LossRed,
            lossContainer = LossRedContainerDark,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerDark,
            glassSurface = Color(0xD60A1626),
            glassBorder = Color(0x7038BDF8),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFF030812),
            backdropMid = Color(0xFF0B1E34),
            backdropBottom = Color(0xFF050D1A),
            ambientPrimaryGlow = CyberCyan,
            ambientSecondaryGlow = Color(0xFF6366F1),
            backdropImageAlpha = 0.34f,
            bevelTopHighlight = Color(0x55BAE6FD),
            bevelBottomShade = Color(0x550284C7),
            wireframeColor = CyberCyan.copy(alpha = 0.11f),
            accentBrushStart = CyberCyan,
            accentBrushEnd = Color(0xFF1D4ED8)
        )
        Mamo3dThemeStyle.EMERALD_BRONZE_3D -> MamoExtendedColors(
            isDark = true,
            gold = EmeraldBronze,
            goldContainer = EmeraldSurfaceVariant,
            profit = EmeraldMint,
            profitContainer = Color(0xFF0B3C2E),
            loss = LossRed,
            lossContainer = LossRedContainerDark,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerDark,
            glassSurface = Color(0xD6071D17),
            glassBorder = Color(0x70E2A84B),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFF03100C),
            backdropMid = Color(0xFF0A2B22),
            backdropBottom = Color(0xFF041611),
            ambientPrimaryGlow = EmeraldBronze,
            ambientSecondaryGlow = EmeraldMint,
            backdropImageAlpha = 0.32f,
            bevelTopHighlight = Color(0x4DFDE68A),
            bevelBottomShade = Color(0x5510B981),
            wireframeColor = EmeraldMint.copy(alpha = 0.10f),
            accentBrushStart = EmeraldBronze,
            accentBrushEnd = EmeraldMint
        )
        Mamo3dThemeStyle.OBSIDIAN_CRIMSON_3D -> MamoExtendedColors(
            isDark = true,
            gold = ObsidianCopper,
            goldContainer = ObsidianSurfaceVariant,
            profit = Color(0xFF34D399),
            profitContainer = Color(0xFF0B372B),
            loss = Color(0xFFFB7185),
            lossContainer = Color(0xFF4C1222),
            warning = WarningAmber,
            warningContainer = WarningAmberContainerDark,
            glassSurface = Color(0xD8150C1D),
            glassBorder = Color(0x70FB923C),
            themeStyle = resolvedStyle,
            backdropTop = Color(0xFF09040E),
            backdropMid = Color(0xFF21102E),
            backdropBottom = Color(0xFF0E0715),
            ambientPrimaryGlow = ObsidianCopper,
            ambientSecondaryGlow = ObsidianRuby,
            backdropImageAlpha = 0.34f,
            bevelTopHighlight = Color(0x55FED7AA),
            bevelBottomShade = Color(0x55E11D48),
            wireframeColor = ObsidianCopper.copy(alpha = 0.10f),
            accentBrushStart = ObsidianCopper,
            accentBrushEnd = ObsidianRuby
        )
    }

    val themeTypography = mamoTypographyFor(resolvedStyle)
    val themeShapes = mamoShapesFor(resolvedStyle)
    val themeIcons = mamoIconsFor(resolvedStyle)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalMamoColors provides extendedColors,
        LocalMamoIcons provides themeIcons
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = themeTypography,
            shapes = themeShapes,
            content = content
        )
    }
}
