package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.NewsDateFormatter
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandBorder
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle

/**
 * One news item, rendered as a card that opens its article (FR-04, D-21).
 *
 * The card is one element for assistive technology: it speaks the title,
 * the date and the teaser and keeps the action of the card, so TalkBack,
 * Switch Access and Voice Access can open the article (FR-07, AC-04). The
 * semantics only add what happens when the card is pressed.
 */
@Composable
internal fun NewsListItem(
    newsArticle: NewsArticle,
    onNewsArticleSelected: (NewsArticle) -> Unit,
) {
    val openLabel = stringResource(id = R.string.news_list_item_open)
    Card(
        onClick = { onNewsArticleSelected(newsArticle) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { onClick(label = openLabel, action = null) },
        elevation = newsCardElevation(),
        border = LocalBrandBorder.current,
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

/**
 * The elevation of a news card; the high-contrast variant stays flat in
 * every state (AGENTS.md §4.2).
 */
@Composable
private fun newsCardElevation(): CardElevation =
    if (LocalBrandHighContrast.current) {
        CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        )
    } else {
        CardDefaults.cardElevation()
    }
