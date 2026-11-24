import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the RSS content mapping (FR-04, D-21).
///
/// The fixture mirrors the document the association feed emits
/// (title, link, guid, description, pubDate per item).
@Suite
struct RssNewsContentParserTests {
    /// The feed document with two valid and one invalid item.
    private let rssDocument = """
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
    """

    /// Two usable items are parsed, newest first, the invalid one is
    /// skipped (FR-04, D-21).
    @Test
    func shouldParseUsableItemsNewestFirstAndSkipInvalidItems() {
        let articles = RssNewsContentParser.parseNewsArticles(fromRssXml: rssDocument)
        #expect(articles.map(\.identifier) == ["01JNEW", "01JOLD"])
    }

    /// Every field of the mapped article matches the feed item
    /// (FR-04, D-21).
    @Test
    func shouldMapEveryFieldOfTheFeedItem() {
        let articles = RssNewsContentParser.parseNewsArticles(fromRssXml: rssDocument)
        let newerArticle = articles.first
        #expect(newerArticle?.title == "Neuere Nachricht")
        #expect(newerArticle?.publishedAt == "2026-11-24")
        #expect(newerArticle?.body == "Kurzer Text & mehr „Anführerzeichen“.")
        #expect(newerArticle?.originalArticleUrl == "https://www.example.org/neu")
    }

    /// An item without a link maps to a nil original (FR-04, D-02).
    @Test
    func shouldMapItemsWithoutALinkToNilOriginals() {
        let articles = RssNewsContentParser.parseNewsArticles(fromRssXml: rssDocument)
        let olderArticle = articles.last
        #expect(olderArticle?.originalArticleUrl == nil)
        #expect(olderArticle?.publishedAt == "2026-11-23")
    }

    /// An item without a guid uses its title as the identifier
    /// (robustness, AGENTS.md §8).
    @Test
    func shouldFallBackToTheTitleWhenTheGuidIsMissing() {
        let documentWithoutGuid = """
        <?xml version="1.0" encoding="UTF-8"?>
        <rss version="2.0"><channel>
        <item>
          <title>Titel ohne Guid</title>
          <description>Text.</description>
          <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
        </item>
        </channel></rss>
        """
        let articles = RssNewsContentParser.parseNewsArticles(fromRssXml: documentWithoutGuid)
        #expect(articles.first?.identifier == "Titel ohne Guid")
    }

    /// An unreadable document yields no articles (robustness).
    @Test
    func shouldYieldNoArticlesForAnUnreadableDocument() {
        #expect(RssNewsContentParser.parseNewsArticles(fromRssXml: "").isEmpty)
        #expect(RssNewsContentParser.parseNewsArticles(fromRssXml: "keins-xml").isEmpty)
    }

    /// The RFC 1123 date maps to the UTC ISO date, independent of the
    /// device time zone (FR-04, D-21).
    @Test
    func shouldConvertRssDatesToIsoDates() {
        #expect(
            RssNewsContentParser.isoDate(ofRssDate: "Tue, 24 Nov 2026 00:00:00 GMT")
                == "2026-11-24"
        )
        #expect(
            RssNewsContentParser.isoDate(ofRssDate: "not a date") == nil
        )
    }
}