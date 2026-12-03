package org.digitale_barrierefreiheit.mobile.app.domain.repository

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError

/**
 * Content seam for the news section (FR-04).
 *
 * Release 1 is implemented by the association's RSS feed (D-21); the
 * presentation layer never learns which implementation is active
 * (AGENTS.md §5.1).
 */
interface NewsRepository {

    /**
     * Loads all available news items, newest first.
     *
     * @throws NewsLoadError when the content cannot be loaded.
     */
    suspend fun loadNewsArticles(): List<NewsArticle>
}
