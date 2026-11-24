import Foundation

/// Maps the association's RSS 2.0 document onto news articles (FR-04, D-21).
///
/// The feed carries, per item: title, original link, stable identifier,
/// body text and publication date. Items without a title or a readable
/// publication date are skipped, so one malformed item never breaks the
/// whole list (AGENTS.md §8).
public enum RssNewsContentParser {
    /// Parses all feed items, newest first.
    ///
    /// - Parameter rssXml: The RSS document as text.
    /// - Returns: The parsed articles, newest first; empty when no item
    ///   is usable.
    public static func parseNewsArticles(fromRssXml rssXml: String) -> [NewsArticle] {
        guard let feedData = rssXml.data(using: .utf8) else {
            return []
        }
        let itemParser = RssItemParser()
        let xmlParser = XMLParser(data: feedData)
        xmlParser.delegate = itemParser
        xmlParser.parse()
        return itemParser.articles.sorted { first, second in
            first.publishedAt > second.publishedAt
        }
    }

    /// Converts an RFC 1123 publication date (for example
    /// "Mon, 23 Nov 2026 00:00:00 GMT") into the app's ISO-8601 date
    /// (yyyy-MM-dd), using the UTC calendar so the device time zone never
    /// shifts the date.
    ///
    /// - Parameter rssDate: The RFC 1123 date of the feed item.
    /// - Returns: The ISO date, or nil when the date is not readable.
    public static func isoDate(ofRssDate rssDate: String) -> String? {
        let rssFormatter = DateFormatter()
        rssFormatter.locale = Locale(identifier: "en_US_POSIX")
        rssFormatter.timeZone = TimeZone(identifier: "GMT")
        rssFormatter.dateFormat = "EEE, dd MMM yyyy HH:mm:ss zzz"
        guard let parsedDate = rssFormatter.date(
            from: rssDate.trimmingCharacters(in: .whitespacesAndNewlines)
        ) else {
            return nil
        }
        let isoFormatter = DateFormatter()
        isoFormatter.locale = Locale(identifier: "en_US_POSIX")
        isoFormatter.timeZone = TimeZone(identifier: "GMT")
        isoFormatter.dateFormat = "yyyy-MM-dd"
        return isoFormatter.string(from: parsedDate)
    }
}

/// Collects one news article per RSS item while the document is parsed.
///
/// Field text is accumulated only inside an ``item`` element, so the
/// channel-level elements (title, link, description) and the whitespace
/// between elements never leak into the first article.
private final class RssItemParser: NSObject, XMLParserDelegate {
    /// Whether the parser is inside an item element.
    private var isInsideItem = false

    /// The name of the tracked element whose text is being accumulated,
    /// or nil between elements.
    private var currentElementName: String?

    /// The accumulated text of the current item's title element.
    private var currentTitle = ""

    /// The accumulated text of the current item's link element.
    private var currentLink = ""

    /// The accumulated text of the current item's description element.
    private var currentDescription = ""

    /// The accumulated text of the current item's guid element.
    private var currentIdentifier = ""

    /// The accumulated text of the current item's pubDate element.
    private var currentPublicationDate = ""

    /// The articles parsed so far, in document order.
    private(set) var articles: [NewsArticle] = []

    /// The element opened; inside an item it switches the text
    /// accumulation target.
    func parser(
        _ parser: XMLParser,
        didStartElement elementName: String,
        namespaceURI: String?,
        qualifiedName: String?,
        attributes: [String: String]
    ) {
        if elementName == "item" {
            isInsideItem = true
        } else if isInsideItem {
            currentElementName = elementName
        }
    }

    /// The element closed; a closed item is mapped onto an article and
    /// the tracking of the closed element stops, so the whitespace
    /// between elements is never accumulated.
    func parser(
        _ parser: XMLParser,
        didEndElement elementName: String,
        namespaceURI: String?,
        qualifiedName: String?
    ) {
        guard isInsideItem else {
            return
        }
        if elementName == "item" {
            finishCurrentItem()
            isInsideItem = false
        }
        if elementName == currentElementName {
            currentElementName = nil
        }
    }

    /// The text inside the current tracked element, kept for the item
    /// fields; everything outside an item is ignored.
    func parser(_ parser: XMLParser, foundCharacters string: String) {
        guard isInsideItem, let elementName = currentElementName else {
            return
        }
        switch elementName {
        case "title":
            currentTitle += string
        case "link":
            currentLink += string
        case "description":
            currentDescription += string
        case "guid":
            currentIdentifier += string
        case "pubDate":
            currentPublicationDate += string
        default:
            return
        }
    }

    /// Builds one article from the accumulated item fields; items without
    /// a title or a readable date are skipped.
    private func finishCurrentItem() {
        defer {
            currentTitle = ""
            currentLink = ""
            currentDescription = ""
            currentIdentifier = ""
            currentPublicationDate = ""
        }
        let title = currentTitle.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !title.isEmpty,
              let publicationDate = RssNewsContentParser.isoDate(
                  ofRssDate: currentPublicationDate
              )
        else {
            return
        }
        let identifier =
            currentIdentifier.trimmingCharacters(in: .whitespacesAndNewlines)
            .isEmpty
            ? title
            : currentIdentifier.trimmingCharacters(in: .whitespacesAndNewlines)
        let link = currentLink.trimmingCharacters(in: .whitespacesAndNewlines)
        let body = currentDescription.trimmingCharacters(in: .whitespacesAndNewlines)
        articles.append(
            NewsArticle(
                identifier: identifier,
                title: title,
                publishedAt: publicationDate,
                body: body,
                originalArticleUrl: link.isEmpty ? nil : link
            )
        )
    }
}