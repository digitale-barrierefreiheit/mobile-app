package org.digitale_barrierefreiheit.mobile.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification for the news article model (FR-04, D-21).
 */
class NewsArticleTest {

    @Test
    fun `a newer article is ordered before an older one in the news list`() {
        val olderArticle = sampleNewsArticle(publishedAt = "2025-06-28")
        val newerArticle = sampleNewsArticle(publishedAt = "2026-11-18")
        assertTrue(newerArticle.isNewerThan(olderArticle))
        assertFalse(olderArticle.isNewerThan(newerArticle))
    }

    @Test
    fun `articles with identical publication date are not newer than each other`() {
        val firstArticle = sampleNewsArticle(publishedAt = "2026-11-18")
        val secondArticle = sampleNewsArticle(publishedAt = "2026-11-18")
        assertFalse(firstArticle.isNewerThan(secondArticle))
        assertFalse(secondArticle.isNewerThan(firstArticle))
    }

    @Test
    fun `all article fields are preserved`() {
        val newsArticle = sampleNewsArticle(publishedAt = "2026-03-10")
        assertEquals("sample-article", newsArticle.identifier)
        assertEquals("Beispiel-Titel", newsArticle.title)
        assertEquals("2026-03-10", newsArticle.publishedAt)
        assertEquals("Beispiel-Text.", newsArticle.body)
        assertEquals("https://beispiel.org/nachricht", newsArticle.originalArticleUrl)
    }

    @Test
    fun `an article without a linkable original carries a null url`() {
        val newsArticle = sampleNewsArticle(publishedAt = "2026-03-10", originalArticleUrl = null)
        assertNull(newsArticle.originalArticleUrl)
        assertTrue(newsArticle.title.isNotBlank())
    }

    private fun sampleNewsArticle(publishedAt: String): NewsArticle = NewsArticle(
        identifier = "sample-article",
        title = "Beispiel-Titel",
        publishedAt = publishedAt,
        body = "Beispiel-Text.",
        originalArticleUrl = "https://beispiel.org/nachricht",
    )

    private fun sampleNewsArticle(
        publishedAt: String,
        originalArticleUrl: String?,
    ): NewsArticle = NewsArticle(
        identifier = "sample-article",
        title = "Beispiel-Titel",
        publishedAt = publishedAt,
        body = "Beispiel-Text.",
        originalArticleUrl = originalArticleUrl,
    )
}