package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.digitale_barrierefreiheit.design.DbfColors
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Specification of how a news card looks (FR-04, AGENTS.md §4.1, §4.2).
 *
 * The card is drawn as on a device, because Material chooses colors for
 * the texts of a card by itself.
 *
 * @param colorSchemeMode light or dark.
 * @param colors the colors of the design system for it.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class NewsListItemTest(
    private val colorSchemeMode: ColorSchemeMode,
    private val colors: DbfColors,
) {

    /** Hosts the card. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Test
    fun should_show_title_and_teaser_in_the_color_of_running_text() {
        showCard()
        assertTrue(colors.text in colorsOf("Stammtisch in Nürnberg"))
        assertTrue(colors.text in colorsOf("Wir treffen uns im Februar."))
    }

    @Test
    fun should_show_the_date_in_a_quieter_color() {
        showCard()
        assertTrue(colors.textMuted in colorsOf("1. Februar 2026"))
    }

    @Test
    fun should_show_the_edge_of_the_card_with_a_line() {
        showCard()
        val card = composeRule.onNodeWithText("Stammtisch in Nürnberg").captureToImage().toPixelMap()
        val middle = card.height / 2
        assertEquals(colors.border, card[0, middle])
        assertEquals(colors.surfaceRaised, card[card.width / 2, 2])
    }

    /** Shows the card of one news item in the look of this test. */
    private fun showCard() {
        val newsArticle = sampleNewsArticle(
            title = "Stammtisch in Nürnberg",
            publishedAt = "2026-02-01",
            body = "Wir treffen uns im Februar.",
        )
        composeRule.setContent {
            AppearanceTheme(AppearanceSettings(colorSchemeMode = colorSchemeMode)) {
                NewsListItem(newsArticle = newsArticle, onNewsArticleSelected = { })
            }
        }
    }

    /** All colors in the picture of the text with these [words]. */
    private fun colorsOf(words: String): Set<Color> =
        composeRule.onNodeWithText(words, useUnmergedTree = true).colors()

    /** All colors in the picture of this element. */
    private fun SemanticsNodeInteraction.colors(): Set<Color> {
        val picture = captureToImage().toPixelMap()
        return (0 until picture.height)
            .flatMap { y -> (0 until picture.width).map { x -> picture[x, y] } }
            .toSet()
    }

    companion object {

        /** Light and dark with their colors. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun looks(): List<Array<Any>> = listOf(
            arrayOf(ColorSchemeMode.Light, DbfColors.Light),
            arrayOf(ColorSchemeMode.Dark, DbfColors.Dark),
        )
    }
}
