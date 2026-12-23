package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.roundToIntRect
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.digitale_barrierefreiheit.mobile.app.testsupport.MainScreenScenario
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import org.digitale_barrierefreiheit.mobile.app.testsupport.textLayout
import org.digitale_barrierefreiheit.mobile.app.testsupport.tornWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Accessibility specification of the main screen at the largest text that
 * a person can choose: 200 % on the device and „Extra groß“ in the app
 * (FR-04, FR-05, FR-07, AGENTS.md §7.2).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class LargestTextTest {

    /** Hosts the main screen. */
    private val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** Sets the text size of the device before the activity starts. */
    @get:Rule
    val rules: RuleChain =
        RuleChain.outerRule(DeviceFontScale(DeviceFontScale.LARGEST)).around(composeRule)

    /** The main screen with a news item that has long words and a long link. */
    private val scenario = MainScreenScenario(
        newsArticles = listOf(
            sampleNewsArticle(
                title = "Barrierefreiheitsstärkungsgesetz",
                body = "Das Barrierefreiheitsstärkungsgesetz gilt für viele Internetseiten.",
                originalArticleUrl = "https://www.digitale-barrierefreiheit.org/kb",
            ),
        ),
    )

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_keep_the_chosen_text_size_in_view() {
        showSettingsWithLargestText()
        val chosenOption = composeRule.onNodeWithText("Extra groß")
        chosenOption.assertIsDisplayed()
        assertEquals(chosenOption.getUnclippedBoundsInRoot(), chosenOption.getBoundsInRoot())
    }

    @Test
    fun should_enlarge_the_title_of_the_screen_evenly_with_every_text_size() {
        showSettings()
        val heightOnTheDevice = heightOfTitle()
        listOf("Extra groß" to 1.45f, "Sehr groß" to 1.30f, "Groß" to 1.15f).forEach { (textSize, factor) ->
            chooseTextSize(textSize)
            assertEquals(textSize, heightOnTheDevice * factor, heightOfTitle(), 1.5f)
        }
    }

    @Test
    fun should_show_the_names_of_the_sections_on_one_line() {
        showSettingsWithLargestText()
        listOf("Nachrichten", "Einstellungen").forEach { name ->
            val label = composeRule.onNode(
                hasText(name) and hasAnyAncestor(isSelectable()),
                useUnmergedTree = true,
            ).textLayout()
            assertEquals("$name must stay on one line", 1, label.lineCount)
            assertFalse("$name must not be cut off", label.hasVisualOverflow)
        }
    }

    @Test
    fun should_show_the_whole_label_of_a_button_with_several_lines() {
        showSettingsWithLargestText()
        val hasLinkLabel = hasText("Verein und Rechtliches", substring = true)
        val button = composeRule.onNode(hasLinkLabel).performScrollTo()
        val label = composeRule.onNode(hasLinkLabel, useUnmergedTree = true)
        assertTrue("the label must need several lines", label.textLayout().lineCount > 1)
        assertEquals(setOf(BrandColorPalette.brandMagentaDeep), button.colorsAtCornersOf(label))
    }

    @Test
    fun should_not_tear_words_apart_in_the_settings() {
        showSettingsWithLargestText()
        assertEquals(emptyList<String>(), composeRule.tornWords())
    }

    @Test
    fun should_not_tear_words_apart_in_the_news() {
        showSettingsWithLargestText()
        composeRule.onNode(hasText("Nachrichten") and isSelectable()).performClick()
        assertEquals(emptyList<String>(), composeRule.tornWords())
        composeRule.onNodeWithText("Barrierefreiheitsstärkungsgesetz").performClick()
        assertEquals(emptyList<String>(), composeRule.tornWords())
    }

    /**
     * The colors that this button has at the four corners of [label].
     *
     * Only the background of the button may appear there; anything else
     * means that the shape of the button cuts off the label.
     */
    private fun SemanticsNodeInteraction.colorsAtCornersOf(
        label: SemanticsNodeInteraction,
    ): Set<Color> {
        val pixels = captureToImage().toPixelMap()
        val buttonOrigin = fetchSemanticsNode().boundsInRoot.topLeft
        val labelArea = label.fetchSemanticsNode().boundsInRoot
            .translate(-buttonOrigin)
            .roundToIntRect()
            .deflate(1)
        return listOf(labelArea.topLeft, labelArea.topRight, labelArea.bottomLeft, labelArea.bottomRight)
            .map { corner -> pixels[corner.x, corner.y] }
            .toSet()
    }

    /**
     * Shows the settings on a device with the largest text and chooses the
     * largest text of the app on top.
     */
    private fun showSettingsWithLargestText() {
        showSettings()
        chooseTextSize("Extra groß")
    }

    /** Shows the settings on a device with the largest text. */
    private fun showSettings() {
        composeRule.setContent { scenario.Content() }
        composeRule.onNode(hasText("Einstellungen") and isSelectable()).performClick()
        composeRule.waitForIdle()
    }

    /** Chooses the text size of the app that is called [name]. */
    private fun chooseTextSize(name: String) {
        composeRule.onNodeWithText(name).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    /** How high a line is in the title of the settings, in pixels. */
    private fun heightOfTitle(): Float {
        val title = composeRule.onNode(hasText("Einstellungen") and isHeading()).textLayout()
        return title.getLineBottom(0) - title.getLineTop(0)
    }
}
