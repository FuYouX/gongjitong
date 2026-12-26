package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val style: AppThemeStyle = AppThemeStyle.GLASS,
    val backdropTop: Color,
    val backdropMid: Color,
    val backdropBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbAccent: Color,
    val cardFillTop: Color,
    val cardFillBottom: Color,
    val dockFillTop: Color,
    val dockFillBottom: Color,
    val dockActivePill: Color,
    val borderHighlight: Color,
    val borderMid: Color,
    val borderShadow: Color,
    val topSheen: Color,
    val chipFill: Color,
    val chipSelectedFill: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val subsidyBg: Color,
    val subsidyFg: Color,
    val deductionBg: Color,
    val deductionFg: Color,
    val hybridBg: Color,
    val hybridFg: Color,
    val amberBg: Color,
    val amberFg: Color,
    val tileBlue: Color,
    val tileGreen: Color,
    val tileYellow: Color,
    val stepperBg: Color,
    val stepperFg: Color,
    val quickChipBg: Color,
    val quickChipFg: Color,
    // Hero presentation: solid gradient (default) vs frosted glass card
    val heroGlass: Boolean = false,
    val heroContent: Color = Color.White,
    val heroContentVariant: Color = Color.White.copy(alpha = 0.88f),
    val heroChipFill: Color = Color.White.copy(alpha = 0.18f),
    val heroChipBorder: Color = Color.White.copy(alpha = 0.35f),
    val heroProgress: Color = Color.White,
    val heroTrack: Color = Color.White.copy(alpha = 0.24f),
    val heroAmountStart: Color = Color.White,
    val heroAmountEnd: Color = Color.White,
    val dockActiveFg: Color = Color(0xFF0369A1),
    // Popup (AlertDialog / ModalBottomSheet) container + scrim, per theme
    val dialogFill: Color = Color.White,
    val dialogScrim: Color = Color.Black.copy(alpha = 0.32f)
)

private val CyanLightPalette = GlassPalette(
    style = AppThemeStyle.CYAN,
    isDark = false,
    backdropTop = Color(0xFFF8FAFC),
    backdropMid = Color(0xFFF8FAFC),
    backdropBottom = Color(0xFFF0F9FF),
    orbPrimary = Color(0xFF06B6D4).copy(alpha = 0.10f),
    orbSecondary = Color(0xFF2563EB).copy(alpha = 0.08f),
    orbAccent = Color(0xFF38BDF8).copy(alpha = 0.10f),
    cardFillTop = Color.White.copy(alpha = 0.98f),
    cardFillBottom = Color.White.copy(alpha = 0.96f),
    dockFillTop = Color(0xFFE2E8F0),
    dockFillBottom = Color(0xFFE2E8F0),
    dockActivePill = Color.White,
    borderHighlight = Color.White.copy(alpha = 0.95f),
    borderMid = Color(0xFFCBD5E1).copy(alpha = 0.6f),
    borderShadow = Color(0xFF0284C7).copy(alpha = 0.10f),
    topSheen = Color.White.copy(alpha = 0.85f),
    chipFill = Color(0xFFF0F9FF),
    chipSelectedFill = Color(0xFFE0F2FE),
    heroStart = Color(0xFF06B6D4),
    heroMid = Color(0xFF0284C7),
    heroEnd = Color(0xFF2563EB),
    subsidyBg = Color(0xFF22C55E).copy(alpha = 0.16f),
    subsidyFg = SubsidyGreen,
    deductionBg = Color(0xFFEF4444).copy(alpha = 0.13f),
    deductionFg = DeductionRed,
    hybridBg = Color(0xFF3B82F6).copy(alpha = 0.16f),
    hybridFg = HybridBlue,
    amberBg = Color(0xFFF59E0B).copy(alpha = 0.18f),
    amberFg = SafetyAmber,
    tileBlue = TileBlue,
    tileGreen = TileGreen,
    tileYellow = TileYellow,
    stepperBg = Color(0xFFECFEFF),
    stepperFg = Color(0xFF0369A1),
    quickChipBg = Color(0xFFF0F9FF),
    quickChipFg = Color(0xFF155E75),
    dialogFill = Color.White.copy(alpha = 0.98f),
    dialogScrim = Color(0xFF0F172A).copy(alpha = 0.32f)
)

private val CyanDarkPalette = GlassPalette(
    style = AppThemeStyle.CYAN,
    isDark = true,
    backdropTop = Color(0xFF0B1220),
    backdropMid = Color(0xFF0D1626),
    backdropBottom = Color(0xFF0B1220),
    orbPrimary = Color(0xFF06B6D4).copy(alpha = 0.14f),
    orbSecondary = Color(0xFF2563EB).copy(alpha = 0.12f),
    orbAccent = Color(0xFF38BDF8).copy(alpha = 0.10f),
    cardFillTop = Color(0xFF16233A).copy(alpha = 0.94f),
    cardFillBottom = Color(0xFF111C2E).copy(alpha = 0.92f),
    dockFillTop = Color(0xFF1E293B).copy(alpha = 0.96f),
    dockFillBottom = Color(0xFF16233A).copy(alpha = 0.94f),
    dockActivePill = Color(0xFF0284C7),
    borderHighlight = Color.White.copy(alpha = 0.22f),
    borderMid = Color(0xFF475569).copy(alpha = 0.55f),
    borderShadow = Color.Black.copy(alpha = 0.35f),
    topSheen = Color.White.copy(alpha = 0.14f),
    chipFill = Color(0xFF1E293B),
    chipSelectedFill = Color(0xFF075985),
    heroStart = Color(0xFF0891B2),
    heroMid = Color(0xFF0284C7),
    heroEnd = Color(0xFF1D4ED8),
    subsidyBg = Color(0xFF22C55E).copy(alpha = 0.20f),
    subsidyFg = DarkSubsidyGreen,
    deductionBg = Color(0xFFEF4444).copy(alpha = 0.22f),
    deductionFg = DarkDeductionRed,
    hybridBg = Color(0xFF3B82F6).copy(alpha = 0.22f),
    hybridFg = DarkHybridBlue,
    amberBg = Color(0xFFF59E0B).copy(alpha = 0.22f),
    amberFg = DarkAmberGlow,
    tileBlue = DarkTileBlue,
    tileGreen = DarkTileGreen,
    tileYellow = DarkTileYellow,
    stepperBg = Color(0xFF164E63),
    stepperFg = Color(0xFFA5F3FC),
    quickChipBg = Color(0xFF0C2D3E),
    quickChipFg = Color(0xFF7DD3FC),
    dockActiveFg = Color.White,
    dialogFill = Color(0xFF16233A).copy(alpha = 0.97f),
    dialogScrim = Color.Black.copy(alpha = 0.55f)
)


// 2 深海夜蓝: inherently dark, cyan-glow amount on deep gradient hero
private val DeepSeaPalette = CyanDarkPalette.copy(
    style = AppThemeStyle.DEEP_SEA,
    backdropTop = Color(0xFF0B1220),
    backdropMid = Color(0xFF0C1A2E),
    backdropBottom = Color(0xFF0B1220),
    orbPrimary = Color(0xFF06B6D4).copy(alpha = 0.22f),
    orbSecondary = Color(0xFF2563EB).copy(alpha = 0.18f),
    orbAccent = Color(0xFF38BDF8).copy(alpha = 0.14f),
    cardFillTop = Color(0xFF111C2E).copy(alpha = 0.97f),
    cardFillBottom = Color(0xFF0F1A2C).copy(alpha = 0.96f),
    dockFillTop = Color(0xFF111C2E),
    dockFillBottom = Color(0xFF111C2E),
    dockActivePill = Color(0xFF0284C7),
    heroStart = Color(0xFF164E63),
    heroMid = Color(0xFF0C4A6E),
    heroEnd = Color(0xFF1E3A8A),
    heroContent = Color(0xFFE2E8F0),
    heroContentVariant = Color(0xFF94A3B8),
    heroProgress = Color(0xFF38BDF8),
    heroTrack = Color.White.copy(alpha = 0.14f),
    heroAmountStart = Color(0xFF38BDF8),
    heroAmountEnd = Color(0xFF22D3EE),
    dialogFill = Color(0xFF111C2E).copy(alpha = 0.98f),
    dialogScrim = Color(0xFF020617).copy(alpha = 0.62f)
)

// 3 玻璃拟态 (Atmospheric Glass): cyan->blue->violet backdrop, frosted
// translucent-white cards (alpha ~0.45 + white rim; no true backdrop blur)
private val GlassLightPalette = CyanLightPalette.copy(
    style = AppThemeStyle.GLASS,
    backdropTop = Color(0xFFA5F3FC),
    backdropMid = Color(0xFFBFDBFE),
    backdropBottom = Color(0xFFDDD6FE),
    orbPrimary = Color(0xFF22D3EE).copy(alpha = 0.50f),
    orbSecondary = Color(0xFF60A5FA).copy(alpha = 0.45f),
    orbAccent = Color(0xFFA78BFA).copy(alpha = 0.40f),
    cardFillTop = Color.White.copy(alpha = 0.45f),
    cardFillBottom = Color.White.copy(alpha = 0.36f),
    dockFillTop = Color.White.copy(alpha = 0.45f),
    dockFillBottom = Color.White.copy(alpha = 0.40f),
    dockActivePill = Color.White.copy(alpha = 0.92f),
    borderHighlight = Color.White.copy(alpha = 0.75f),
    borderMid = Color.White.copy(alpha = 0.50f),
    borderShadow = Color(0xFF2563EB).copy(alpha = 0.18f),
    topSheen = Color.White.copy(alpha = 0.90f),
    chipFill = Color.White.copy(alpha = 0.55f),
    chipSelectedFill = Color.White.copy(alpha = 0.88f),
    tileBlue = Color.White.copy(alpha = 0.55f),
    tileGreen = Color.White.copy(alpha = 0.45f),
    tileYellow = Color.White.copy(alpha = 0.50f),
    stepperBg = Color.White.copy(alpha = 0.65f),
    stepperFg = Color(0xFF0369A1),
    quickChipBg = Color.White.copy(alpha = 0.55f),
    quickChipFg = Color(0xFF155E75),
    heroGlass = true,
    heroContent = Color(0xFF0C2D48),
    heroContentVariant = Color(0xFF155E75),
    heroChipFill = Color.White.copy(alpha = 0.55f),
    heroChipBorder = Color.White.copy(alpha = 0.70f),
    heroProgress = Color(0xFF0284C7),
    heroTrack = Color.White.copy(alpha = 0.65f),
    heroAmountStart = Color(0xFF0891B2),
    heroAmountEnd = Color(0xFF2563EB),
    dialogFill = Color.White.copy(alpha = 0.85f),
    dialogScrim = Color(0xFF155E75).copy(alpha = 0.28f)
)

private val GlassDarkPalette = CyanDarkPalette.copy(
    style = AppThemeStyle.GLASS,
    backdropTop = Color(0xFF0B1326),
    backdropMid = Color(0xFF172554),
    backdropBottom = Color(0xFF2E1065),
    orbPrimary = Color(0xFF22D3EE).copy(alpha = 0.26f),
    orbSecondary = Color(0xFF3B82F6).copy(alpha = 0.24f),
    orbAccent = Color(0xFF8B5CF6).copy(alpha = 0.22f),
    // Dark-tinted glass (not white): call sites that override alpha
    // (e.g. MetricMiniTile tintAlpha=0.9) must stay dark under white text.
    cardFillTop = Color(0xFF232F52).copy(alpha = 0.52f),
    cardFillBottom = Color(0xFF18223E).copy(alpha = 0.48f),
    dockFillTop = Color(0xFF232F52).copy(alpha = 0.60f),
    dockFillBottom = Color(0xFF18223E).copy(alpha = 0.55f),
    dockActivePill = Color(0xFF0369A1),
    borderHighlight = Color.White.copy(alpha = 0.28f),
    borderMid = Color.White.copy(alpha = 0.16f),
    borderShadow = Color.Black.copy(alpha = 0.30f),
    topSheen = Color.White.copy(alpha = 0.22f),
    chipFill = Color(0xFF2A3757).copy(alpha = 0.55f),
    chipSelectedFill = Color(0xFF0E4A6E).copy(alpha = 0.85f),
    tileBlue = Color(0xFF1D3A5F).copy(alpha = 0.65f),
    tileGreen = Color(0xFF0E3A3A).copy(alpha = 0.65f),
    tileYellow = Color(0xFF3A2E14).copy(alpha = 0.65f),
    stepperBg = Color(0xFF2A3757).copy(alpha = 0.55f),
    stepperFg = Color(0xFFA5F3FC),
    quickChipBg = Color(0xFF2A3757).copy(alpha = 0.55f),
    quickChipFg = Color(0xFF7DD3FC),
    heroGlass = true,
    heroContent = Color(0xFFE0F2FE),
    heroContentVariant = Color(0xFFA5F3FC),
    heroChipFill = Color.White.copy(alpha = 0.12f),
    heroChipBorder = Color.White.copy(alpha = 0.28f),
    heroProgress = Color(0xFF38BDF8),
    heroTrack = Color.White.copy(alpha = 0.18f),
    heroAmountStart = Color(0xFF22D3EE),
    heroAmountEnd = Color(0xFF60A5FA),
    dialogFill = Color(0xFF1B2748).copy(alpha = 0.92f),
    dialogScrim = Color(0xFF050A1A).copy(alpha = 0.60f)
)

// 4 极简黑白 (Vercel-like monochrome)
private val MonoLightPalette = CyanLightPalette.copy(
    style = AppThemeStyle.MONO,
    backdropTop = Color(0xFFFFFFFF),
    backdropMid = Color(0xFFFAFAFA),
    backdropBottom = Color(0xFFF5F5F5),
    orbPrimary = Color(0xFF171717).copy(alpha = 0.04f),
    orbSecondary = Color(0xFF737373).copy(alpha = 0.04f),
    orbAccent = Color(0xFFA3A3A3).copy(alpha = 0.04f),
    cardFillTop = Color.White.copy(alpha = 0.98f),
    cardFillBottom = Color.White.copy(alpha = 0.98f),
    dockFillTop = Color(0xFFE5E5E5),
    dockFillBottom = Color(0xFFE5E5E5),
    dockActivePill = Color(0xFF171717),
    dockActiveFg = Color.White,
    borderHighlight = Color.White.copy(alpha = 0.95f),
    borderMid = Color(0xFFE5E5E5),
    borderShadow = Color(0xFF171717).copy(alpha = 0.08f),
    chipFill = Color(0xFFF5F5F5),
    chipSelectedFill = Color(0xFFE5E5E5),
    heroStart = Color(0xFF262626),
    heroMid = Color(0xFF171717),
    heroEnd = Color(0xFF171717),
    tileBlue = Color(0xFFFAFAFA),
    tileGreen = Color(0xFFF5F5F5),
    tileYellow = Color(0xFFFAFAFA),
    stepperBg = Color(0xFFF5F5F5),
    stepperFg = Color(0xFF171717),
    quickChipBg = Color(0xFFF5F5F5),
    quickChipFg = Color(0xFF404040),
    dialogFill = Color.White,
    dialogScrim = Color.Black.copy(alpha = 0.32f)
)

private val MonoDarkPalette = CyanDarkPalette.copy(
    style = AppThemeStyle.MONO,
    backdropTop = Color(0xFF0A0A0A),
    backdropMid = Color(0xFF0A0A0A),
    backdropBottom = Color(0xFF111111),
    orbPrimary = Color(0xFFFAFAFA).copy(alpha = 0.05f),
    orbSecondary = Color(0xFFA3A3A3).copy(alpha = 0.05f),
    orbAccent = Color(0xFF737373).copy(alpha = 0.05f),
    cardFillTop = Color(0xFF171717).copy(alpha = 0.98f),
    cardFillBottom = Color(0xFF171717).copy(alpha = 0.98f),
    dockFillTop = Color(0xFF262626),
    dockFillBottom = Color(0xFF262626),
    dockActivePill = Color(0xFFFAFAFA),
    dockActiveFg = Color(0xFF171717),
    borderHighlight = Color.White.copy(alpha = 0.18f),
    borderMid = Color(0xFF404040).copy(alpha = 0.60f),
    chipFill = Color(0xFF262626),
    chipSelectedFill = Color(0xFF404040),
    heroStart = Color(0xFF262626),
    heroMid = Color(0xFF171717),
    heroEnd = Color(0xFF171717),
    tileBlue = Color(0xFF1C1C1C),
    tileGreen = Color(0xFF1C1C1C),
    tileYellow = Color(0xFF1C1C1C),
    stepperBg = Color(0xFF262626),
    stepperFg = Color(0xFFFAFAFA),
    quickChipBg = Color(0xFF262626),
    quickChipFg = Color(0xFFD4D4D4),
    dialogFill = Color(0xFF171717),
    dialogScrim = Color.Black.copy(alpha = 0.65f)
)

val LocalGlassPalette = staticCompositionLocalOf { GlassLightPalette }

private val CyanDarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF172554),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkDeductionRed,
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFEE2E2),
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = Color(0xFF0F172A),
    inversePrimary = Color(0xFF0284C7)
)

private val CyanLightScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = OnSlateContainer,
    tertiary = SafetyAmber,
    onTertiary = Color.White,
    tertiaryContainer = SafetyAmberContainer,
    onTertiaryContainer = OnSafetyAmberContainer,
    background = LightBackground,
    onBackground = DeepSteelInk,
    surface = LightSurface,
    onSurface = DeepSteelInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = MutedSteelInk,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = DeductionRed,
    onError = Color.White,
    errorContainer = DeductionRedBg,
    onErrorContainer = Color(0xFF690E0E),
    inverseSurface = Color(0xFF0F172A),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFF38BDF8)
)


private val DeepSeaScheme = CyanDarkScheme.copy(
    background = Color(0xFF0B1220),
    surface = Color(0xFF111C2E),
    surfaceVariant = Color(0xFF16233A)
)

private val GlassLightScheme = CyanLightScheme.copy(
    primary = Color(0xFF0284C7),
    primaryContainer = Color.White.copy(alpha = 0.65f),
    onPrimaryContainer = Color(0xFF0C2D48),
    secondary = Color(0xFF0369A1),
    secondaryContainer = Color.White.copy(alpha = 0.55f),
    onSecondaryContainer = Color(0xFF0C2D48),
    tertiary = Color(0xFF2563EB),
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = Color(0xFFBFDBFE),
    onBackground = Color(0xFF0C2D48),
    surface = Color.White.copy(alpha = 0.88f),
    onSurface = Color(0xFF0C2D48),
    surfaceVariant = Color.White.copy(alpha = 0.55f),
    onSurfaceVariant = Color(0xFF155E75),
    outline = Color.White.copy(alpha = 0.80f),
    outlineVariant = Color.White.copy(alpha = 0.55f),
    inverseSurface = Color(0xFF0C2D48),
    inverseOnSurface = Color.White
)

private val GlassDarkScheme = CyanDarkScheme.copy(
    background = Color(0xFF0B1326),
    onBackground = Color(0xFFE0F2FE),
    surface = Color(0xFF131B2E).copy(alpha = 0.92f),
    onSurface = Color(0xFFE0F2FE),
    // Dark tint, not white: .copy(alpha=0.55) call sites stay dark.
    surfaceVariant = Color(0xFF1E2A4A).copy(alpha = 0.65f),
    onSurfaceVariant = Color(0xFFA5F3FC),
    outline = Color.White.copy(alpha = 0.28f),
    outlineVariant = Color.White.copy(alpha = 0.16f)
)

private val MonoLightScheme = CyanLightScheme.copy(
    primary = Color(0xFF171717),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5E5),
    onPrimaryContainer = Color(0xFF171717),
    secondary = Color(0xFF737373),
    secondaryContainer = Color(0xFFF5F5F5),
    onSecondaryContainer = Color(0xFF262626),
    tertiary = Color(0xFF404040),
    tertiaryContainer = Color(0xFFE5E5E5),
    onTertiaryContainer = Color(0xFF171717),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF171717),
    surface = Color.White,
    onSurface = Color(0xFF171717),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF737373),
    outline = Color(0xFFD4D4D4),
    outlineVariant = Color(0xFFE5E5E5),
    inverseSurface = Color(0xFF171717),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFA3A3A3)
)

private val MonoDarkScheme = CyanDarkScheme.copy(
    primary = Color(0xFFFAFAFA),
    onPrimary = Color(0xFF171717),
    primaryContainer = Color(0xFF262626),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA3A3A3),
    onSecondary = Color(0xFF171717),
    secondaryContainer = Color(0xFF262626),
    onSecondaryContainer = Color(0xFFE5E5E5),
    tertiary = Color(0xFFD4D4D4),
    onTertiary = Color(0xFF171717),
    tertiaryContainer = Color(0xFF262626),
    onTertiaryContainer = Color(0xFFFAFAFA),
    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF171717),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFA3A3A3),
    outline = Color(0xFF525252),
    outlineVariant = Color(0xFF262626),
    inverseSurface = Color(0xFFFAFAFA),
    inverseOnSurface = Color(0xFF171717),
    inversePrimary = Color(0xFF404040)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GongJiTongTheme(
    style: AppThemeStyle = AppThemeStyle.GLASS,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // DEEP_SEA is inherently dark and overrides the light/dark mode;
    // other styles follow [darkTheme].
    val (colorScheme, glassPalette) = when (style) {
        AppThemeStyle.CYAN ->
            if (darkTheme) CyanDarkScheme to CyanDarkPalette
            else CyanLightScheme to CyanLightPalette
        AppThemeStyle.DEEP_SEA -> DeepSeaScheme to DeepSeaPalette
        AppThemeStyle.GLASS ->
            if (darkTheme) GlassDarkScheme to GlassDarkPalette
            else GlassLightScheme to GlassLightPalette
        AppThemeStyle.MONO ->
            if (darkTheme) MonoDarkScheme to MonoDarkPalette
            else MonoLightScheme to MonoLightPalette
    }
    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
