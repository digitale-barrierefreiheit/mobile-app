package org.digitale_barrierefreiheit.mobile.app.presentation.news

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Specification for the news list view model (FR-04, D-21).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NewsListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun installTestDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `should deliver the repository content in the order the repository returns it`() =
        runTest {
            val repository = FakeNewsRepository(
                listOf(
                    sampleNewsArticle(identifier = "newer", title = "Neu", publishedAt = "2026-01-01"),
                    sampleNewsArticle(identifier = "older", title = "Alt", publishedAt = "2025-01-01"),
                ),
            )
            val viewModel = NewsListViewModel(repository)
            val uiState = viewModel.uiState.value
            assertEquals(listOf("newer", "older"), uiState.articles.map { it.identifier })
            assertFalse(uiState.isContentLoading)
            assertFalse(uiState.hasContentLoadFailed)
            assertEquals(1, repository.loadCalls)
        }

    @Test
    fun `should show the failed state when the repository fails with a typed error`() = runTest {
        val repository = FakeNewsRepository(loadError = NewsLoadError.FeedUnreachable())
        val viewModel = NewsListViewModel(repository)
        val uiState = viewModel.uiState.value
        assertTrue(uiState.hasContentLoadFailed)
        assertTrue(uiState.articles.isEmpty())
        assertEquals(1, repository.loadCalls)
    }

    @Test
    fun `should reload the content on retry`() = runTest {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Neu")))
        val viewModel = NewsListViewModel(repository)
        viewModel.loadNewsArticles()
        assertEquals(2, repository.loadCalls)
        assertEquals(listOf("sample"), viewModel.uiState.value.articles.map { it.identifier })
    }
}