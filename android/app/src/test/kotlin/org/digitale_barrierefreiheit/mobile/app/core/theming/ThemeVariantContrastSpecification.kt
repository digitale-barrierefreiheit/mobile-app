package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import org.digitale_barrierefreiheit.mobile.app.testsupport.contrastRatio
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * BDD contrast specification of the four theme variants (FR-07,
 * AGENTS.md §4.1 contrast gate, §4.2).
 *
 * [BrandPaletteContrastSpecification] checks single colors. This
 * specification checks the pairs that really meet on the screens, so a
 * variant cannot use a good color in the wrong place.
 */
class ThemeVariantContrastSpecification {

    @Test
    fun `every text meets the minimum for normal text on its background`() {
        val weakPairs = everyVariant.flatMap { variant ->
            textPairs(colorSchemeOf(variant)).weakerThan(minimum = 4.5, variant = variant)
        }
        assertEquals(emptyList<String>(), weakPairs)
    }

    @Test
    fun `every component is visible against its background`() {
        val weakPairs = everyVariant.flatMap { variant ->
            componentPairs(variant).weakerThan(minimum = 3.0, variant = variant)
        }
        assertEquals(emptyList<String>(), weakPairs)
    }

    @Test
    fun `the focus ring is visible on everything that it surrounds`() {
        val weakPairs = everyVariant.flatMap { variant ->
            focusRingPairs(variant).weakerThan(minimum = 3.0, variant = variant)
        }
        assertEquals(emptyList<String>(), weakPairs)
    }

    @Test
    fun `text buttons and links are readable in dark mode`() {
        val darkColorScheme = resolveColorScheme(darkTheme = true, highContrast = false)
        assertEquals(BrandColorPalette.brandMagentaBright, darkColorScheme.primary)
    }

    /**
     * Two colors that meet on a screen.
     */
    private data class ColorPair(val name: String, val foreground: Color, val background: Color)

    /** Light and dark, each without and with high contrast. */
    private val everyVariant = listOf(
        AppearanceVariant(darkTheme = false, highContrast = false),
        AppearanceVariant(darkTheme = true, highContrast = false),
        AppearanceVariant(darkTheme = false, highContrast = true),
        AppearanceVariant(darkTheme = true, highContrast = true),
    )

    /** The Material roles of [variant]. */
    private fun colorSchemeOf(variant: AppearanceVariant): ColorScheme =
        resolveColorScheme(darkTheme = variant.darkTheme, highContrast = variant.highContrast)

    /** The texts of the screens with the backgrounds they stand on. */
    private fun textPairs(colors: ColorScheme): List<ColorPair> = listOf(
        ColorPair("text on a screen", colors.onBackground, colors.background),
        ColorPair("quiet text on a screen", colors.onSurfaceVariant, colors.background),
        ColorPair("text button or link", colors.primary, colors.background),
        ColorPair("text on a filled button", colors.onPrimaryContainer, colors.primaryContainer),
        ColorPair("text on a card", colors.onSurface, colors.surfaceContainerHighest),
        ColorPair("quiet text on a card", colors.onSurfaceVariant, colors.surfaceContainerHighest),
        ColorPair("name of the open section", colors.onSurface, colors.surfaceContainer),
        ColorPair("name of another section", colors.onSurfaceVariant, colors.surfaceContainer),
    )

    /** The parts without words that people have to recognize. */
    private fun componentPairs(variant: AppearanceVariant): List<ColorPair> {
        val colors = colorSchemeOf(variant)
        val borderColor = resolveBorder(variant.darkTheme, variant.highContrast)
            ?.let { (it.brush as SolidColor).value }
        return listOf(
            ColorPair("filled button", borderColor ?: colors.primaryContainer, colors.background),
            ColorPair("mark of the open section", colors.primary, colors.surfaceContainer),
            ColorPair("symbol of the open section", colors.onPrimary, colors.primary),
            ColorPair("progress ring", colors.primary, colors.background),
        )
    }

    /**
     * The focus ring on the backgrounds of the elements that it surrounds
     * (D-54). It has two lines, and one of them has to stand out.
     */
    private fun focusRingPairs(variant: AppearanceVariant): List<ColorPair> {
        val colors = colorSchemeOf(variant)
        val ring = resolveFocusRing(variant.darkTheme)
        val lines = listOf(ring.outerStrokeColor, ring.innerStrokeColor)
        return mapOf(
            "screen" to colors.background,
            "card" to colors.surfaceContainerHighest,
            "filled button" to colors.primaryContainer,
            "mark of the open section" to colors.primary,
        ).map { (name, background) ->
            ColorPair(
                name = "focus ring on a $name",
                foreground = lines.maxBy { contrastRatio(it, background) },
                background = background,
            )
        }
    }

    /**
     * Describes the pairs whose contrast is lower than [minimum].
     */
    private fun List<ColorPair>.weakerThan(
        minimum: Double,
        variant: AppearanceVariant,
    ): List<String> =
        filter { contrastRatio(it.foreground, it.background) < minimum }
            .map { "${it.name}: ${contrastRatio(it.foreground, it.background)} in $variant" }
}
