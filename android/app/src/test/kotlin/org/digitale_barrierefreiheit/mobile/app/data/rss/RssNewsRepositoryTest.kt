package org.digitale_barrierefreiheit.mobile.app.data.rss

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsContentCache
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Specification of the RSS repository (FR-04, D-21).
 *
 * The network call is injected, so the tests stay hermetic (no network
 * access in CI). The feed address and the failure mapping are
 * verified.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RssNewsRepositoryTest {

    private val rssDocument = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel>
<item>
  <title>Testnachricht</title>
  <guid isPermaLink="false">01TEST</guid>
  <description>Text.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
</channel></rss>
    """.trimIndent()

    private val emptyFeed =
        """<?xml version="1.0" encoding="UTF-8"?><rss version="2.0"><channel><title>Leer</title></channel></rss>"""

    @Test
    fun `should use the association feed address by default`() {
        assertEquals(
            "https://news.api.digitale-barrierefreiheit.org/rss",
            RssNewsRepository.associationFeedAddress,
        )
    }

    @Test
    fun `should deliver parsed articles for a successful download`() = runTest {
        val repository = RssNewsRepository(feedAddress = "https://beispiel.org/rss") {
            rssDocument
        }
        val newsContent = repository.loadNewsContent()
        assertEquals(listOf("01TEST"), newsContent.articles.map { it.identifier })
        assertFalse(newsContent.isLastKnownState)
    }

    @Test
    fun `should throw feed unreachable when the feed cannot be reached`() = runTest {
        val repository = RssNewsRepository(feedAddress = "https://beispiel.org/rss") {
            throw NewsLoadError.FeedUnreachable()
        }
        val error = runCatching { repository.loadNewsContent() }.exceptionOrNull()
        assertTrue(error is NewsLoadError.FeedUnreachable)
    }

    @Test
    fun `should throw invalid feed content for an empty feed`() = runTest {
        val repository = RssNewsRepository(feedAddress = "https://beispiel.org/rss") {
            emptyFeed
        }
        val error = runCatching { repository.loadNewsContent() }.exceptionOrNull()
        assertEquals(NewsLoadError.InvalidFeedContent, error)
    }

    @Test
    fun `should store the feed content in the cache on a successful load`() = runTest {
        val cache = FakeNewsContentCache()
        val repository = RssNewsRepository(
            feedAddress = "https://beispiel.org/rss",
            newsContentCache = cache,
        ) { rssDocument }
        repository.loadNewsContent()
        assertEquals(listOf(rssDocument), cache.storedContents)
    }

    @Test
    fun `should deliver the cached feed as the last known state when the feed is unreachable`() = runTest {
        val cache = FakeNewsContentCache().apply { cachedContent = rssDocument }
        val repository = RssNewsRepository(
            feedAddress = "https://beispiel.org/rss",
            newsContentCache = cache,
        ) { throw NewsLoadError.FeedUnreachable() }
        val newsContent = repository.loadNewsContent()
        assertEquals(listOf("01TEST"), newsContent.articles.map { it.identifier })
        assertTrue(newsContent.isLastKnownState)
    }

    @Test
    fun `should throw feed unreachable when the feed is unreachable and no cache exists`() = runTest {
        val repository = RssNewsRepository(
            feedAddress = "https://beispiel.org/rss",
            newsContentCache = FakeNewsContentCache(),
        ) { throw NewsLoadError.FeedUnreachable() }
        val error = runCatching { repository.loadNewsContent() }.exceptionOrNull()
        assertTrue(error is NewsLoadError.FeedUnreachable)
    }

    @Test
    fun `should deliver the cached feed as the last known state when the fresh feed carries no items`() = runTest {
        val cache = FakeNewsContentCache().apply { cachedContent = rssDocument }
        val repository = RssNewsRepository(
            feedAddress = "https://beispiel.org/rss",
            newsContentCache = cache,
        ) { emptyFeed }
        val newsContent = repository.loadNewsContent()
        assertEquals(listOf("01TEST"), newsContent.articles.map { it.identifier })
        assertTrue(newsContent.isLastKnownState)
    }
}
