package org.digitale_barrierefreiheit.mobile.app.presentation.news

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle

/**
 * Immutable state of the news list screen (FR-04, D-21).
 *
 * The content loads over the network, so the screen shows loading, a
 * loaded list, or a failure with a retry action (AGENTS.md §8). A refresh
 * keeps the loaded [articles] visible and reports its outcome through
 * [status], so a failed refresh never removes the content.
 */
data class NewsListUiState(
    val status: NewsListStatus = NewsListStatus.Loading,
    val articles: List<NewsArticle> = emptyList(),
) {

    /** Whether the screen has nothing to show yet because it still loads. */
    val isContentLoading: Boolean get() = status == NewsListStatus.Loading

    /** Whether nothing could be loaded, so the screen offers a retry. */
    val hasContentLoadFailed: Boolean get() = status == NewsListStatus.LoadFailed

    /** Whether new content is on its way while the list stays readable. */
    val isContentRefreshing: Boolean get() = status == NewsListStatus.Refreshing

    /** Whether the list shows earlier content because the feed failed. */
    val isLastKnownState: Boolean get() = status == NewsListStatus.LastKnownState

    /** Whether there is a list that can be refreshed right now (D-42). */
    val canRefresh: Boolean get() = articles.isNotEmpty() && !isContentRefreshing
}
