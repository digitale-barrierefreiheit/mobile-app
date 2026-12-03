package org.digitale_barrierefreiheit.mobile.app.data.rss

import android.util.Xml
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.StringReader
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Maps the association's RSS 2.0 document onto news articles
 * (FR-04, D-21).
 *
 * The feed carries, per item: title, original link, stable identifier,
 * body text and publication date. Items without a title or a readable
 * publication date are skipped, so one malformed item never breaks the
 * whole list (AGENTS.md §8).
 */
object RssNewsContentParser {

    /** RFC 1123 date pattern of the feed's pubDate element. */
    private const val RSS_DATE_PATTERN = "EEE, dd MMM yyyy HH:mm:ss zzz"

    /** ISO-8601 date pattern of the app's stored dates. */
    private const val ISO_DATE_PATTERN = "yyyy-MM-dd"

    /**
     * Parses all feed items, newest first.
     *
     * @param rssXml The RSS document as text.
     * @return The parsed articles, newest first; empty when no item is
     *   usable.
     */
    fun parseNewsArticles(rssXml: String): List<NewsArticle> {
        return try {
            parseReadableXml(rssXml)
        } catch (malformedDocument: XmlPullParserException) {
            emptyList()
        }
    }

    /**
     * Runs the pull parser over a readable XML document and collects
     * all usable items.
     */
    private fun parseReadableXml(rssXml: String): List<NewsArticle> {
        val parser = Xml.newPullParser()
        parser.setInput(StringReader(rssXml))
        val articles = mutableListOf<NewsArticle>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == ITEM_TAG) {
                val article = parseItem(parser)
                if (article != null) articles.add(article)
            }
            event = parser.next()
        }
        return articles.sortedWith(compareByDescending(NewsArticle::publishedAt))
    }

    /**
     * Reads the fields of one item and maps them onto an article.
     *
     * @return The article, or null when the item has no title or no
     *   readable publication date.
     */
    private fun parseItem(parser: XmlPullParser): NewsArticle? {
        var title = ""
        var link: String? = null
        var identifier: String? = null
        var description: String? = null
        var publicationDate: String? = null
        var event = parser.next()
        while (event != XmlPullParser.END_DOCUMENT
            && !(event == XmlPullParser.END_TAG && parser.name == ITEM_TAG)
        ) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    TITLE_TAG -> title = parser.nextText().trim()
                    LINK_TAG -> link = parser.nextText().trim()
                    GUID_TAG -> identifier = parser.nextText().trim()
                    DESCRIPTION_TAG -> description = parser.nextText().trim()
                    PUB_DATE_TAG -> publicationDate = parser.nextText().trim()
                }
            }
            event = parser.next()
        }
        val isoDate = isoDateOfRssDate(publicationDate) ?: return null
        if (title.isEmpty()) return null
        return NewsArticle(
            identifier = identifier?.takeIf { it.isNotEmpty() } ?: title,
            title = title,
            publishedAt = isoDate,
            body = description.orEmpty(),
            originalArticleUrl = link?.takeIf { it.isNotEmpty() },
        )
    }

    private const val ITEM_TAG = "item"

    private const val TITLE_TAG = "title"

    private const val LINK_TAG = "link"

    private const val GUID_TAG = "guid"

    private const val DESCRIPTION_TAG = "description"

    private const val PUB_DATE_TAG = "pubDate"

    /**
     * Converts an RFC 1123 publication date (for example
     * "Mon, 23 Nov 2026 00:00:00 GMT") into the app's ISO-8601 date
     * (yyyy-MM-dd), using the GMT zone so the device time zone never
     * shifts the date.
     *
     * The formatters are created per call because SimpleDateFormat is
     * not thread-safe and parsing runs on [kotlinx.coroutines.Dispatchers.IO],
     * where concurrent loads must not share mutable state.
     *
     * @param rssDate The RFC 1123 date of the feed item.
     * @return The ISO date, or null when the date is not readable.
     */
    fun isoDateOfRssDate(rssDate: String?): String? {
        val date = rssDate ?: return null
        val rssDateFormat = SimpleDateFormat(RSS_DATE_PATTERN, Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("GMT")
        }
        val isoDateFormat = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("GMT")
        }
        return try {
            rssDateFormat.parse(date)?.let { isoDateFormat.format(it) }
        } catch (unparseableDate: ParseException) {
            null
        }
    }
}
