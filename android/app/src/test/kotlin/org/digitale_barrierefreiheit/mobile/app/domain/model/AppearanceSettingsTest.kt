package org.digitale_barrierefreiheit.mobile.app.domain.model

import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode.Dark
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode.Light
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode.SystemDefault
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel.ExtraExtraLarge
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle.HighContrast
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

/**
 * Specification for the appearance settings model (FR-02, FR-05).
 */
class AppearanceSettingsTest {

    @Test
    fun `default settings preselect system defaults and normal style`() {
        val appearanceSettings = AppearanceSettings.default
        assertEquals(SystemDefault, appearanceSettings.colorSchemeMode)
        assertEquals(TextSizeLevel.SystemDefault, appearanceSettings.textSizeLevel)
        assertEquals(VisualStyle.Normal, appearanceSettings.visualStyle)
    }

    @Test
    fun `settings can be changed to dark mode and high contrast`() {
        val appearanceSettings = AppearanceSettings(
            colorSchemeMode = Dark,
            textSizeLevel = ExtraExtraLarge,
            visualStyle = HighContrast,
        )
        assertEquals(Dark, appearanceSettings.colorSchemeMode)
        assertEquals(ExtraExtraLarge, appearanceSettings.textSizeLevel)
        assertEquals(HighContrast, appearanceSettings.visualStyle)
    }

    @Test
    fun `equal values produce equal settings instances`() {
        val first = AppearanceSettings(colorSchemeMode = Light)
        val second = AppearanceSettings(colorSchemeMode = Light)
        assertEquals(first, second)
        assertNotEquals(first, AppearanceSettings(colorSchemeMode = Dark))
    }
}
