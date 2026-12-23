package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.testsupport.AssistiveTechnologyNode
import org.digitale_barrierefreiheit.mobile.app.testsupport.MainScreenScenario
import org.digitale_barrierefreiheit.mobile.app.testsupport.SimulatedScreenReader
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.asAssistiveTechnologyNode
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Accessibility specification of the news list and detail (FR-04, FR-07,
 * AC-04, AGENTS.md §7): everything a sighted person can read and press is
 * also there for TalkBack, Switch Access and Voice Access.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class NewsAccessibilityTest {

    /** Hosts the main screen. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** Runs the loading of the list; its clock only moves when a test says so. */
    private val testDispatcher = UnconfinedTestDispatcher()

    /** The news item that the tests open. */
    private val newsArticle = sampleNewsArticle(
        title = "Stammtisch in Nürnberg",
        publishedAt = "2026-02-01",
        body = "Wir treffen uns jeden ersten Mittwoch.",
    )

    /** The main screen with one news item. */
    private val scenario = MainScreenScenario(newsArticles = listOf(newsArticle))

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_open_a_news_item_when_assistive_technology_presses_it() {
        showMainScreen()
        val newsItem = newsItemNode()
        assertTrue("the service must be able to press the item", newsItem.isPressable)
        assertEquals("Öffnen", newsItem.pressLabel)
        assertTrue("the app must accept the action", newsItem.press())
        composeRule.waitForIdle()
        assertEquals(newsArticle, scenario.navigationState.uiState.value.selectedNewsArticle)
    }

    @Test
    fun should_offer_title_date_and_teaser_of_an_item_to_assistive_technology() {
        showMainScreen()
        assertEquals(
            "Stammtisch in Nürnberg, 1. Februar 2026, Wir treffen uns jeden ersten Mittwoch.",
            newsItemNode().text,
        )
    }

    @Test
    fun should_return_to_the_list_when_the_person_goes_back_from_an_article() {
        showMainScreen()
        openNewsArticle()
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
        assertFalse("the app must stay open", composeRule.activity.isFinishing)
        assertNull(scenario.navigationState.uiState.value.selectedNewsArticle)
        composeRule.onNodeWithText(newsArticle.title).assertIsDisplayed()
    }

    @Test
    fun should_offer_the_title_of_an_article_as_a_heading() {
        showMainScreen()
        openNewsArticle()
        val title = composeRule.onNodeWithText(newsArticle.title).asAssistiveTechnologyNode()
        assertTrue(title.isHeading)
    }

    @Test
    fun should_speak_the_progress_and_the_result_of_a_refresh() {
        val screenReader = SimulatedScreenReader(composeRule.activity)
        showMainScreen()
        refreshNewsList()
        assertEquals(
            listOf("Die Nachrichten werden aktualisiert.", "Die Nachrichten wurden aktualisiert."),
            screenReader.spokenMessages,
        )
    }

    @Test
    fun should_speak_that_a_refresh_has_brought_nothing_new() {
        val screenReader = SimulatedScreenReader(composeRule.activity)
        showMainScreen()
        scenario.newsRepository.loadError = NewsLoadError.FeedUnreachable()
        refreshNewsList()
        assertEquals(
            listOf(
                "Die Nachrichten werden aktualisiert.",
                "Neue Nachrichten konnten nicht geladen werden. Du siehst die zuletzt geladenen Nachrichten.",
            ),
            screenReader.spokenMessages,
        )
    }

    /** Shows the main screen with one news item. */
    private fun showMainScreen() {
        composeRule.setContent { scenario.Content() }
        composeRule.waitForIdle()
    }

    /** The news item in the list as assistive technology receives it. */
    private fun newsItemNode(): AssistiveTechnologyNode =
        composeRule.onNode(hasText(newsArticle.title) and hasClickAction()).asAssistiveTechnologyNode()

    /** Opens the news item of the list. */
    private fun openNewsArticle() {
        composeRule.onNodeWithText(newsArticle.title).performClick()
        composeRule.waitForIdle()
    }

    /** Presses „Aktualisieren“ and waits until the refresh has ended. */
    private fun refreshNewsList() {
        composeRule.onNodeWithText("Aktualisieren").performClick()
        composeRule.waitForIdle()
        testDispatcher.scheduler.advanceUntilIdle()
        composeRule.waitForIdle()
    }
}
