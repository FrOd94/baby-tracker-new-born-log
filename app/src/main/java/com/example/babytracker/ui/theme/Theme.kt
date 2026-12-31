package com.example.babytracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.babytracker.data.prefs.ThemeMode

private val NurseryLightColors = lightColorScheme(
    primary = SagePrimary,
    onPrimary = SageOnPrimary,
    primaryContainer = SageContainer,
    onPrimaryContainer = SageOnContainer,
    secondary = PeachSecondary,
    onSecondary = PeachOnSecondary,
    secondaryContainer = PeachContainer,
    onSecondaryContainer = PeachOnContainer,
    tertiary = LavenderTertiary,
    onTertiary = LavenderOnTertiary,
    tertiaryContainer = LavenderContainer,
    onTertiaryContainer = LavenderOnContainer,
    background = CreamBackground,
    onBackground = ForestInk,
    surface = WarmWhiteSurface,
    onSurface = ForestInk,
    surfaceVariant = SoftCreamVariant,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = WarmWhiteSurface,
    surfaceContainerLow = Color(0xFFF7F4EC),
    surfaceContainer = Color(0xFFF2EEE5),
    surfaceContainerHigh = Color(0xFFECE7DC),
    surfaceContainerHighest = Color(0xFFE5DFD2),
    outline = WarmOutlineStrong,
    outlineVariant = WarmOutline,
    error = NurseryErrorLight,
    errorContainer = NurseryErrorContainerLight,
)

private val NurseryDarkColors = darkColorScheme(
    primary = SageDarkPrimary,
    onPrimary = SageDarkOnPrimary,
    primaryContainer = SageDarkContainer,
    onPrimaryContainer = SageDarkOnContainer,
    secondary = PeachDarkSecondary,
    onSecondary = PeachDarkOnSecondary,
    secondaryContainer = PeachDarkContainer,
    onSecondaryContainer = PeachDarkOnContainer,
    tertiary = LavenderDarkTertiary,
    onTertiary = LavenderDarkOnTertiary,
    tertiaryContainer = LavenderDarkContainer,
    onTertiaryContainer = LavenderDarkOnContainer,
    background = NightBackground,
    onBackground = WarmOffWhiteInk,
    surface = NightSurface,
    onSurface = WarmOffWhiteInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = SoftMutedInk,
    surfaceContainerLowest = Color(0xFF0E1211),
    surfaceContainerLow = Color(0xFF171C1B),
    surfaceContainer = Color(0xFF1B2220),
    surfaceContainerHigh = Color(0xFF232B29),
    surfaceContainerHighest = Color(0xFF2B3432),
    outline = NightOutlineStrong,
    outlineVariant = NightOutline,
    error = NurseryErrorDark,
    errorContainer = NurseryErrorContainerDark,
)

data class NurseryExtendedColors(
    val wetTint: Color,
    val wetContainer: Color,
    val dirtyTint: Color,
    val dirtyContainer: Color,
    val bothTint: Color,
    val bothContainer: Color,
    val isDark: Boolean,
)

val LocalNurseryColors = staticCompositionLocalOf {
    NurseryExtendedColors(
        wetTint = WetTintLight,
        wetContainer = WetBgLight,
        dirtyTint = DirtyTintLight,
        dirtyContainer = DirtyBgLight,
        bothTint = BothTintLight,
        bothContainer = BothBgLight,
        isDark = false,
    )
}

/**
 * Warm, calm nursery Material 3 theme with low-glare night mode.
 * Intentionally consistent across all Android versions and OEMs (8.0–16+).
 */
@Composable
fun BabyTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) NurseryDarkColors else NurseryLightColors
    val extendedColors = if (isDark) {
        NurseryExtendedColors(
            wetTint = WetTintDark,
            wetContainer = WetBgDark,
            dirtyTint = DirtyTintDark,
            dirtyContainer = DirtyBgDark,
            bothTint = BothTintDark,
            bothContainer = BothBgDark,
            isDark = true,
        )
    } else {
        NurseryExtendedColors(
            wetTint = WetTintLight,
            wetContainer = WetBgLight,
            dirtyTint = DirtyTintLight,
            dirtyContainer = DirtyBgLight,
            bothTint = BothTintLight,
            bothContainer = BothBgLight,
            isDark = false,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalNurseryColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NurseryTypography,
            content = content,
        )
    }
}
