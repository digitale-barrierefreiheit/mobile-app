package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification of the choice between the four theme variants (FR-05,
 * FR-07, AGENTS.md §4.2).
 */
class AppearanceVariantTest {

    @Test
    fun `should follow the device for the system default color scheme`() {
        val settings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.SystemDefault)
        assertTrue(resolve(settings, systemDarkTheme = true).darkTheme)
        assertFalse(resolve(settings, systemDarkTheme = false).darkTheme)
    }

    @Test
    fun `should keep the chosen color scheme whatever the device uses`() {
        val lightSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light)
        val darkSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark)
        assertFalse(resolve(lightSettings, systemDarkTheme = true).darkTheme)
        assertTrue(resolve(darkSettings, systemDarkTheme = false).darkTheme)
    }

    @Test
    fun `should apply high contrast when the person has chosen it in the app`() {
        val settings = AppearanceSettings(visualStyle = VisualStyle.HighContrast)
        assertTrue(resolve(settings).highContrast)
    }

    @Test
    fun `should apply high contrast when the device asks for more contrast`() {
        val settings = AppearanceSettings(visualStyle = VisualStyle.Normal)
        assertTrue(resolve(settings, deviceWantsMoreContrast = true).highContrast)
    }

    @Test
    fun `should stay normal when nobody asks for more contrast`() {
        assertFalse(resolve(AppearanceSettings()).highContrast)
    }

    /**
     * Resolves the variant on a device that is light and has its standard
     * contrast, unless a test says otherwise.
     */
    private fun resolve(
        settings: AppearanceSettings,
        systemDarkTheme: Boolean = false,
        deviceWantsMoreContrast: Boolean = false,
    ): AppearanceVariant = AppearanceVariant.resolve(
        appearanceSettings = settings,
        systemDarkTheme = systemDarkTheme,
        deviceWantsMoreContrast = deviceWantsMoreContrast,
    )
}
