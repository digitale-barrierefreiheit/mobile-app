package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.graphics.toArgb
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit specification for the system bar appearance resolver (FR-07,
 * AGENTS.md §4.2, §7). The icon color must contrast with the resolved
 * variant and the background must match the variant's surface.
 */
class SystemBarAppearanceTest {

    @Test
    fun should_request_light_icons_and_the_dark_surface_for_dark_settings() {
        val values = systemBarAppearance(
            appearanceSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark),
            systemDarkTheme = false,
        )
        assertFalse(values.isAppearanceLightStatusBars)
        assertFalse(values.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceDark.toArgb(), values.backgroundArgb)
    }

    @Test
    fun should_request_dark_icons_and_the_light_surface_for_light_settings() {
        val values = systemBarAppearance(
            appearanceSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.Light),
            systemDarkTheme = true,
        )
        assertTrue(values.isAppearanceLightStatusBars)
        assertTrue(values.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceLight.toArgb(), values.backgroundArgb)
    }

    @Test
    fun should_follow_the_system_for_the_system_default_color_scheme() {
        val darkValues = systemBarAppearance(
            appearanceSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.SystemDefault),
            systemDarkTheme = true,
        )
        val lightValues = systemBarAppearance(
            appearanceSettings = AppearanceSettings(colorSchemeMode = ColorSchemeMode.SystemDefault),
            systemDarkTheme = false,
        )
        assertFalse(darkValues.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceDark.toArgb(), darkValues.backgroundArgb)
        assertTrue(lightValues.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceLight.toArgb(), lightValues.backgroundArgb)
    }

    @Test
    fun should_request_pure_black_background_for_the_high_contrast_dark_variant() {
        val values = systemBarAppearance(
            appearanceSettings = AppearanceSettings(
                colorSchemeMode = ColorSchemeMode.Dark,
                visualStyle = VisualStyle.HighContrast,
            ),
            systemDarkTheme = false,
        )
        assertEquals(BrandColorPalette.surfaceBlack.toArgb(), values.backgroundArgb)
        assertFalse(values.isAppearanceLightNavigationBars)
    }
}
