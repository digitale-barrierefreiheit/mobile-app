package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings

/**
 * Applies the brand theme for [appearanceSettings] (AGENTS.md §4.2, §4.3).
 *
 * Resolves the four variants (normal / high contrast × light / dark),
 * multiplies the app-level text factor on top of the text scaling of the
 * device and provides the resulting [BrandTheme] to [content]. This is
 * the single place where appearance settings become a theme: the root
 * screen applies it with the persisted settings (FR-05) and the
 * onboarding screen applies it with the in-memory draft (FR-02), so every
 * selection is reflected across the whole screen immediately. The system
 * status and navigation bars are aligned with the same variant (FR-07).
 */
@Composable
fun AppearanceTheme(
    appearanceSettings: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    val variant = AppearanceVariant.resolve(
        appearanceSettings = appearanceSettings,
        systemDarkTheme = isSystemInDarkTheme(),
        deviceWantsMoreContrast = deviceWantsMoreContrast(),
    )
    val deviceDensity = LocalDensity.current
    val appFontScale = TextSizeConfiguration.fontScaleFactor(appearanceSettings.textSizeLevel)
    val textDensity = Density(
        density = deviceDensity.density,
        fontScale = deviceDensity.fontScale * appFontScale,
    )
    CompositionLocalProvider(LocalDensity provides textDensity) {
        BrandTheme(darkTheme = variant.darkTheme, highContrast = variant.highContrast) {
            SystemBarAppearance(variant)
            content()
        }
    }
}
