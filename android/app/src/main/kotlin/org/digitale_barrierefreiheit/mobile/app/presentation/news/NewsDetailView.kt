package org.digitale_barrierefreiheit.mobile.app.presentation.news

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.NewsDateFormatter
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar

/**
 * The news detail screen (FR-04, D-21).
 *
 * Shows the full text and date of [newsArticle]; the original article
 * opens in the external browser, announced with its destination
 * (AC-04, decision D-02). When no original can be linked, a "not
 * linked" note is shown instead (docs/news-sources.md). If the system
 * cannot open the link, an actionable error is shown instead of
 * crashing (AGENTS.md §8).
 */
@Composable
fun NewsDetailView(
    newsArticle: NewsArticle,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var hasOpeningFailed by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BrandTopAppBar(
                titleText = stringResource(id = R.string.news_detail_title),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(id = R.string.news_detail_back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = newsArticle.title,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = NewsDateFormatter.format(newsArticle.publishedAt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = newsArticle.body,
                style = MaterialTheme.typography.bodyLarge,
            )
            newsArticle.originalArticleUrl?.let { originalUrl ->
                OpenOriginalButton(originalUrl = originalUrl) {
                    if (!openInExternalBrowser(context, originalUrl)) {
                        hasOpeningFailed = true
                    }
                }
                if (hasOpeningFailed) {
                    Text(
                        text = stringResource(id = R.string.news_detail_open_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } ?: run {
                Text(
                    text = stringResource(id = R.string.news_detail_no_link),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The button that opens the original article in the external browser.
 *
 * Its label includes the destination, so the link is announced with
 * its target for screen reader users (AC-04).
 */
@Composable
private fun OpenOriginalButton(
    originalUrl: String,
    onOpenOriginal: () -> Unit,
) {
    val destination = originalHost(originalUrl)
    BrandButton(
        onClick = onOpenOriginal,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(
                id = R.string.news_detail_open_original,
                destination,
            ),
        )
    }
}

/**
 * The destination host of [url] for the link announcement, falling back
 * to the full URL when the host cannot be parsed.
 */
private fun originalHost(url: String): String =
    runCatching { Uri.parse(url).host }.getOrNull() ?: url

/**
 * Opens [url] in the external browser (FR-04, decision D-02).
 *
 * @return true when the system accepted the link, false when no app
 *   can open it, so the screen can show an actionable error.
 */
private fun openInExternalBrowser(context: Context, url: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    return try {
        context.startActivity(intent)
        true
    } catch (noBrowserAvailable: ActivityNotFoundException) {
        false
    }
}
