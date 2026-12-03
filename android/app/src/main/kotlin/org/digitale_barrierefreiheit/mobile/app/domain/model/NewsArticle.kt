package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * A news item displayed in the news list and detail screens (FR-04, D-21).
 *
 * All text fields are in German. [publishedAt] is an ISO-8601 date
 * (yyyy-MM-dd) so that chronological sorting equals lexicographic
 * sorting. The content is delivered by the association's RSS feed
 * (D-21). [originalArticleUrl] points to the original article and is
 * opened in the external browser (decision D-02); it is null when the
 * original cannot be linked (see docs/news-sources.md) and the detail
 * screen shows a "not linked" note instead.
 */
data class NewsArticle(
    val identifier: String,
    val title: String,
    val publishedAt: String,
    val body: String,
    val originalArticleUrl: String?,
) {

    /**
     * Orders [this] after [other] when [this] was published later.
     *
     * The news list shows the newest items first (FR-04).
     */
    fun isNewerThan(other: NewsArticle): Boolean = publishedAt > other.publishedAt
}
