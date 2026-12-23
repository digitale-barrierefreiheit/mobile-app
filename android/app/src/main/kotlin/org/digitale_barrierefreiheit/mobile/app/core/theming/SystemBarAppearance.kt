package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.os.Build
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowInsetsControllerCompat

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
 * Resolves the system bar appearance for [variant]: the icon color
 * contrasts with the variant and the background matches its surface.
 * Pure, so it is testable without a device.
 */
internal fun systemBarAppearance(variant: AppearanceVariant): SystemBarAppearanceValues {
    val colorScheme = resolveColorScheme(
        darkTheme = variant.darkTheme,
        highContrast = variant.highContrast,
    )
    return SystemBarAppearanceValues(
        isAppearanceLightStatusBars = !variant.darkTheme,
        isAppearanceLightNavigationBars = !variant.darkTheme,
        backgroundArgb = colorScheme.surface.toArgb(),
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
internal fun SystemBarAppearance(variant: AppearanceVariant) {
    val values = systemBarAppearance(variant)
    val window = LocalActivity.current?.window ?: return
    SideEffect {
        applySystemBarAppearance(window = window, values = values)
    }
}

/**
 * Applies [values] to the system bars of [window]: the icon color contrasts
 * with the surface, and the background of the bars matches it.
 *
 * Since Android 15, the bars have no color of their own. The system lays a
 * veil in the color of the window behind its three buttons, so the window
 * takes the color of the surface as well (D-55). Otherwise, a light strip
 * stays below a dark screen.
 */
internal fun applySystemBarAppearance(window: Window, values: SystemBarAppearanceValues) {
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    controller.isAppearanceLightStatusBars = values.isAppearanceLightStatusBars
    controller.isAppearanceLightNavigationBars = values.isAppearanceLightNavigationBars
    window.setBackgroundDrawable(values.backgroundArgb.toDrawable())
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        window.statusBarColor = values.backgroundArgb
        window.navigationBarColor = values.backgroundArgb
    }
}
