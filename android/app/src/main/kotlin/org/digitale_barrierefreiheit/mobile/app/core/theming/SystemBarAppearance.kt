package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.os.Build
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowInsetsControllerCompat
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle

/**
 * The appearance to apply to the system status and navigation bars for a
 * theme variant (AGENTS.md §4.2, §7).
 */
data class SystemBarAppearanceValues(
    val isAppearanceLightStatusBars: Boolean,
    val isAppearanceLightNavigationBars: Boolean,
    val backgroundArgb: Int,
)

/**
 * Resolves the system bar appearance for [appearanceSettings] and
 * [systemDarkTheme]: the icon color contrasts with the resolved variant and
 * the background matches the variant's surface. Pure, so it is testable
 * without a device.
 */
internal fun systemBarAppearance(
    appearanceSettings: AppearanceSettings,
    systemDarkTheme: Boolean,
): SystemBarAppearanceValues {
    val darkTheme = resolvedDarkTheme(appearanceSettings.colorSchemeMode, systemDarkTheme)
    val colorScheme = resolveColorScheme(
        darkTheme = darkTheme,
        highContrast = appearanceSettings.visualStyle == VisualStyle.HighContrast,
    )
    val isLightAppearance = !darkTheme
    val surfaceArgb = colorScheme.surface.toArgb()
    return SystemBarAppearanceValues(
        isAppearanceLightStatusBars = isLightAppearance,
        isAppearanceLightNavigationBars = isLightAppearance,
        backgroundArgb = surfaceArgb,
    )
}

/**
 * Aligns the system status and navigation bars with the active theme variant
 * (AGENTS.md §4.2, §7).
 *
 * The activity is themed with a static light Android theme because the app's
 * color scheme is a user setting resolved at the composition level. Without
 * this, the system bars keep the static light appearance even when the app
 * renders dark, so the navigation bar buttons become invisible. This
 * composable applies the appearance resolved by [systemBarAppearance] to the
 * hosting window.
 */
@Composable
internal fun SystemBarAppearance(appearanceSettings: AppearanceSettings) {
    val values = systemBarAppearance(appearanceSettings, isSystemInDarkTheme())
    val window = LocalActivity.current?.window ?: return
    SideEffect {
        applySystemBarAppearance(window = window, values = values)
    }
}

/**
 * Applies [values] to the system bars of [window]: the icon color contrasts
 * with the surface, and the bar background (on devices without forced
 * edge-to-edge, Android < 15) matches the surface.
 */
internal fun applySystemBarAppearance(window: Window, values: SystemBarAppearanceValues) {
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    controller.isAppearanceLightStatusBars = values.isAppearanceLightStatusBars
    controller.isAppearanceLightNavigationBars = values.isAppearanceLightNavigationBars
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        window.statusBarColor = values.backgroundArgb
        window.navigationBarColor = values.backgroundArgb
    }
}
