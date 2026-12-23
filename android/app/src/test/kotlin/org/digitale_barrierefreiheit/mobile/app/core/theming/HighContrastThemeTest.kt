package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Specification for the high-contrast theme variants (AGENTS.md §4.2, FR-07).
 */
class HighContrastThemeTest {

    @Test
    fun `should select pure white backgrounds for the high contrast light variant`() {
        val colorScheme = resolveColorScheme(darkTheme = false, highContrast = true)
        assertEquals(BrandColorPalette.surfaceLight, colorScheme.background)
        assertEquals(BrandColorPalette.surfaceLight, colorScheme.surface)
    }

    @Test
    fun `should select pure black backgrounds for the high contrast dark variant`() {
        val colorScheme = resolveColorScheme(darkTheme = true, highContrast = true)
        assertEquals(BrandColorPalette.surfaceBlack, colorScheme.background)
        assertEquals(BrandColorPalette.surfaceBlack, colorScheme.surface)
    }

    @Test
    fun `should use the strongest token pairs in high contrast light`() {
        val colorScheme = resolveColorScheme(darkTheme = false, highContrast = true)
        assertEquals(BrandColorPalette.onLightPrimary, colorScheme.onBackground)
        assertEquals(BrandColorPalette.brandMagentaDeep, colorScheme.primary)
        assertEquals(BrandColorPalette.brandBlueDeep, colorScheme.secondary)
    }

    @Test
    fun `should use the brightened tokens in high contrast dark`() {
        val colorScheme = resolveColorScheme(darkTheme = true, highContrast = true)
        assertEquals(BrandColorPalette.surfaceLight, colorScheme.onBackground)
        assertEquals(BrandColorPalette.surfaceLight, colorScheme.onSurface)
        assertEquals(BrandColorPalette.brandMagentaBright, colorScheme.primary)
        assertEquals(BrandColorPalette.brandBlueBright, colorScheme.secondary)
    }

    @Test
    fun `should keep the normal variants unchanged`() {
        val normalLight = resolveColorScheme(darkTheme = false, highContrast = false)
        assertEquals(BrandColorPalette.surfaceLight, normalLight.background)
        val normalDark = resolveColorScheme(darkTheme = true, highContrast = false)
        assertEquals(BrandColorPalette.surfaceDark, normalDark.background)
        assertEquals(BrandColorPalette.brandMagentaDeep, normalDark.primaryContainer)
    }
}
