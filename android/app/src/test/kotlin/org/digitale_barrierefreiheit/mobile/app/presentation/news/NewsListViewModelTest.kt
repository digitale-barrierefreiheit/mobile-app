package org.digitale_barrierefreiheit.mobile.app.presentation.news

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsContent
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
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
            assertEquals(NewsListStatus.UpToDate, uiState.status)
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
    fun `should reload the content on retry and say that it has arrived`() = runTest {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Neu")))
        val viewModel = NewsListViewModel(repository)
        viewModel.retryLoadingNewsArticles()
        advanceUntilIdle()
        assertEquals(2, repository.loadCalls)
        assertEquals(listOf("sample"), viewModel.uiState.value.articles.map { it.identifier })
        assertEquals(NewsListStatus.Refreshed, viewModel.uiState.value.status)
    }

    @Test
    fun `should not report a failure when a newer load replaces the one in flight`() = runTest {
        val repository = SuspendableNewsRepository(listOf(sampleNewsArticle()))
        val viewModel = NewsListViewModel(repository)
        viewModel.retryLoadingNewsArticles()
        assertTrue(viewModel.uiState.value.isContentLoading)
        repository.loadGate.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf("sample"), viewModel.uiState.value.articles.map { it.identifier })
    }

    @Test
    fun `should show the progress of a retry even when it fails at once`() = runTest {
        val repository = FakeNewsRepository(loadError = NewsLoadError.FeedUnreachable())
        val viewModel = NewsListViewModel(repository)
        viewModel.retryLoadingNewsArticles()
        assertEquals(NewsListStatus.Loading, viewModel.uiState.value.status)
        advanceUntilIdle()
        assertEquals(NewsListStatus.LoadFailed, viewModel.uiState.value.status)
    }

    @Test
    fun `should show the progress of a refresh even when it fails at once`() = runTest {
        val repository = FakeNewsRepository(listOf(sampleNewsArticle()), isLastKnownState = true)
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        assertEquals(NewsListStatus.Refreshing, viewModel.uiState.value.status)
        advanceUntilIdle()
        assertEquals(NewsListStatus.LastKnownState, viewModel.uiState.value.status)
    }

    @Test
    fun `should say that the list shows the last known state when the feed is unreachable`() =
        runTest {
            val repository = FakeNewsRepository(
                newsArticles = listOf(sampleNewsArticle()),
                isLastKnownState = true,
            )
            val uiState = NewsListViewModel(repository).uiState.value
            assertTrue(uiState.isLastKnownState)
            assertEquals(listOf("sample"), uiState.articles.map { it.identifier })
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
        advanceUntilIdle()
        val uiState = viewModel.uiState.value
        assertEquals(NewsListStatus.Refreshed, uiState.status)
        assertEquals(listOf("new"), uiState.articles.map { it.identifier })
        assertEquals(2, repository.loadCalls)
    }

    @Test
    fun `should keep the articles as the last known state when the refresh fails`() = runTest {
        val repository = FailingSecondLoadNewsRepository(
            articles = listOf(sampleNewsArticle(title = "Vorher")),
        )
        val viewModel = NewsListViewModel(repository)
        viewModel.refreshNewsArticles()
        advanceUntilIdle()
        val uiState = viewModel.uiState.value
        assertTrue(uiState.isLastKnownState)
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

    override suspend fun loadNewsContent(): NewsContent {
        loadCalls += 1
        return NewsContent(articles = if (loadCalls == 1) firstArticles else secondArticles)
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

    override suspend fun loadNewsContent(): NewsContent {
        loadCalls += 1
        if (loadCalls == 1) return NewsContent(articles = articles)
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

    override suspend fun loadNewsContent(): NewsContent {
        loadCalls += 1
        loadGate.await()
        return NewsContent(articles = articles)
    }
}
