package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.Density
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

/**
 * Specification of the type scale for German texts (AGENTS.md §4.3, §7.2).
 */
class BrandTypographyTest {

    @Test
    fun `should divide long words of titles with a hyphen at every text size`() {
        everyScale.flatMap(::titleStyles).forEach { assertEquals(Hyphens.Auto, it.hyphens) }
    }

    @Test
    fun `should not divide the words of running text as long as they fit on a line`() {
        listOf(0.85f, 1.0f, 1.5f).flatMap(::runningTextStyles)
            .forEach { assertNotEquals(Hyphens.Auto, it.hyphens) }
    }

    @Test
    fun `should divide the words of running text when the text is very large`() {
        listOf(1.8f, 2.0f, 2.9f).flatMap(::runningTextStyles)
            .forEach { assertEquals(Hyphens.Auto, it.hyphens) }
    }

    @Test
    fun `should divide words after German rules`() {
        everyScale.flatMap(::allStyles).forEach { assertEquals(LocaleList("de"), it.localeList) }
    }

    @Test
    fun `should enlarge all texts evenly when they are larger than the device allows`() {
        val largestOnDevices = sizesOnScreen(fontScale = 2.0f)
        listOf(2.9f, 2.6f, 2.3f).forEach { fontScale ->
            val expectedSizes = largestOnDevices.map { it * fontScale / 2.0f }.toFloatArray()
            assertArrayEquals(expectedSizes, sizesOnScreen(fontScale), 0.01f)
        }
    }

    @Test
    fun `should keep the lines equally far apart at every text size`() {
        val usualDistances = relativeLineHeights(fontScale = 1.0f)
        listOf(2.0f, 2.3f, 2.9f).forEach { fontScale ->
            assertArrayEquals(usualDistances, relativeLineHeights(fontScale), 0.001f)
        }
    }

    /** From the smallest to the largest text that a person can choose. */
    private val everyScale = listOf(0.72f, 1.0f, 2.0f, 2.9f)

    /** The styles of titles and of the labels of buttons at [fontScale]. */
    private fun titleStyles(fontScale: Float): List<TextStyle> = with(brandTypography(fontScale)) {
        listOf(
            displayLarge, displayMedium, displaySmall,
            headlineLarge, headlineMedium, headlineSmall,
            titleLarge, titleMedium, titleSmall,
            labelLarge, labelMedium, labelSmall,
        )
    }

    /** How large the texts of all styles are on a screen with [fontScale], in dp. */
    private fun sizesOnScreen(fontScale: Float): FloatArray =
        with(Density(density = 1.0f, fontScale = fontScale)) {
            allStyles(fontScale).map { style -> style.fontSize.toDp().value }.toFloatArray()
        }

    /** The line heights of all styles at [fontScale], as multiples of the font size. */
    private fun relativeLineHeights(fontScale: Float): FloatArray =
        allStyles(fontScale)
            .map { style -> style.lineHeight.value / style.fontSize.value }
            .toFloatArray()

    /** All text styles at [fontScale]. */
    private fun allStyles(fontScale: Float): List<TextStyle> =
        titleStyles(fontScale) + runningTextStyles(fontScale)

    /** The styles of running text at [fontScale]. */
    private fun runningTextStyles(fontScale: Float): List<TextStyle> =
        with(brandTypography(fontScale)) { listOf(bodyLarge, bodyMedium, bodySmall) }
}
