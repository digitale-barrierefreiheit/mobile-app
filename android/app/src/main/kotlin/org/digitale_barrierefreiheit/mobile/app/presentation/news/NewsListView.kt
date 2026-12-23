package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTextButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.StatusMessage

/**
 * The news list (FR-04, D-21).
 *
 * Lists the feed items newest first with title, date and teaser; the
 * teaser is a shortened form of the body. A message below the title says
 * what is happening with the content, for example that it is loading or
 * that it is only the last known state (D-24), and screen readers speak
 * it (FR-07, AGENTS.md §8). Tapping an item opens its detail (FR-04).
 *
 * The person refreshes the list with the button „Aktualisieren“ or by
 * pulling it down (D-42, D-47): the gesture alone would shut out people
 * who cannot pull, for example with a screen reader or a switch.
 */
@Composable
fun NewsListView(
    viewModel: NewsListViewModel,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BrandScreen(
        spokenTitle = stringResource(id = R.string.news_list_title),
        topBar = {
            NewsListTopBar(uiState = uiState, onRefresh = viewModel::refreshNewsArticles)
        },
        scrollFrame = { scrollingPart ->
            PullToRefreshBox(
                isRefreshing = uiState.isContentRefreshing,
                onRefresh = viewModel::refreshNewsArticles,
                enabled = uiState.canRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                scrollingPart()
            }
        },
    ) {
        if (uiState.hasContentLoadFailed) {
            RetryButton(onRetry = viewModel::retryLoadingNewsArticles)
        }
        uiState.articles.forEach { newsArticle ->
            NewsListItem(
                newsArticle = newsArticle,
                onNewsArticleSelected = onNewsArticleSelected,
            )
        }
    }
}

/**
 * The title with the button that refreshes the list, and below it the
 * message about the content.
 *
 * The button stays usable while a refresh is running, because a disabled
 * button is hard to read; the view model ignores a second refresh.
 */
@Composable
private fun NewsListTopBar(uiState: NewsListUiState, onRefresh: () -> Unit) {
    Column {
        BrandTopAppBar(
            titleText = stringResource(id = R.string.news_list_title),
            action = {
                if (uiState.articles.isNotEmpty()) {
                    BrandTextButton(
                        label = stringResource(id = R.string.news_list_refresh),
                        onClick = onRefresh,
                    )
                }
            },
        )
        StatusMessage(
            message = statusText(uiState.status),
            isInProgress = uiState.isContentLoading,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

/**
 * What the list says about [status]; null when there is nothing to say.
 */
@Composable
private fun statusText(status: NewsListStatus): String? =
    when (status) {
        NewsListStatus.Loading -> R.string.news_list_loading
        NewsListStatus.LoadFailed -> R.string.news_list_error
        NewsListStatus.UpToDate -> null
        NewsListStatus.Refreshing -> R.string.news_list_refreshing
        NewsListStatus.Refreshed -> R.string.news_list_refreshed
        NewsListStatus.LastKnownState -> R.string.news_list_last_known_state
    }?.let { textResource -> stringResource(id = textResource) }

/**
 * The button that loads the content again after a failure (AGENTS.md §8).
 */
@Composable
private fun RetryButton(onRetry: () -> Unit) {
    BrandButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(id = R.string.news_list_retry))
    }
}
