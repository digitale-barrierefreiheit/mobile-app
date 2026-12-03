package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository

/**
 * Test double of [NewsRepository] returning a fixed article list.
 *
 * [loadError] simulates a load failure so the presentation layer can
 * be verified against the failed state (FR-04, §8).
 */
class FakeNewsRepository(
    private val newsArticles: List<NewsArticle> = emptyList(),
    private val loadError: NewsLoadError? = null,
) : NewsRepository {

    /** All load calls of the presentation layer. */
    var loadCalls = 0

    override suspend fun loadNewsArticles(): List<NewsArticle> {
        loadCalls += 1
        if (loadError != null) throw loadError
        return newsArticles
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