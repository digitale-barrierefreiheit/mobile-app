package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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

    /** Runs the loading of the list; its clock only moves when a test says so. */
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_list_all_articles_with_title_date_and_teaser() {
        showNewsList(
            FakeNewsRepository(
                listOf(
                    sampleNewsArticle(identifier = "one", title = "Erste Nachricht", publishedAt = "2026-02-01"),
                    sampleNewsArticle(identifier = "two", title = "Zweite Nachricht", publishedAt = "2026-01-15"),
                ),
            ),
        )
        composeRule.onNode(
            hasText("Erste Nachricht") and hasText("1. Februar 2026") and hasText("Beispiel-Text."),
        ).assertIsDisplayed()
        composeRule.onNode(
            hasText("Zweite Nachricht") and hasText("15. Januar 2026") and hasText("Beispiel-Text."),
        ).assertIsDisplayed()
    }

    @Test
    fun should_open_the_detail_when_an_article_is_tapped() {
        var selectedIdentifier: String? = null
        showNewsList(FakeNewsRepository(listOf(sampleNewsArticle(title = "Tippe mich")))) {
            selectedIdentifier = it
        }
        composeRule.onNodeWithText("Tippe mich").performClick()
        assertEquals("sample", selectedIdentifier)
    }

    @Test
    fun should_show_a_note_instead_of_a_link_for_unlinked_originals() {
        showNewsDetail(originalArticleUrl = null)
        composeRule.onNodeWithText("Der Originalartikel ist in dieser App nicht verlinkt.")
            .assertIsDisplayed()
    }

    @Test
    fun should_only_offer_originals_that_are_websites() {
        showNewsDetail(originalArticleUrl = "tel:+49911123456")
        composeRule.onNodeWithText("Original öffnen", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Der Originalartikel ist in dieser App nicht verlinkt.")
            .assertIsDisplayed()
    }

    @Test
    fun should_open_the_original_and_name_its_destination() {
        val openedAddresses = mutableListOf<String>()
        showNewsDetail(originalArticleUrl = "https://www.example.org/nachricht") {
            openedAddresses += it
            true
        }
        composeRule.onNodeWithText("Original öffnen: www.example.org").performClick()
        assertEquals(listOf("https://www.example.org/nachricht"), openedAddresses)
    }

    @Test
    fun should_show_the_address_when_the_original_cannot_be_opened() {
        showNewsDetail(originalArticleUrl = "https://www.example.org/nachricht") { false }
        composeRule.onNodeWithText("Original öffnen: www.example.org").performClick()
        composeRule.onNodeWithText(
            "Der Link konnte nicht geöffnet werden. Sie können die Adresse selbst " +
                "in einen Browser eingeben: https://www.example.org/nachricht",
        ).assertIsDisplayed()
    }

    @Test
    fun should_load_the_content_again_after_a_failure() {
        val repository = FakeNewsRepository(loadError = NewsLoadError.FeedUnreachable())
        showNewsList(repository)
        composeRule.onNodeWithText("Die Nachrichten konnten nicht geladen werden.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Erneut versuchen").performClick()
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun should_refresh_the_content_when_the_list_is_pulled_down() {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Vorher")))
        showNewsList(repository)
        composeRule.onRoot().performTouchInput {
            swipeDown(100f, 450f, 200L)
        }
        composeRule.waitForIdle()
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun should_refresh_the_content_without_a_gesture() {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Vorher")))
        showNewsList(repository)
        composeRule.onNodeWithText("Aktualisieren").performClick()
        composeRule.onNodeWithText("Die Nachrichten werden aktualisiert.").assertIsDisplayed()
        testDispatcher.scheduler.advanceUntilIdle()
        composeRule.onNodeWithText("Die Nachrichten wurden aktualisiert.").assertIsDisplayed()
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun should_say_that_the_news_are_only_the_last_known_state() {
        showNewsList(
            FakeNewsRepository(
                newsArticles = listOf(sampleNewsArticle(title = "Von gestern")),
                isLastKnownState = true,
            ),
        )
        composeRule.onNodeWithText(
            "Neue Nachrichten konnten nicht geladen werden. Sie sehen die zuletzt geladenen Nachrichten.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Von gestern").assertIsDisplayed()
    }

    /**
     * Shows the list with the content of [repository] and passes the
     * identifier of a selected item on to [onSelected].
     */
    private fun showNewsList(
        repository: FakeNewsRepository,
        onSelected: (String) -> Unit = { },
    ) {
        val viewModel = NewsListViewModel(repository)
        composeRule.setContent {
            NewsListView(viewModel = viewModel) { onSelected(it.identifier) }
        }
        composeRule.waitForIdle()
    }

    /**
     * Shows an article whose original is at [originalArticleUrl].
     */
    private fun showNewsDetail(
        originalArticleUrl: String?,
        onOpenExternalAddress: (String) -> Boolean = { true },
    ) {
        composeRule.setContent {
            NewsDetailView(
                newsArticle = sampleNewsArticle(originalArticleUrl = originalArticleUrl),
                onBack = { },
                onOpenExternalAddress = onOpenExternalAddress,
            )
        }
    }
}
