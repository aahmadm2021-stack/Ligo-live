package com.wooya.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LigoDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = DeepVioletContainer,
    onPrimaryContainer = ElectricVioletLight,
    secondary = NeonMagenta,
    onSecondary = Color.White,
    secondaryContainer = DeepMagentaContainer,
    onSecondaryContainer = NeonMagentaLight,
    tertiary = RoyalGold,
    onTertiary = Color(0xFF1F1600),
    tertiaryContainer = RoyalGoldContainer,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = StageObsidian,
    onBackground = TextPrimaryDark,
    surface = StageSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = StageSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = StageSurfaceHigh,
    surfaceContainerHighest = StageSurfaceBright,
    outline = StageOutline,
    error = StageRoseError,
    onError = Color.White
)

private val LigoLightColorScheme = lightColorScheme(
    primary = VioletPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = MagentaSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE2DCF5),
    outline = LightOutline,
    error = Color(0xFFE11D48),
    onError = Color.White
)

@Composable
fun LigoLiveTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LigoDarkColorScheme else LigoLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = LigoTypography,
        shapes = LigoShapes,
        content = content
    )
}
