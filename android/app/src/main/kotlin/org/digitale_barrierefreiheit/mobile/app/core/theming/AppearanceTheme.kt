package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * Shows [content] in the look of the design system, as the person has set
 * it in [appearanceSettings] (AGENTS.md §4.1–§4.3, D-58).
 *
 * The colors, the typeface and the focus ring come from the InCL library.
 * It also gives stronger colors to everybody who has asked the device for
 * more contrast, whatever is set in the app.
 *
 * This is the single place where appearance settings become a theme: the
 * root screen applies it with the persisted settings (FR-05) and the
 * onboarding screen applies it with the in-memory draft (FR-02), so every
 * selection is reflected across the whole screen immediately. The system
 * status and navigation bars take the same look (FR-07).
 */
@Composable
fun AppearanceTheme(
    appearanceSettings: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    val darkMode = isDarkModeChosen(appearanceSettings.colorSchemeMode)
    val textDensity = textDensityFor(appearanceSettings.textSizeLevel)
    CompositionLocalProvider(LocalDensity provides textDensity) {
        DbfTheme(
            darkMode = darkMode,
            moreContrast = appearanceSettings.visualStyle == VisualStyle.HighContrast,
        ) {
            SystemBarAppearance(darkMode = darkMode)
            GermanTexts(content = content)
        }
    }
}

/**
 * Whether [colorSchemeMode] means dark mode, following the device for
 * [ColorSchemeMode.SystemDefault].
 */
@Composable
private fun isDarkModeChosen(colorSchemeMode: ColorSchemeMode): Boolean =
    when (colorSchemeMode) {
        ColorSchemeMode.SystemDefault -> isSystemInDarkTheme()
        ColorSchemeMode.Light -> false
        ColorSchemeMode.Dark -> true
    }

/**
 * The text size of the device, multiplied by the one that the person has
 * chosen in the app.
 */
@Composable
private fun textDensityFor(textSizeLevel: TextSizeLevel): Density {
    val deviceDensity = LocalDensity.current
    return Density(
        density = deviceDensity.density,
        fontScale = deviceDensity.fontScale * TextSizeConfiguration.fontScaleFactor(textSizeLevel),
    )
}

/**
 * Shows [content] with text styles that divide long German words well.
 */
@Composable
private fun GermanTexts(content: @Composable () -> Unit) {
    val typography = MaterialTheme.typography
    MaterialTheme(
        typography = remember(typography) { typography.forGermanTexts() },
        content = content,
    )
}
