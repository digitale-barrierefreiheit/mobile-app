package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.digitale_barrierefreiheit.mobile.app.testsupport.MainScreenScenario
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.dividedWords
import org.digitale_barrierefreiheit.mobile.app.testsupport.needlesslyDividedWords
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import org.digitale_barrierefreiheit.mobile.app.testsupport.tornWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Accessibility specification of long German words on a phone (AGENTS.md
 * §7.2, D-59): a word that is longer than its line goes on in the next one
 * after a hyphen, and every other word stays whole.
 *
 * The device speaks English, because German words also need German rules
 * there (D-52).
 *
 * @param fontScale the text size of the device.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "en-rUS-w360dp-h640dp")
class LongWordsTest(fontScale: Float) {

    /** Hosts the main screen. */
    private val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** Sets the text size of the device before the activity starts. */
    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(DeviceFontScale(fontScale)).around(composeRule)

    /** The main screen with news about a law whose name is longer than a line of a card. */
    private val scenario = MainScreenScenario(
        newsArticles = listOf(
            sampleNewsArticle(
                title = "Neue Regeln",
                body = "Der Text des Behindertengleichstellungsgesetzes ändert sich. " +
                    "Was das für Internetseiten und Veröffentlichungen bedeutet, erklären wir hier.",
            ),
        ),
    )

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        composeRule.setContent { scenario.Content() }
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_show_with_a_hyphen_that_a_long_word_goes_on() {
        val longWord = composeRule.dividedWords().first()
        assertTrue("$longWord", longWord.hasHyphen && longWord.toString().startsWith("Behinderten"))
        assertEquals(emptyList<String>(), composeRule.tornWords())
    }

    @Test
    fun should_leave_every_word_whole_that_fits_on_a_line_of_the_news() {
        assertEquals(emptyList<String>(), composeRule.needlesslyDividedWords())
        composeRule.onNodeWithText("Neue Regeln").performClick()
        assertEquals(emptyList<String>(), composeRule.needlesslyDividedWords())
    }

    @Test
    fun should_leave_every_word_whole_that_fits_on_a_line_of_the_settings() {
        composeRule.onNode(hasText("Einstellungen") and isSelectable()).performClick()
        assertEquals(emptyList<String>(), composeRule.needlesslyDividedWords())
        assertEquals(emptyList<String>(), composeRule.tornWords())
    }

    companion object {

        /** The usual text of the device, a larger one and the largest one. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun fontScales(): List<Float> = listOf(1.0f, 1.3f, DeviceFontScale.LARGEST)
    }
}
