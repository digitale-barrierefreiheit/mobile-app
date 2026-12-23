package org.digitale_barrierefreiheit.mobile.app.data.rss

import com.sun.net.httpserver.HttpServer
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsLoadError
import java.net.InetSocketAddress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Specification of the default network call of the RSS repository
 * (FR-04, D-21).
 *
 * Runs the real default fetch of [RssNewsRepository] against a local
 * [HttpServer] on a loopback port, so the HTTP status mapping and the
 * body read are verified without an external network connection
 * (AGENTS.md §10: hermetic tests). The Robolectric runner provides the
 * Android framework the content parser needs
 * ([android.util.Xml]); the loopback HTTP call itself is plain JVM.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RssNewsRepositoryHttpTest {

    /**
     * The loopback feed server; a fresh instance per test keeps the
     * port assignment race-free.
     */
    private lateinit var feedServer: HttpServer

    /**
     * The HTTP status the loopback server answers with.
     */
    private var responseStatus = 200

    /**
     * The body the loopback server answers with.
     */
    private var responseBody = rssDocument

    /**
     * The feed address of the loopback server under test.
     */
    private val feedAddress: String
        get() = "http://127.0.0.1:${feedServer.address.port}/feed"

    /**
     * Starts the loopback feed server before each test.
     */
    @Before
    fun startLoopbackFeedServer() {
        feedServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        feedServer.createContext("/feed") { exchange ->
            val body = responseBody.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/rss+xml")
            exchange.sendResponseHeaders(responseStatus, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        feedServer.start()
    }

    /**
     * Stops the loopback feed server after each test.
     */
    @After
    fun stopLoopbackFeedServer() {
        feedServer.stop(0)
    }

    @Test
    fun `should deliver the parsed articles for a successful http download`() = runTest {
        val repository = RssNewsRepository(feedAddress = feedAddress)
        val newsContent = repository.loadNewsContent()
        assertEquals(listOf("01TEST"), newsContent.articles.map { it.identifier })
    }

    @Test
    fun `should throw feed unreachable for a non-success http status`() = runTest {
        responseStatus = 503
        val repository = RssNewsRepository(feedAddress = feedAddress)
        val error = runCatching { repository.loadNewsContent() }.exceptionOrNull()
        assertTrue(error is NewsLoadError.FeedUnreachable)
    }

    companion object {

        /**
         * The feed document with one valid item, served by the
         * loopback server.
         */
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
    }
}
