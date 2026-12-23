package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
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
        everyScale.flatMap { titleStyles(it) + runningTextStyles(it) }
            .forEach { assertEquals(LocaleList("de"), it.localeList) }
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

    /** The styles of running text at [fontScale]. */
    private fun runningTextStyles(fontScale: Float): List<TextStyle> =
        with(brandTypography(fontScale)) { listOf(bodyLarge, bodyMedium, bodySmall) }
}
