package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsContent
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository

/**
 * Test double of [NewsRepository] returning a fixed article list.
 *
 * [loadError] simulates a load failure so the presentation layer can
 * be verified against the failed state (FR-04, §8). [isLastKnownState]
 * simulates an unreachable feed with stored news (D-24). A test can
 * change both between two loads.
 */
class FakeNewsRepository(
    private val newsArticles: List<NewsArticle> = emptyList(),
    var loadError: NewsLoadError? = null,
    var isLastKnownState: Boolean = false,
) : NewsRepository {

    /** All load calls of the presentation layer. */
    var loadCalls = 0

    override suspend fun loadNewsContent(): NewsContent {
        loadCalls += 1
        loadError?.let { throw it }
        return NewsContent(articles = newsArticles, isLastKnownState = isLastKnownState)
    }
}

/**
 * Creates a sample news article with the given identifier and title.
 */
fun sampleNewsArticle(
    identifier: String = "sample",
    title: String = "Beispiel-Titel",
    publishedAt: String = "2026-01-01",
    body: String = "Beispiel-Text.",
    originalArticleUrl: String? = null,
): NewsArticle = NewsArticle(
    identifier = identifier,
    title = title,
    publishedAt = publishedAt,
    body = body,
    originalArticleUrl = originalArticleUrl,
)
