package org.digitale_barrierefreiheit.mobile.app.data.rss

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Specification of the RSS content mapping (FR-04, D-21).
 *
 * The fixture mirrors the document the association feed emits
 * (title, link, guid, description, pubDate per item).
 */
@RunWith(RobolectricTestRunner::class)
class RssNewsContentParserTest {

    private val rssDocument = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0">
  <channel>
    <title>Digitale Barrierefreiheit - News</title>
    <link>http://news.api.digitale-barrierefreiheit.org</link>
    <description>Neuigkeiten zur digitalen Barrierefreiheit</description>
    <lastBuildDate>Mon, 23 Nov 2026 16:52:35 GMT</lastBuildDate>
    <item>
      <title>Neuere Nachricht</title>
      <link>https://www.example.org/neu</link>
      <guid isPermaLink="false">01JNEW</guid>
      <description>Kurzer Text &amp; mehr „Anführerzeichen“.</description>
      <pubDate>Tue, 24 Nov 2026 00:00:00 GMT</pubDate>
    </item>
    <item>
      <title>Ältere Nachricht</title>
      <guid isPermaLink="false">01JOLD</guid>
      <description>Text ohne Link.</description>
      <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
    </item>
    <item>
      <title>Ungültige Nachricht ohne Datum</title>
      <description>Fehlendes Datum.</description>
    </item>
  </channel>
</rss>
    """.trimIndent()

    @Test
    fun `should parse usable items newest first and skip invalid items`() {
        val articles = RssNewsContentParser.parseNewsArticles(rssDocument)
        assertEquals(listOf("01JNEW", "01JOLD"), articles.map { it.identifier })
    }

    @Test
    fun `should map every field of the feed item`() {
        val article = RssNewsContentParser.parseNewsArticles(rssDocument).first()
        assertEquals("Neuere Nachricht", article.title)
        assertEquals("2026-11-24", article.publishedAt)
        assertEquals("Kurzer Text & mehr „Anführerzeichen“.", article.body)
        assertEquals("https://www.example.org/neu", article.originalArticleUrl)
    }

    @Test
    fun `should map items without a link to nil originals`() {
        val article = RssNewsContentParser.parseNewsArticles(rssDocument).last()
        assertNull(article.originalArticleUrl)
        assertEquals("2026-11-23", article.publishedAt)
    }

    @Test
    fun `should fall back to the title when the guid is missing`() {
        val document = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel>
<item>
  <title>Titel ohne Guid</title>
  <description>Text.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
</channel></rss>
        """.trimIndent()
        val article = RssNewsContentParser.parseNewsArticles(document).first()
        assertEquals("Titel ohne Guid", article.identifier)
    }

    @Test
    fun `should yield no articles for an unreadable document`() {
        assertEquals(0, RssNewsContentParser.parseNewsArticles("").size)
        assertEquals(0, RssNewsContentParser.parseNewsArticles("keins-xml").size)
    }

    @Test
    fun `should convert rss dates to iso dates`() {
        assertEquals(
            "2026-11-24",
            RssNewsContentParser.isoDateOfRssDate("Tue, 24 Nov 2026 00:00:00 GMT"),
        )
        assertNull(RssNewsContentParser.isoDateOfRssDate("not a date"))
        assertNull(RssNewsContentParser.isoDateOfRssDate(null))
    }

    @Test
    fun `should read cdata descriptions as text`() {
        val document = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel>
<item>
  <title>CDATA Nachricht</title>
  <guid isPermaLink="false">01CDATA</guid>
  <description><![CDATA[Text & <b>markierung</b>]]></description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
</channel></rss>
        """.trimIndent()
        val article = RssNewsContentParser.parseNewsArticles(document).first()
        assertEquals("Text & <b>markierung</b>", article.body)
    }

    @Test
    fun `should skip items with an empty title`() {
        val document = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel>
<item>
  <title> </title>
  <guid isPermaLink="false">01EMPTY</guid>
  <description>Leerer Titel.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
<item>
  <title>Gültige Nachricht</title>
  <guid isPermaLink="false">01VALID</guid>
  <description>Text.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
</channel></rss>
        """.trimIndent()
        val articles = RssNewsContentParser.parseNewsArticles(document)
        assertEquals(listOf("01VALID"), articles.map { it.identifier })
    }

    @Test
    fun `should keep both items with equal publication dates in feed order`() {
        val document = """
<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel>
<item>
  <title>Erste Nachricht</title>
  <guid isPermaLink="false">01SAME</guid>
  <description>Text.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
<item>
  <title>Zweite Nachricht</title>
  <guid isPermaLink="false">02SAME</guid>
  <description>Text.</description>
  <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
</item>
</channel></rss>
        """.trimIndent()
        val articles = RssNewsContentParser.parseNewsArticles(document)
        assertEquals(listOf("01SAME", "02SAME"), articles.map { it.identifier })
    }
}