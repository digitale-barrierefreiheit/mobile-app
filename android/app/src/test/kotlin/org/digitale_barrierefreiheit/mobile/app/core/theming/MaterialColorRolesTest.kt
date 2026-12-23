package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.graphics.Color
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification of the color roles of Material (AGENTS.md §2.2, §4.1):
 * no color from outside the palette appears anywhere in the app.
 *
 * Material fills every role that a theme leaves out with its own lavender
 * tones. The test therefore reads all roles of the installed version of
 * Material, so a role that a later version adds cannot stay unnoticed.
 */
class MaterialColorRolesTest {

    @Test
    fun `should fill every color role of every variant from the palette`() {
        val paletteColors = colorsOf(BrandColorPalette).values.toSet()
        val foreignRoles = everyVariant.flatMap { (darkTheme, highContrast) ->
            colorsOf(resolveColorScheme(darkTheme = darkTheme, highContrast = highContrast))
                .filterValues { it !in paletteColors }
                .map { (role, color) -> "$role is $color (dark: $darkTheme, contrast: $highContrast)" }
        }
        assertEquals(emptyList<String>(), foreignRoles)
    }

    @Test
    fun `should read all roles that Material has`() {
        val colorScheme = resolveColorScheme(darkTheme = false, highContrast = false)
        assertTrue(colorsOf(colorScheme).size >= 45, "the test must not overlook roles")
    }

    /**
     * Light and dark, each without and with high contrast.
     */
    private val everyVariant = listOf(
        AppearanceVariant(darkTheme = false, highContrast = false),
        AppearanceVariant(darkTheme = true, highContrast = false),
        AppearanceVariant(darkTheme = false, highContrast = true),
        AppearanceVariant(darkTheme = true, highContrast = true),
    )

    /**
     * All public colors of [holder] with their names.
     *
     * Compose stores a color as a number and marks the functions that
     * deliver such a number with [COLOR_GETTER_ENDING].
     */
    private fun colorsOf(holder: Any): Map<String, Color> =
        holder.javaClass.methods
            .filter { it.name.startsWith("get") && it.name.endsWith(COLOR_GETTER_ENDING) }
            .associate { getter ->
                val name = getter.name.removePrefix("get").removeSuffix(COLOR_GETTER_ENDING)
                name to Color((getter.invoke(holder) as Long).toULong())
            }

    private companion object {

        /** The end of the name of every function that delivers a color. */
        const val COLOR_GETTER_ENDING = "-0d7_KjU"
    }
}
