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
    val quickChipFg: Color
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    backdropTop = Color(0xFFFFF7ED),
    backdropMid = Color(0xFFFFF7ED),
    backdropBottom = Color(0xFFFFEDD5),
    orbPrimary = Color(0xFFF97316).copy(alpha = 0.14f),
    orbSecondary = Color(0xFFEC4899).copy(alpha = 0.10f),
    orbAccent = Color(0xFFF59E0B).copy(alpha = 0.12f),
    cardFillTop = Color.White.copy(alpha = 0.97f),
    cardFillBottom = Color.White.copy(alpha = 0.94f),
    dockFillTop = Color.White.copy(alpha = 0.96f),
    dockFillBottom = Color.White.copy(alpha = 0.92f),
    dockActivePill = Color(0xFFF97316),
    borderHighlight = Color.White.copy(alpha = 0.95f),
    borderMid = Color(0xFFE7DDD0).copy(alpha = 0.7f),
    borderShadow = Color(0xFF9A3412).copy(alpha = 0.10f),
    topSheen = Color.White.copy(alpha = 0.85f),
    chipFill = Color(0xFFFFF7ED),
    chipSelectedFill = Color(0xFFFFEDD5),
    heroStart = Color(0xFFF97316),
    heroMid = Color(0xFFF45D3A),
    heroEnd = Color(0xFFEC4899),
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
    stepperBg = Color(0xFFFFEDD5),
    stepperFg = Color(0xFFEA580C),
    quickChipBg = Color(0xFFFFF7ED),
    quickChipFg = Color(0xFF9A3412)
)

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    backdropTop = Color(0xFF171210),
    backdropMid = Color(0xFF1D1611),
    backdropBottom = Color(0xFF171210),
    orbPrimary = Color(0xFFF97316).copy(alpha = 0.16f),
    orbSecondary = Color(0xFFEC4899).copy(alpha = 0.12f),
    orbAccent = Color(0xFFF59E0B).copy(alpha = 0.10f),
    cardFillTop = Color(0xFF2E2620).copy(alpha = 0.94f),
    cardFillBottom = Color(0xFF241E1A).copy(alpha = 0.92f),
    dockFillTop = Color(0xFF2E2620).copy(alpha = 0.96f),
    dockFillBottom = Color(0xFF241E1A).copy(alpha = 0.94f),
    dockActivePill = Color(0xFFF97316),
    borderHighlight = Color.White.copy(alpha = 0.22f),
    borderMid = Color(0xFF57493F).copy(alpha = 0.55f),
    borderShadow = Color.Black.copy(alpha = 0.35f),
    topSheen = Color.White.copy(alpha = 0.14f),
    chipFill = Color(0xFF322A25),
    chipSelectedFill = Color(0xFF7C2D12),
    heroStart = Color(0xFFEA580C),
    heroMid = Color(0xFFE04E35),
    heroEnd = Color(0xFFDB2777),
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
    stepperBg = Color(0xFF7C2D12),
    stepperFg = Color(0xFFFDBA74),
    quickChipBg = Color(0xFF322A25),
    quickChipFg = Color(0xFFFDBA74)
)

val LocalGlassPalette = staticCompositionLocalOf { LightGlassPalette }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF2E1900),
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
    inverseSurface = Color(0xFFF5EFE9),
    inverseOnSurface = Color(0xFF292524),
    inversePrimary = Color(0xFFEA580C)
)

private val LightColorScheme = lightColorScheme(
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
    inverseSurface = Color(0xFF292524),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFFB923C)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GongJiTongTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glassPalette = if (darkTheme) DarkGlassPalette else LightGlassPalette
    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
