package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UI component specification for the news list and detail (FR-04, AC-04, D-21).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class NewsListScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_list_all_articles_with_title_date_and_teaser() {
        val viewModel = NewsListViewModel(
            FakeNewsRepository(
                listOf(
                    sampleNewsArticle(identifier = "one", title = "Erste Nachricht", publishedAt = "2026-02-01"),
                    sampleNewsArticle(identifier = "two", title = "Zweite Nachricht", publishedAt = "2026-01-15"),
                ),
            ),
        )
        composeRule.setContent {
            NewsListView(viewModel = viewModel, onNewsArticleSelected = { })
        }
        composeRule.onNodeWithContentDescription(
            "Erste Nachricht, 1. Februar 2026, Zum Öffnen antippen",
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            "Zweite Nachricht, 15. Januar 2026, Zum Öffnen antippen",
        ).assertIsDisplayed()
    }

    @Test
    fun should_open_the_detail_when_an_article_is_tapped() {
        val viewModel = NewsListViewModel(
            FakeNewsRepository(listOf(sampleNewsArticle(title = "Tippe mich"))),
        )
        var selectedIdentifier: String? = null
        composeRule.setContent {
            NewsListView(viewModel = viewModel) { selectedIdentifier = it.identifier }
        }
        composeRule.onNodeWithContentDescription(
            "Tippe mich, 1. Januar 2026, Zum Öffnen antippen",
        ).performClick()
        assertEquals("sample", selectedIdentifier)
    }

    @Test
    fun should_show_a_note_instead_of_a_link_for_unlinked_originals() {
        composeRule.setContent {
            NewsDetailView(newsArticle = sampleNewsArticle(), onBack = { })
        }
        composeRule.onNodeWithText("Der Originalartikel ist in dieser App nicht verlinkt.")
            .assertIsDisplayed()
    }

    @Test
    fun should_show_the_original_link_with_its_destination() {
        val article = sampleNewsArticle(originalArticleUrl = "https://www.example.org/nachricht")
        composeRule.setContent {
            NewsDetailView(newsArticle = article, onBack = { })
        }
        composeRule.onNodeWithText("Original öffnen: www.example.org").assertIsDisplayed()
    }

    @Test
    fun should_show_the_error_with_a_retry_action_when_the_load_fails() {
        val viewModel = NewsListViewModel(
            FakeNewsRepository(loadError = NewsLoadError.FeedUnreachable()),
        )
        composeRule.setContent {
            NewsListView(viewModel = viewModel, onNewsArticleSelected = { })
        }
        composeRule.onNodeWithText("Die Nachrichten konnten nicht geladen werden.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Erneut versuchen").assertIsDisplayed()
    }

    @Test
    fun should_refresh_the_content_when_the_list_is_pulled_down() {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Vorher")))
        val viewModel = NewsListViewModel(repository)
        composeRule.setContent {
            NewsListView(viewModel = viewModel, onNewsArticleSelected = { })
        }
        composeRule.waitForIdle()
        composeRule.onRoot().performTouchInput {
            swipeDown(100f, 450f, 200L)
        }
        composeRule.waitForIdle()
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun should_announce_items_with_a_complete_content_description() {
        val viewModel = NewsListViewModel(
            FakeNewsRepository(listOf(sampleNewsArticle(title = "Beschriftet"))),
        )
        composeRule.setContent {
            NewsListView(viewModel = viewModel, onNewsArticleSelected = { })
        }
        composeRule.onNode(
            hasContentDescription("Beschriftet, 1. Januar 2026, Zum Öffnen antippen"),
        ).assertIsDisplayed()
    }
}