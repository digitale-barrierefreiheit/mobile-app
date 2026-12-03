package org.digitale_barrierefreiheit.mobile.app.domain.repository

/**
 * Local cache of the last successfully fetched news feed (D-24).
 *
 * Stores the raw feed document so the news list can show the
 * last-known-good content when the feed is unreachable (offline
 * fallback, FR-04). Only feed content is stored, no personal data
 * (AGENTS.md §10).
 */
interface NewsContentCache {

    /** The cached feed document, or null when nothing was cached yet. */
    suspend fun cachedFeedContent(): String?

    /** Stores [feedContent] as the new cached feed document. */
    suspend fun storeFeedContent(feedContent: String)
}
