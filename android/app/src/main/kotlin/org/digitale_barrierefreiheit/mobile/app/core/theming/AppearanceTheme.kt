package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle

/**
 * Applies the brand theme for [appearanceSettings] (AGENTS.md §4.2, §4.3).
 *
 * Resolves the four variants (normal / high contrast × light / dark),
 * multiplies the app-level text factor on top of the system font scale
 * and provides the resulting [BrandTheme] to [content]. This is the
 * single place where appearance settings become a theme: the root screen
 * applies it with the persisted settings (FR-05) and the onboarding
 * screen applies it with the in-memory draft (FR-02), so every selection
 * is reflected across the whole screen immediately. The system status and
 * navigation bars are aligned with the same variant (FR-07).
 */
@Composable
fun AppearanceTheme(
    appearanceSettings: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    val currentDensity = LocalDensity.current
    val appFontScale = TextSizeConfiguration.fontScaleFactor(appearanceSettings.textSizeLevel)
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale * appFontScale,
        ),
    ) {
        BrandTheme(
            darkTheme = resolvedDarkTheme(
                colorSchemeMode = appearanceSettings.colorSchemeMode,
                systemDarkTheme = isSystemInDarkTheme(),
            ),
            highContrast = appearanceSettings.visualStyle == VisualStyle.HighContrast,
        ) {
            SystemBarAppearance(appearanceSettings)
            content()
        }
    }
}

/**
 * Resolves the effective dark theme from [colorSchemeMode], following the
 * system for [ColorSchemeMode.SystemDefault].
 */
internal fun resolvedDarkTheme(
    colorSchemeMode: ColorSchemeMode,
    systemDarkTheme: Boolean,
): Boolean =
    when (colorSchemeMode) {
        ColorSchemeMode.SystemDefault -> systemDarkTheme
        ColorSchemeMode.Light -> false
        ColorSchemeMode.Dark -> true
    }