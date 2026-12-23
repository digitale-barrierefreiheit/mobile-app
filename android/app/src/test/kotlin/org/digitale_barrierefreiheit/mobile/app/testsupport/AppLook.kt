package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.digitale_barrierefreiheit.design.DbfColors
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * The colors in which the screens appear with some appearance settings
 * (FR-05, AGENTS.md §4.1, §4.2).
 *
 * @property settings what the person has chosen.
 * @property colors the color roles of the design system.
 * @property materialColors the same colors in the roles of Material.
 * @property hasMoreContrast whether the colors are the stronger ones.
 */
class AppLook(
    val settings: AppearanceSettings,
    val colors: DbfColors,
    val materialColors: ColorScheme,
    val hasMoreContrast: Boolean,
) {

    /** Names the look in the messages of a test. */
    override fun toString(): String = "${settings.colorSchemeMode}, ${settings.visualStyle}"
}

/** Light and dark, each with the usual colors and with more contrast. */
val everyLook: List<AppearanceSettings> =
    listOf(ColorSchemeMode.Light, ColorSchemeMode.Dark).flatMap { colorSchemeMode ->
        VisualStyle.entries.map { visualStyle ->
            AppearanceSettings(colorSchemeMode = colorSchemeMode, visualStyle = visualStyle)
        }
    }

/** Shows the theme of the app with each of [settings] and returns what the screens take from it. */
fun ComposeContentTestRule.looksFor(settings: List<AppearanceSettings>): List<AppLook> {
    val looks = mutableMapOf<AppearanceSettings, AppLook>()
    setContent {
        settings.forEach { chosen ->
            AppearanceTheme(appearanceSettings = chosen) {
                val look = AppLook(
                    settings = chosen,
                    colors = DbfTheme.colors,
                    materialColors = MaterialTheme.colorScheme,
                    hasMoreContrast = DbfTheme.hasMoreContrast,
                )
                SideEffect { looks[chosen] = look }
            }
        }
    }
    waitForIdle()
    return settings.map { looks.getValue(it) }
}
