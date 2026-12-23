package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.os.Build
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.annotation.ColorInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowInsetsControllerCompat
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * Aligns the system status and navigation bars with the look of the app
 * (AGENTS.md §4.2, §7).
 *
 * The activity has a static light Android theme, because the colors of the
 * app are a setting of the person that is only known in the composition.
 * Without this, the system bars would stay light while the app is dark,
 * and the buttons of the navigation bar would be invisible.
 *
 * @param darkMode whether the app shows its dark colors.
 */
@Composable
internal fun SystemBarAppearance(darkMode: Boolean) {
    val backgroundColor = DbfTheme.colors.background.toArgb()
    val window = LocalActivity.current?.window ?: return
    SideEffect { window.alignSystemBars(darkMode = darkMode, backgroundColor = backgroundColor) }
}

/**
 * Gives the system bars of this window the [backgroundColor] of the screen
 * and symbols that contrast with it.
 *
 * Since Android 15, the bar with the three buttons of the system has the
 * color of the window, so the window takes the color of the screen as well
 * (D-55). Otherwise, a light strip stays below a dark screen.
 */
private fun Window.alignSystemBars(darkMode: Boolean, @ColorInt backgroundColor: Int) {
    val controller = WindowInsetsControllerCompat(this, decorView)
    controller.isAppearanceLightStatusBars = !darkMode
    controller.isAppearanceLightNavigationBars = !darkMode
    setBackgroundDrawable(backgroundColor.toDrawable())
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        statusBarColor = backgroundColor
        navigationBarColor = backgroundColor
    }
}
