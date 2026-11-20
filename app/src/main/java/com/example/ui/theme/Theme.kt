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
    val amberFg: Color
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    backdropTop = Color(0xFFE3EEFF),
    backdropMid = Color(0xFFF1F6FF),
    backdropBottom = Color(0xFFE8F4F8),
    orbPrimary = Color(0xFF60A5FA).copy(alpha = 0.42f),
    orbSecondary = Color(0xFF38BDF8).copy(alpha = 0.34f),
    orbAccent = Color(0xFFFBBF24).copy(alpha = 0.24f),
    cardFillTop = Color.White.copy(alpha = 0.78f),
    cardFillBottom = Color(0xFFF4F9FF).copy(alpha = 0.56f),
    dockFillTop = Color.White.copy(alpha = 0.86f),
    dockFillBottom = Color(0xFFEFF6FF).copy(alpha = 0.72f),
    dockActivePill = Color(0xFF155EEF).copy(alpha = 0.14f),
    borderHighlight = Color.White.copy(alpha = 0.95f),
    borderMid = Color(0xFF93C5FD).copy(alpha = 0.38f),
    borderShadow = Color(0xFF155EEF).copy(alpha = 0.14f),
    topSheen = Color.White.copy(alpha = 0.85f),
    chipFill = Color.White.copy(alpha = 0.62f),
    chipSelectedFill = Color(0xFF155EEF).copy(alpha = 0.16f),
    heroStart = Color(0xFF0A2E7A).copy(alpha = 0.88f),
    heroMid = Color(0xFF155EEF).copy(alpha = 0.76f),
    heroEnd = Color(0xFF0284C7).copy(alpha = 0.72f),
    subsidyBg = Color(0xFF10B981).copy(alpha = 0.14f),
    subsidyFg = SubsidyGreen,
    deductionBg = Color(0xFFEF4444).copy(alpha = 0.13f),
    deductionFg = DeductionRed,
    hybridBg = Color(0xFF0284C7).copy(alpha = 0.14f),
    hybridFg = HybridBlue,
    amberBg = Color(0xFFF59E0B).copy(alpha = 0.16f),
    amberFg = SafetyAmber
)

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    backdropTop = Color(0xFF050B16),
    backdropMid = Color(0xFF0A1428),
    backdropBottom = Color(0xFF06111F),
    orbPrimary = Color(0xFF2563EB).copy(alpha = 0.42f),
    orbSecondary = Color(0xFF06B6D4).copy(alpha = 0.30f),
    orbAccent = Color(0xFFD97706).copy(alpha = 0.24f),
    cardFillTop = Color(0xFF1B2B48).copy(alpha = 0.62f),
    cardFillBottom = Color(0xFF0D172B).copy(alpha = 0.46f),
    dockFillTop = Color(0xFF172744).copy(alpha = 0.82f),
    dockFillBottom = Color(0xFF0C1526).copy(alpha = 0.74f),
    dockActivePill = Color(0xFF69A8FF).copy(alpha = 0.22f),
    borderHighlight = Color.White.copy(alpha = 0.30f),
    borderMid = Color(0xFF69A8FF).copy(alpha = 0.18f),
    borderShadow = Color.White.copy(alpha = 0.06f),
    topSheen = Color.White.copy(alpha = 0.22f),
    chipFill = Color(0xFF1A2945).copy(alpha = 0.56f),
    chipSelectedFill = Color(0xFF69A8FF).copy(alpha = 0.24f),
    heroStart = Color(0xFF0C2459).copy(alpha = 0.88f),
    heroMid = Color(0xFF133E8F).copy(alpha = 0.78f),
    heroEnd = Color(0xFF0C4A6E).copy(alpha = 0.72f),
    subsidyBg = Color(0xFF10B981).copy(alpha = 0.18f),
    subsidyFg = DarkSubsidyGreen,
    deductionBg = Color(0xFFEF4444).copy(alpha = 0.20f),
    deductionFg = DarkDeductionRed,
    hybridBg = Color(0xFF38BDF8).copy(alpha = 0.18f),
    hybridFg = DarkHybridBlue,
    amberBg = Color(0xFFF59E0B).copy(alpha = 0.20f),
    amberFg = DarkAmberGlow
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
    onErrorContainer = Color(0xFFFEE2E2)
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
    onErrorContainer = Color(0xFF690E0E)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
