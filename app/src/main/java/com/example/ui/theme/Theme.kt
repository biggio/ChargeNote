package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.model.AccentTheme
import com.example.data.model.AppThemeConfig
import com.example.data.model.ThemeMode

data class ExtendedColors(
    val cardBackground: Color,
    val cardBorder: Color,
    val subCardBackground: Color,
    val heroBackground: Color,
    val heroText: Color,
    val heroSubCardBg: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val dcColor: Color,
    val acColor: Color,
    val costOrange: Color,
    val rangeCyan: Color
)

val LocalExtendedColors = compositionLocalOf {
    ExtendedColors(
        cardBackground = BlueLightPalette.surfaceContainerLow,
        cardBorder = BlueLightPalette.outlineVariant,
        subCardBackground = BlueLightPalette.surfaceContainer,
        heroBackground = BlueLightPalette.primaryContainer,
        heroText = BlueLightPalette.onPrimaryContainer,
        heroSubCardBg = Color.White.copy(alpha = 0.55f),
        accentPrimary = BlueLightPalette.primary,
        accentSecondary = BlueLightPalette.secondary,
        textPrimary = BlueLightPalette.onSurface,
        textSecondary = BlueLightPalette.onSurfaceVariant,
        textMuted = BlueLightPalette.onSurfaceVariant.copy(alpha = 0.72f),
        dcColor = BlueLightPalette.primary,
        acColor = ChargeACColor,
        costOrange = CostOrange,
        rangeCyan = BlueLightPalette.primary
    )
}

private fun M3TonalPalette.toLightColorScheme(): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = surface,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceContainerHigh,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    outline = outline,
    outlineVariant = outlineVariant
)

private fun M3TonalPalette.toDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = surface,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceContainerHigh,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    outline = outline,
    outlineVariant = outlineVariant
)

@Composable
fun EVAppTheme(
    themeConfig: AppThemeConfig = AppThemeConfig(),
    content: @Composable () -> Unit
) {
    val isDark = when (themeConfig.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && themeConfig.useDynamicColor) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val palette = when (themeConfig.accentTheme) {
            AccentTheme.GEOMETRIC_TEAL -> if (isDark) TealDarkPalette else TealLightPalette
            AccentTheme.TECH_BLUE -> if (isDark) BlueDarkPalette else BlueLightPalette
            AccentTheme.ECO_MINT -> if (isDark) MintDarkPalette else MintLightPalette
            AccentTheme.AMBER_SUNSET -> if (isDark) AmberDarkPalette else AmberLightPalette
            AccentTheme.NEON_VIOLET -> if (isDark) VioletDarkPalette else VioletLightPalette
            AccentTheme.GRAPHITE_DARK -> if (isDark) GraphiteDarkPalette else GraphiteLightPalette
        }
        if (isDark) palette.toDarkColorScheme() else palette.toLightColorScheme()
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val extendedColors = ExtendedColors(
        cardBackground = colorScheme.surfaceContainerLow,
        cardBorder = colorScheme.outlineVariant,
        subCardBackground = colorScheme.surfaceContainer,
        heroBackground = colorScheme.primaryContainer,
        heroText = colorScheme.onPrimaryContainer,
        heroSubCardBg = colorScheme.surface.copy(alpha = if (isDark) 0.16f else 0.55f),
        accentPrimary = colorScheme.primary,
        accentSecondary = if (isDark) colorScheme.primary else colorScheme.secondary,
        textPrimary = colorScheme.onSurface,
        textSecondary = colorScheme.onSurfaceVariant,
        textMuted = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        dcColor = colorScheme.primary,
        acColor = if (isDark) ChargeACColorDark else ChargeACColor,
        costOrange = if (isDark) CostOrangeDark else CostOrange,
        rangeCyan = colorScheme.primary
    )

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
