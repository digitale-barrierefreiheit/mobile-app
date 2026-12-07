package org.digitale_barrierefreiheit.mobile.app.presentation.news

import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.NewsDateFormatter
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.highContrastBorderWidth

/**
 * The news list (FR-04, D-21).
 *
 * Lists the feed items newest first with title, date and teaser; the
 * teaser is a shortened form of the body. While the content loads, a
 * progress indication is shown; when it fails, an error text with a
 * retry action is shown and announced (FR-07, AGENTS.md §8). Tapping
 * an item opens its detail (FR-04). The loaded list can be pulled down
 * to refresh the content; the refresh failure is announced so a
 * screen reader user always perceives the outcome (FR-07).
 */
@Composable
fun NewsListView(
    viewModel: NewsListViewModel,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val loadErrorMessage = stringResource(id = R.string.news_list_error)
    val refreshErrorMessage = stringResource(id = R.string.news_list_refresh_failed)

    LaunchedEffect(uiState.hasContentLoadFailed) {
        if (uiState.hasContentLoadFailed) {
            announceToScreenReader(context, loadErrorMessage)
        }
    }

    LaunchedEffect(uiState.hasRefreshFailed) {
        if (uiState.hasRefreshFailed) {
            announceToScreenReader(context, refreshErrorMessage)
        }
    }

    Scaffold(
        topBar = {
            BrandTopAppBar(titleText = stringResource(id = R.string.news_list_title))
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
        ) {
            when {
                uiState.isContentLoading -> loadingContent()
                uiState.hasContentLoadFailed -> failedContent(viewModel::loadNewsArticles)
                else -> refreshableArticleList(
                    uiState = uiState,
                    onRefresh = viewModel::refreshNewsArticles,
                    onNewsArticleSelected = onNewsArticleSelected,
                )
            }
        }
    }
}

/**
 * Sends a notification-state announcement to the screen reader
 * (FR-07); without touch exploration there is nothing to announce to.
 */
private fun announceToScreenReader(context: Context, message: String) {
    val accessibilityManager =
        context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return
    if (!accessibilityManager.isTouchExplorationEnabled) return
    val event =
        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED).apply {
            packageName = context.packageName
            contentDescription = message
        }
    accessibilityManager.sendAccessibilityEvent(event)
}

/**
 * The content while the feed is loading (FR-04).
 */
@Composable
private fun loadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(id = R.string.news_list_loading),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/**
 * The content when the feed could not be loaded (FR-04, AGENTS.md §8).
 */
@Composable
private fun failedContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(id = R.string.news_list_error),
            style = MaterialTheme.typography.bodyLarge,
        )
        BrandButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(id = R.string.news_list_retry))
        }
    }
}

/**
 * The loaded list with its pull-to-refresh gesture (FR-04).
 *
 * The gesture is disabled while a refresh is in flight; the indicator
 * follows the view model state, so it stays visible until the refresh
 * finishes, independent of the gesture (FR-07, AGENTS.md §4.5).
 */
@Composable
private fun refreshableArticleList(
    uiState: NewsListUiState,
    onRefresh: () -> Unit,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = uiState.isContentRefreshing,
        onRefresh = onRefresh,
        enabled = !uiState.isContentRefreshing,
        modifier = Modifier.fillMaxSize(),
        state = rememberPullToRefreshState(),
    ) {
        articleList(
            articles = uiState.articles,
            onNewsArticleSelected = onNewsArticleSelected,
        )
    }
}

/**
 * The list of loaded feed items (FR-04).
 */
@Composable
private fun articleList(
    articles: List<NewsArticle>,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        articles.forEach { newsArticle ->
            NewsListItem(
                newsArticle = newsArticle,
                onNewsArticleSelected = onNewsArticleSelected,
            )
        }
    }
}

/**
 * One news item rendered as a selectable card (FR-04, D-21).
 */
@Composable
private fun NewsListItem(
    newsArticle: NewsArticle,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    val highContrast = LocalBrandHighContrast.current
    val cardElevation = if (highContrast) {
        CardDefaults.cardElevation(defaultElevation = 0.dp)
    } else {
        CardDefaults.cardElevation()
    }
    val cardBorderModifier =
        if (highContrast) Modifier.border(
            highContrastBorderWidth,
            MaterialTheme.colorScheme.onSurface,
        ) else Modifier
    val cardContentDescription = buildString {
        append(newsArticle.title)
        append(", ")
        append(NewsDateFormatter.format(newsArticle.publishedAt))
        append(", ")
        append(stringResource(id = R.string.news_list_item_hint))
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(cardBorderModifier)
            .clearAndSetSemantics {
                contentDescription = cardContentDescription
            },
        elevation = cardElevation,
        onClick = { onNewsArticleSelected(newsArticle) },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = newsArticle.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = NewsDateFormatter.format(newsArticle.publishedAt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = NewsTeaserText.teaser(newsArticle.body),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}