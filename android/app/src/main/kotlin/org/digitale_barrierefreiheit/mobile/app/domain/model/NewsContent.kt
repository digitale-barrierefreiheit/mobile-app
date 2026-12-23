package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * The news items together with how current they are (FR-04, D-24).
 *
 * [articles] are the items, newest first. [isLastKnownState] is true when
 * the feed could not deliver anything and the items come from the last
 * successful download, so the presentation never shows stored news as
 * fresher than they are.
 */
data class NewsContent(
    val articles: List<NewsArticle>,
    val isLastKnownState: Boolean = false,
)
