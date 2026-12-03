package org.digitale_barrierefreiheit.mobile.app.data.rss

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsContentCache
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Connect and read timeout of the feed download, in ms.
 */
private const val HTTP_TIMEOUT_MILLIS = 15_000

/**
 * HTTP status codes that count as a successful feed download.
 */
private val HTTP_SUCCESS_CODES = 200..299

/**
 * News content from the association's RSS feed (FR-04, D-21, D-24).
 *
 * Downloads the feed document over the system HTTP stack and maps it
 * through [RssNewsContentParser]. The feed address, the network call
 * and the content cache are injectable so unit tests stay hermetic
 * (no network access in CI). When the feed is unreachable or carries
 * no usable items, the last-known-good feed from the [newsContentCache]
 * is served instead, so the list keeps working offline (D-24).
 */
class RssNewsRepository(
    private val feedAddress: String = RssNewsRepository.associationFeedAddress,
    private val newsContentCache: NewsContentCache? = null,
    private val fetchFeedContent: suspend (String) -> String = ::fetchFeedContentViaHttp,
) : NewsRepository {

    /**
     * Loads all news items, newest first (FR-04).
     *
     * @throws NewsLoadError when the content cannot be loaded and no
     *   usable cached feed exists.
     */
    override suspend fun loadNewsArticles(): List<NewsArticle> {
        val feedXml = resolveFeedXml()
        val articles = RssNewsContentParser.parseNewsArticles(feedXml)
        if (articles.isNotEmpty()) {
            newsContentCache?.storeFeedContent(feedXml)
            return articles
        }
        throw NewsLoadError.InvalidFeedContent
    }

    /**
     * Downloads the feed and falls back to the cached document when the
     * download fails or the fresh content carries no usable items
     * (D-24).
     */
    private suspend fun resolveFeedXml(): String {
        val fetchedFeedXml = try {
            withContext(Dispatchers.IO) { fetchFeedContent(feedAddress) }
        } catch (newsLoadError: NewsLoadError) {
            newsContentCache?.cachedFeedContent() ?: throw newsLoadError
        }
        if (RssNewsContentParser.parseNewsArticles(fetchedFeedXml).isNotEmpty()) {
            return fetchedFeedXml
        }
        return newsContentCache?.cachedFeedContent() ?: fetchedFeedXml
    }

    companion object {

        /** The address of the association's RSS feed (D-21). */
        const val associationFeedAddress =
            "https://news.api.digitale-barrierefreiheit.org/rss"
    }
}

/**
 * The default network call: plain HTTPS GET via [HttpURLConnection];
 * any IO or HTTP error maps onto the typed [NewsLoadError.FeedUnreachable].
 */
private fun fetchFeedContentViaHttp(feedAddress: String): String {
    val connection = (URL(feedAddress).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = HTTP_TIMEOUT_MILLIS
        readTimeout = HTTP_TIMEOUT_MILLIS
    }
    try {
        if (connection.responseCode !in HTTP_SUCCESS_CODES) {
            throw IOException("HTTP status ${connection.responseCode}")
        }
        return connection.inputStream.bufferedReader().use { reader ->
            reader.readText()
        }
    } catch (error: IOException) {
        throw NewsLoadError.FeedUnreachable(error)
    } finally {
        connection.disconnect()
    }
}
