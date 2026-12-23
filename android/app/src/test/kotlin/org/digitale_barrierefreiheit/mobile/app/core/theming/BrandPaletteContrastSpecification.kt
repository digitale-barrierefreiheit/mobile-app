package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlue
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagenta
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceBlack
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceDark
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceLight
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceVariantLight
import org.digitale_barrierefreiheit.mobile.app.testsupport.contrastRatio
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * BDD contrast specification for the brand palette (AGENTS.md §4.1
 * contrast gate).
 *
 * Every token pair used by the theme variants must meet the WCAG 2.2 AA
 * minimums: 4.5 for normal text, 3.0 for large text and components.
 */
class BrandPaletteContrastSpecification {

    @Test
    fun `light mode text pairs meet the normal text minimum`() {
        assertTrue(contrastRatio(onLightPrimary, surfaceLight) >= 4.5, "primary on light")
        assertTrue(contrastRatio(onLightSecondary, surfaceLight) >= 4.5, "secondary on light")
        assertTrue(contrastRatio(brandMagentaDeep, surfaceLight) >= 4.5, "magenta deep on light")
        assertTrue(contrastRatio(brandBlue, surfaceLight) >= 4.5, "blue on light")
    }

    @Test
    fun `button content pairs meet the normal text minimum in every variant`() {
        assertTrue(contrastRatio(surfaceLight, brandMagentaDeep) >= 4.5, "onPrimary light")
        assertTrue(contrastRatio(surfaceLight, brandMagentaDeep) >= 4.5, "onPrimary dark (D-28)")
        assertTrue(contrastRatio(surfaceLight, brandMagentaDeep) >= 4.5, "onPrimary high contrast light")
        assertTrue(contrastRatio(surfaceBlack, brandMagentaBright) >= 4.5, "onPrimary high contrast dark")
    }

    @Test
    fun `light mode secondary text meets the minimum on the variant surface`() {
        assertTrue(contrastRatio(onLightSecondary, surfaceVariantLight) >= 4.5)
        assertTrue(contrastRatio(brandMagentaDeep, surfaceVariantLight) >= 4.5)
    }

    @Test
    fun `dark mode text pairs meet the normal text minimum`() {
        assertTrue(contrastRatio(onDarkPrimary, surfaceDark) >= 4.5, "primary on dark")
        assertTrue(contrastRatio(onDarkSecondary, surfaceDark) >= 4.5, "secondary on dark")
        assertTrue(contrastRatio(brandBlueBright, surfaceDark) >= 4.5, "blue bright on dark")
        assertTrue(contrastRatio(brandMagentaBright, surfaceDark) >= 4.5, "magenta bright on dark")
    }

    @Test
    fun `brand magenta on dark meets the large text and component minimum`() {
        assertTrue(contrastRatio(brandMagenta, surfaceDark) >= 3.0, "magenta on dark (large)")
    }

    @Test
    fun `high contrast light pairs meet the enhanced minimum`() {
        assertTrue(contrastRatio(brandMagentaDeep, surfaceLight) >= 7.0)
        assertTrue(contrastRatio(brandBlueDeep, surfaceLight) >= 4.5)
    }

    @Test
    fun `high contrast dark pairs meet the enhanced minimum`() {
        assertTrue(contrastRatio(brandMagentaBright, surfaceBlack) >= 4.5)
        assertTrue(contrastRatio(surfaceLight, surfaceBlack) >= 4.5)
        assertTrue(contrastRatio(brandBlueBright, surfaceBlack) >= 4.5)
    }

    @Test
    fun `the contrast ratio of a color with itself is one`() {
        val magentaChannels = brandMagenta.rgbChannels()
        val contrast = ContrastRatioCalculator.contrastRatio(
            foregroundRed = magentaChannels.first.toDouble(),
            foregroundGreen = magentaChannels.second.toDouble(),
            foregroundBlue = magentaChannels.third.toDouble(),
            backgroundRed = magentaChannels.first.toDouble(),
            backgroundGreen = magentaChannels.second.toDouble(),
            backgroundBlue = magentaChannels.third.toDouble(),
        )
        assertTrue(Math.abs(contrast - 1.0) < 0.001)
    }

    @Test
    fun `black on white has the maximal contrast of twenty one`() {
        val contrast = ContrastRatioCalculator.contrastRatio(
            foregroundRed = 0.0, foregroundGreen = 0.0, foregroundBlue = 0.0,
            backgroundRed = 255.0, backgroundGreen = 255.0, backgroundBlue = 255.0,
        )
        assertTrue(Math.abs(contrast - 21.0) < 0.1)
    }
}
