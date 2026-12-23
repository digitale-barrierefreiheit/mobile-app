package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.digitale_barrierefreiheit.design.DbfTokens
import org.digitale_barrierefreiheit.mobile.app.testsupport.AppLook
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.contrastRatio
import org.digitale_barrierefreiheit.mobile.app.testsupport.everyLook
import org.digitale_barrierefreiheit.mobile.app.testsupport.looksFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Contrast specification of the screens in light and dark, each with the
 * usual colors and with more contrast (FR-07, AGENTS.md §4.1 contrast
 * gate, §4.2).
 *
 * The InCL library checks its colors by itself. This specification checks
 * the pairs that really meet on the screens of the app, so the app cannot
 * use a good color in the wrong place, and a new version of the library
 * cannot weaken a screen unnoticed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class ScreenContrastTest {

    /** Hosts the theme. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Test
    fun should_show_every_text_with_the_contrast_of_the_design_system() {
        assertEquals(emptyList<String>(), weakPairs(minimum = 7.0) { texts() })
    }

    @Test
    fun should_make_every_component_visible_against_its_background() {
        assertEquals(emptyList<String>(), weakPairs(minimum = 3.0) { components() })
    }

    @Test
    fun should_make_the_focus_ring_visible_on_everything_that_it_surrounds() {
        assertEquals(emptyList<String>(), weakPairs(minimum = 3.0) { focusRings() })
    }

    @Test
    fun should_strengthen_every_text_for_people_who_want_more_contrast() {
        val (light, lightWithMore, dark, darkWithMore) = composeRule.looksFor(everyLook)
        listOf(light to lightWithMore, dark to darkWithMore).forEach { (usual, stronger) ->
            assertTrue(!usual.hasMoreContrast && stronger.hasMoreContrast)
            usual.texts().zip(stronger.texts()).forEach { (before, after) ->
                assertTrue("${after.name} in $stronger", after.contrast >= before.contrast)
            }
        }
    }

    @Test
    fun should_take_every_color_role_of_material_from_the_design_system() {
        val foreignRoles = composeRule.looksFor(everyLook).flatMap { look ->
            val ownColors = colorsOf(look.colors).values + colorsOf(DbfTokens.Colors).values
            colorsOf(look.materialColors)
                .also { roles -> assertTrue("the test must not overlook roles", roles.size >= 45) }
                .filterValues { color -> color !in ownColors }
                .map { (role, color) -> "$role is $color in $look" }
        }
        assertEquals(emptyList<String>(), foreignRoles)
    }

    /**
     * Two colors that meet on a screen.
     */
    private class ColorPair(val name: String, foreground: Color, background: Color) {

        /** How much the two colors differ. */
        val contrast: Double = contrastRatio(foreground, background)
    }

    /**
     * Describes the [pairs] of all looks whose contrast is lower than
     * [minimum].
     */
    private fun weakPairs(minimum: Double, pairs: AppLook.() -> List<ColorPair>): List<String> =
        composeRule.looksFor(everyLook).flatMap { look ->
            look.pairs()
                .filter { it.contrast < minimum }
                .map { "${it.name}: ${it.contrast} in $look" }
        }

    /** The texts of the screens with the backgrounds they stand on. */
    private fun AppLook.texts(): List<ColorPair> = with(materialColors) {
        listOf(
            ColorPair("text on a screen", onBackground, background),
            ColorPair("quiet text on a screen", onSurfaceVariant, background),
            ColorPair("heading", colors.heading, background),
            ColorPair("link", colors.link, background),
            ColorPair("text button", primary, background),
            ColorPair("text on a filled button", onPrimary, primary),
            ColorPair("text on a card", onSurface, surfaceContainerHighest),
            ColorPair("quiet text on a card", onSurfaceVariant, surfaceContainerHighest),
            ColorPair("name of a section", colors.text, surfaceContainer),
        )
    }

    /** The parts without words that people have to recognize. */
    private fun AppLook.components(): List<ColorPair> = with(materialColors) {
        listOf(
            ColorPair("filled button", primary, background),
            ColorPair("mark of the open section", colors.selected, surfaceContainer),
            ColorPair("symbol of the open section", colors.onSelected, colors.selected),
            ColorPair("symbol of an option", onSurface, background),
            ColorPair("border of an option", colors.borderControl, background),
            ColorPair("progress ring", primary, background),
        )
    }

    /**
     * The focus ring on the backgrounds of the elements that it surrounds
     * (D-54). It has two lines, and one of them has to stand out.
     */
    private fun AppLook.focusRings(): List<ColorPair> =
        mapOf(
            "screen" to materialColors.background,
            "card" to materialColors.surfaceContainerHighest,
            "filled button" to materialColors.primary,
            "mark of the open section" to colors.selected,
        ).map { (name, background) ->
            val visibleLine = listOf(colors.focusInner, colors.focusOuter).maxBy { contrastRatio(it, background) }
            ColorPair("focus ring on a $name", visibleLine, background)
        }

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
