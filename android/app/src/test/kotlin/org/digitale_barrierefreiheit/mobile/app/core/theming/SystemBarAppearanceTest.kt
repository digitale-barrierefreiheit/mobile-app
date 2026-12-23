package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit specification for the system bar appearance resolver (FR-07,
 * AGENTS.md §4.2, §7). The icon color must contrast with the variant and
 * the background must match the variant's surface.
 */
class SystemBarAppearanceTest {

    @Test
    fun should_request_light_icons_and_the_dark_surface_for_the_dark_variant() {
        val values = systemBarAppearance(AppearanceVariant(darkTheme = true, highContrast = false))
        assertFalse(values.isAppearanceLightStatusBars)
        assertFalse(values.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceDark.toArgb(), values.backgroundArgb)
    }

    @Test
    fun should_request_dark_icons_and_the_light_surface_for_the_light_variant() {
        val values = systemBarAppearance(AppearanceVariant(darkTheme = false, highContrast = false))
        assertTrue(values.isAppearanceLightStatusBars)
        assertTrue(values.isAppearanceLightNavigationBars)
        assertEquals(BrandColorPalette.surfaceLight.toArgb(), values.backgroundArgb)
    }

    @Test
    fun should_request_pure_black_background_for_the_high_contrast_dark_variant() {
        val values = systemBarAppearance(AppearanceVariant(darkTheme = true, highContrast = true))
        assertEquals(BrandColorPalette.surfaceBlack.toArgb(), values.backgroundArgb)
        assertFalse(values.isAppearanceLightNavigationBars)
    }
}
