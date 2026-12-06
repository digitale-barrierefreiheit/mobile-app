package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Immutable state of the news list screen (FR-04, D-21).
 *
 * The content loads over the network, so the screen shows loading, a
 * loaded list, or a failure with a retry action (AGENTS.md §8). A
 * refresh keeps the loaded list visible and reports its outcome
 * separately, so a failed refresh never removes the content.
 */
data class NewsListUiState(
    val isContentLoading: Boolean = false,
    val isContentRefreshing: Boolean = false,
    val hasContentLoadFailed: Boolean = false,
    val hasRefreshFailed: Boolean = false,
    val articles: List<NewsArticle> = emptyList(),
)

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

    /** The in-flight load job, cancelled before a new load starts. */
    private var loadJob: Job? = null

    /** The in-flight refresh job, cancelled before a new refresh starts. */
    private var refreshJob: Job? = null

    /** The current news list state. */
    val uiState: StateFlow<NewsListUiState> = mutableUiState.asStateFlow()

    init {
        loadNewsArticles()
    }

    /**
     * Loads (or reloads) the content from the repository (FR-04).
     *
     * This is also the retry action of the failed state; the state
     * returns to loading immediately, so the screen shows the progress
     * instead of the old error content. A new load cancels the
     * in-flight one, so a stale result never overwrites a newer state.
     */
    fun loadNewsArticles() {
        loadJob?.cancel()
        mutableUiState.value = NewsListUiState(isContentLoading = true)
        loadJob = viewModelScope.launch {
            try {
                val articles = newsRepository.loadNewsArticles()
                mutableUiState.value = NewsListUiState(articles = articles)
            } catch (error: Exception) {
                mutableUiState.value = NewsListUiState(hasContentLoadFailed = true)
            }
        }
    }

    /**
     * Refreshes the content while the loaded articles stay visible (FR-04).
     *
     * This is the pull-to-refresh action of the loaded list. The
     * repository resolves the fresh feed with its cache fallback (D-24),
     * so a refresh delivers new or last-known content. When nothing can
     * be resolved, the loaded articles stay and [NewsListUiState.hasRefreshFailed]
     * reports the outcome so the screen can announce it (FR-07, §8).
     * Refreshes are ignored while a load or a refresh is in flight or
     * when no content is loaded at all.
     */
    fun refreshNewsArticles() {
        val currentState = mutableUiState.value
        if (
            currentState.isContentLoading ||
            currentState.isContentRefreshing ||
            currentState.articles.isEmpty()
        ) {
            return
        }
        refreshJob?.cancel()
        mutableUiState.value = currentState.copy(
            isContentRefreshing = true,
            hasRefreshFailed = false,
        )
        refreshJob = viewModelScope.launch {
            try {
                val articles = newsRepository.loadNewsArticles()
                mutableUiState.value = NewsListUiState(articles = articles)
            } catch (error: Exception) {
                mutableUiState.value = mutableUiState.value.copy(
                    isContentRefreshing = false,
                    hasRefreshFailed = true,
                )
            }
        }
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
