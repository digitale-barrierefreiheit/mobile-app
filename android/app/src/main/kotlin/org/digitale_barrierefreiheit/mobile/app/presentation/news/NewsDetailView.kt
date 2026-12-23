package org.digitale_barrierefreiheit.mobile.app.presentation.news

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.NewsDateFormatter
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AddressText
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.ExternalAddressLink
import org.digitale_barrierefreiheit.mobile.app.presentation.components.HeadingText
import org.digitale_barrierefreiheit.mobile.app.presentation.components.keyboardStop
import org.digitale_barrierefreiheit.mobile.app.presentation.components.minimumButtonTargetHeight

/** The beginnings of the addresses that open in the browser. */
private val websiteSchemes = setOf("http", "https")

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
    onOpenExternalAddress: (String) -> Boolean,
) {
    BrandScreen(
        spokenTitle = newsArticle.title,
        topBar = {
            BrandTopAppBar(
                titleText = stringResource(id = R.string.news_detail_title),
                navigationIcon = { BackButton(onBack = onBack) },
            )
        },
    ) {
        HeadingText(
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
            modifier = Modifier.keyboardStop(),
            style = MaterialTheme.typography.bodyLarge,
        )
        OriginalArticle(
            originalUrl = newsArticle.originalWebsite(),
            onOpenExternalAddress = onOpenExternalAddress,
        )
    }
}

/**
 * The arrow that leads back to the list.
 */
@Composable
private fun BackButton(onBack: () -> Unit) {
    IconButton(
        onClick = onBack,
        modifier = Modifier.size(minimumButtonTargetHeight),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(id = R.string.news_detail_back),
        )
    }
}

/**
 * The button that opens the original article in the external browser, or
 * a note when there is no original to open.
 *
 * The label includes the destination, so the link is announced with its
 * target for screen reader users (AC-04).
 */
@Composable
private fun OriginalArticle(
    originalUrl: String?,
    onOpenExternalAddress: (String) -> Boolean,
) {
    if (originalUrl == null) {
        Text(
            text = stringResource(id = R.string.news_detail_no_link),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    ExternalAddressLink(
        address = originalUrl,
        failureText = stringResource(id = R.string.link_open_failed, originalUrl),
        onOpenExternalAddress = onOpenExternalAddress,
    ) { onOpen ->
        BrandButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
            AddressText(
                text = stringResource(
                    id = R.string.news_detail_open_original,
                    originalHost(originalUrl),
                ),
            )
        }
    }
}

/**
 * The website with the original article; null when there is none.
 *
 * Any other kind of address in the feed would let the feed choose which
 * app of the device opens (AGENTS.md §10).
 */
private fun NewsArticle.originalWebsite(): String? =
    originalArticleUrl?.takeIf { address ->
        address.toUri().scheme?.lowercase() in websiteSchemes
    }

/**
 * The destination host of [url] for the link announcement, falling back
 * to the full URL when the host cannot be parsed.
 */
private fun originalHost(url: String): String =
    runCatching { url.toUri().host }.getOrNull() ?: url
