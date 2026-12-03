package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsContentCache

/**
 * In-memory test double of [NewsContentCache] for the RSS repository
 * tests (D-24).
 */
class FakeNewsContentCache : NewsContentCache {

    /** The cached feed document; null when the cache is empty. */
    var cachedContent: String? = null

    /** The feed documents stored through this cache, in order. */
    val storedContents = mutableListOf<String>()

    override suspend fun cachedFeedContent(): String? = cachedContent

    override suspend fun storeFeedContent(content: String) {
        cachedContent = content
        storedContents.add(content)
    }
}
