import Foundation

/// A news item displayed in the news list and detail screens (FR-04, D-21).
///
/// All text fields are in German. ``publishedAt`` is an ISO-8601 date
/// (yyyy-MM-dd) so that chronological sorting equals lexicographic
/// sorting. The content is delivered by the association's RSS feed
/// (D-21); ``originalArticleUrl`` points to the original article and is
/// opened in the external browser (decision D-02). It is nil when the
/// original cannot be linked (see docs/news-sources.md), in which case
/// the detail screen shows a "not linked" note instead.
public struct NewsArticle: Identifiable, Equatable, Hashable, Codable, Sendable {
    /// Stable identifier of the article within the app.
    public let identifier: String

    /// The stable identity used by `Identifiable` (aliases `identifier`).
    public var id: String { identifier }
    /// The German article title.
    public let title: String
    /// Publication date in ISO-8601 format (yyyy-MM-dd).
    public let publishedAt: String
    /// The full German article text shown in the detail screen.
    public let body: String
    /// Link to the original article, opened in the external browser;
    /// nil when the original cannot be linked.
    public let originalArticleUrl: String?

    /// Creates a news item with all fields (FR-04, D-21).
    ///
    /// - Parameters:
    ///   - identifier: Stable identifier of the article.
    ///   - title: German article title.
    ///   - publishedAt: Publication date in ISO-8601 format.
    ///   - body: Full German article text.
    ///   - originalArticleUrl: Link to the original article, or nil when
    ///     the original cannot be linked.
    public init(
        identifier: String,
        title: String,
        publishedAt: String,
        body: String,
        originalArticleUrl: String?
    ) {
        self.identifier = identifier
        self.title = title
        self.publishedAt = publishedAt
        self.body = body
        self.originalArticleUrl = originalArticleUrl
    }

    /// Whether [self] was published later than [other].
    ///
    /// The news list shows the newest items first (FR-04).
    public func isNewerThan(_ other: NewsArticle) -> Bool {
        publishedAt > other.publishedAt
    }
}
