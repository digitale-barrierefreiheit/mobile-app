package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The least time in ms for which the list says that it is loading after
 * the person has asked for new content.
 *
 * Without a connection the attempt fails after a few ms. The message
 * would then change back before anybody could see or hear it, and the
 * button would seem to do nothing (FR-07).
 */
private const val LEAST_PROGRESS_TIME_MILLIS = 500L

/**
 * View model of the news list (FR-04, D-21).
 *
 * Loads the content through the [NewsRepository] seam; the
 * presentation layer never learns which implementation is active
 * (AGENTS.md §5.1). The repository delivers the items newest first, so
 * the list keeps the repository order unchanged.
 */
class NewsListViewModel(
    private val newsRepository: NewsRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(NewsListUiState())

    /** The load or refresh in flight, cancelled before a new load starts. */
    private var loadJob: Job? = null

    /** The current news list state. */
    val uiState: StateFlow<NewsListUiState> = mutableUiState.asStateFlow()

    init {
        loadJob = viewModelScope.launch {
            mutableUiState.value = loadedState(statusOfNewContent = NewsListStatus.UpToDate)
                ?: NewsListUiState(status = NewsListStatus.LoadFailed)
        }
    }

    /**
     * Loads the content again after a failure (FR-04).
     *
     * The state returns to loading immediately, so the screen shows the
     * progress instead of the old error. A new load cancels the one in
     * flight, so a stale result never overwrites a newer state.
     */
    fun retryLoadingNewsArticles() {
        loadJob?.cancel()
        mutableUiState.value = NewsListUiState(status = NewsListStatus.Loading)
        loadJob = viewModelScope.launch {
            mutableUiState.value = requestedState()
                ?: NewsListUiState(status = NewsListStatus.LoadFailed)
        }
    }

    /**
     * Refreshes the content while the loaded articles stay visible (FR-04).
     *
     * This is the action of the button „Aktualisieren“ and of pulling the
     * list down (D-42). When the feed delivers nothing, the loaded
     * articles stay and the state says that they are the last known ones,
     * so the outcome is always perceivable (FR-07, D-24). Refreshes are
     * ignored while a load or a refresh is in flight or when no content is
     * loaded at all.
     */
    fun refreshNewsArticles() {
        val currentState = mutableUiState.value
        if (!currentState.canRefresh) return
        mutableUiState.value = currentState.copy(status = NewsListStatus.Refreshing)
        loadJob = viewModelScope.launch {
            mutableUiState.value = requestedState()
                ?: currentState.copy(status = NewsListStatus.LastKnownState)
        }
    }

    /**
     * Loads the content because the person has asked for it.
     *
     * The list therefore also says when the content has arrived, and the
     * message about the progress stays long enough to be noticed.
     *
     * @return the state with the content; null when nothing could be loaded.
     */
    private suspend fun requestedState(): NewsListUiState? = coroutineScope {
        val leastProgressTime = launch { delay(LEAST_PROGRESS_TIME_MILLIS) }
        loadedState(statusOfNewContent = NewsListStatus.Refreshed).also { leastProgressTime.join() }
    }

    /**
     * Loads the content and turns it into a state of the list.
     *
     * A cancelled load passes its cancellation on, so it never appears as
     * a failure while a newer load is running.
     *
     * @param statusOfNewContent the status when the feed has delivered.
     * @return the state with the content; null when nothing could be
     *   loaded, so the caller decides what the screen shows.
     */
    private suspend fun loadedState(statusOfNewContent: NewsListStatus): NewsListUiState? =
        try {
            val newsContent = newsRepository.loadNewsContent()
            NewsListUiState(
                status = if (newsContent.isLastKnownState) {
                    NewsListStatus.LastKnownState
                } else {
                    statusOfNewContent
                },
                articles = newsContent.articles,
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (loadFailure: Exception) {
            null
        }

    companion object {

        /**
         * Creates a [ViewModelProvider.Factory] bound to [newsRepository].
         */
        fun createFactory(newsRepository: NewsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NewsListViewModel(newsRepository) as T
                }
            }
    }
}
