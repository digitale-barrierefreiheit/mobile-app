package org.digitale_barrierefreiheit.mobile.app.presentation.news

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import kotlinx.coroutines.CompletableDeferred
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

    @Test
    fun `should keep the loaded articles while a refresh is in progress`() = runTest {
        val repository = SuspendableNewsRepository(listOf(sampleNewsArticle(title = "Vorher")))
        repository.loadGate = CompletableDeferred()
        val viewModel = NewsListViewModel(repository)
        repository.loadGate.complete(Unit)
        repository.loadGate = CompletableDeferred()
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertTrue(uiState.isContentRefreshing)
        assertFalse(uiState.hasRefreshFailed)
        assertEquals(listOf("sample"), uiState.articles.map { it.identifier })
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun `should replace the articles when the refresh delivers new content`() = runTest {
        val repository = TwoCallNewsRepository(
            firstArticles = listOf(sampleNewsArticle(identifier = "old", title = "Alt")),
            secondArticles = listOf(sampleNewsArticle(identifier = "new", title = "Neu")),
        )
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertFalse(uiState.isContentRefreshing)
        assertFalse(uiState.hasRefreshFailed)
        assertEquals(listOf("new"), uiState.articles.map { it.identifier })
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun `should keep the articles and report the failure when the refresh fails`() = runTest {
        val repository = FailingSecondLoadNewsRepository(
            articles = listOf(sampleNewsArticle(title = "Vorher")),
        )
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertFalse(uiState.isContentRefreshing)
        assertTrue(uiState.hasRefreshFailed)
        assertEquals(listOf("sample"), uiState.articles.map { it.identifier })
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun `should ignore a refresh while the initial load is in progress`() = runTest {
        val repository = SuspendableNewsRepository(listOf(sampleNewsArticle()))
        repository.loadGate = CompletableDeferred()
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertTrue(uiState.isContentLoading)
        assertEquals(1, repository.loadCalls)
    }

    @Test
    fun `should ignore a refresh while another refresh is in progress`() = runTest {
        val repository = SuspendableNewsRepository(listOf(sampleNewsArticle()))
        repository.loadGate = CompletableDeferred()
        val viewModel = NewsListViewModel(repository)
        repository.loadGate.complete(Unit)
        repository.loadGate = CompletableDeferred()
        viewModel.refreshNewsArticles()
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertTrue(uiState.isContentRefreshing)
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun `should ignore a refresh when no content is loaded`() = runTest {
        val repository = FakeNewsRepository(loadError = NewsLoadError.FeedUnreachable())
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        val uiState = viewModel.uiState.value
        assertTrue(uiState.hasContentLoadFailed)
        assertFalse(uiState.hasRefreshFailed)
        assertEquals(1, repository.loadCalls)
    }
}

/**
 * A news repository that delivers a first and a second article list,
 * so the refresh can be verified against new content.
 */
private class TwoCallNewsRepository(
    private val firstArticles: List<NewsArticle>,
    private val secondArticles: List<NewsArticle>,
) : NewsRepository {

    /** All load calls of the presentation layer. */
    var loadCalls = 0

    override suspend fun loadNewsArticles(): List<NewsArticle> {
        loadCalls += 1
        return if (loadCalls == 1) firstArticles else secondArticles
    }
}

/**
 * A news repository that succeeds on the first load and fails on every
 * later load, so the refresh failure can be verified.
 */
private class FailingSecondLoadNewsRepository(
    private val articles: List<NewsArticle>,
) : NewsRepository {

    /** All load calls of the presentation layer. */
    var loadCalls = 0

    override suspend fun loadNewsArticles(): List<NewsArticle> {
        loadCalls += 1
        if (loadCalls == 1) return articles
        throw NewsLoadError.FeedUnreachable()
    }
}

/**
 * A news repository that suspends every load on [loadGate], so a load
 * stays in flight until the test completes the gate (FR-04).
 */
private class SuspendableNewsRepository(
    private val articles: List<NewsArticle>,
) : NewsRepository {

    /** All load calls of the presentation layer. */
    var loadCalls = 0

    /** The gate the current load awaits before delivering content. */
    var loadGate: CompletableDeferred<Unit> = CompletableDeferred()

    override suspend fun loadNewsArticles(): List<NewsArticle> {
        loadCalls += 1
        loadGate.await()
        return articles
    }
}