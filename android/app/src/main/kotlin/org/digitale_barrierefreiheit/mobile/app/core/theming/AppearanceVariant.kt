package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle

/**
 * One of the four theme variants of the app (AGENTS.md §4.2).
 *
 * [darkTheme] tells light from dark, [highContrast] tells the flat
 * high-contrast variant from the normal one.
 */
internal data class AppearanceVariant(
    val darkTheme: Boolean,
    val highContrast: Boolean,
) {

    companion object {

        /**
         * Resolves the variant from what the person has set in the app and
         * on the device (FR-05, FR-07).
         *
         * More contrast applies when either of both asks for it, so the
         * app never takes away contrast that the device asks for.
         */
        fun resolve(
            appearanceSettings: AppearanceSettings,
            systemDarkTheme: Boolean,
            deviceWantsMoreContrast: Boolean,
        ): AppearanceVariant = AppearanceVariant(
            darkTheme = resolvedDarkTheme(appearanceSettings.colorSchemeMode, systemDarkTheme),
            highContrast = deviceWantsMoreContrast ||
                appearanceSettings.visualStyle == VisualStyle.HighContrast,
        )

        /**
         * Resolves dark or light from [colorSchemeMode], following the
         * device for [ColorSchemeMode.SystemDefault].
         */
        private fun resolvedDarkTheme(
            colorSchemeMode: ColorSchemeMode,
            systemDarkTheme: Boolean,
        ): Boolean =
            when (colorSchemeMode) {
                ColorSchemeMode.SystemDefault -> systemDarkTheme
                ColorSchemeMode.Light -> false
                ColorSchemeMode.Dark -> true
            }
    }
}
