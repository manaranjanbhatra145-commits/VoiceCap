package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class VoiceCapGlassColors(
    val isDark: Boolean,
    val canvasBg: Color,
    val canvasBgSecondary: Color,
    val orbViolet: Color,
    val orbCyan: Color,
    val orbYellow: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassSelectedSurface: Color,
    val glassNavSurface: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val glassChipSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentViolet: Color,
    val accentCyan: Color,
    val accentHighlight: Color,
    val badgeBg: Color,
    val divider: Color
)

val DarkGlassColors = VoiceCapGlassColors(
    isDark = true,
    canvasBg = Color(0xFF070A10),
    canvasBgSecondary = Color(0xFF0D1320),
    orbViolet = Color(0x4D8B5CF6),
    orbCyan = Color(0x3D06B6D4),
    orbYellow = Color(0x1FFFE600),
    glassSurface = Color(0x99131926),
    glassSurfaceElevated = Color(0xBF1E2638),
    glassSelectedSurface = Color(0xCC281B4B),
    glassNavSurface = Color(0xCC0E1420),
    glassBorderTop = Color(0x33FFFFFF),
    glassBorderBottom = Color(0x2606B6D4),
    glassChipSurface = Color(0x8C1E2638),
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
    accentViolet = ElectricViolet,
    accentCyan = NeonCyan,
    accentHighlight = ViralYellow,
    badgeBg = Color(0xB32E1C4D),
    divider = Color(0x332E384D)
)

val LightGlassColors = VoiceCapGlassColors(
    isDark = false,
    canvasBg = Color(0xFFEAF0FF),
    canvasBgSecondary = Color(0xFFF6F8FE),
    orbViolet = Color(0x388B5CF6),
    orbCyan = Color(0x3306B6D4),
    orbYellow = Color(0x24F59E0B),
    glassSurface = Color(0xB8FFFFFF),
    glassSurfaceElevated = Color(0xD9FFFFFF),
    glassSelectedSurface = Color(0xE0EDE9FE),
    glassNavSurface = Color(0xD9FFFFFF),
    glassBorderTop = Color(0xF2FFFFFF),
    glassBorderBottom = Color(0x267C3AED),
    glassChipSurface = Color(0xB3F1F5F9),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    accentViolet = LightAccentViolet,
    accentCyan = LightAccentCyan,
    accentHighlight = LightAccentGold,
    badgeBg = Color(0xCCF3E8FF),
    divider = Color(0x33CBD5E1)
)

val LocalVoiceCapGlassColors = staticCompositionLocalOf { DarkGlassColors }

object VoiceCapTheme {
    val colors: VoiceCapGlassColors
        @Composable
        get() = LocalVoiceCapGlassColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccentViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = LightAccentCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF083344),
    tertiary = LightAccentGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val glassColors = if (darkTheme) DarkGlassColors else LightGlassColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalVoiceCapGlassColors provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
