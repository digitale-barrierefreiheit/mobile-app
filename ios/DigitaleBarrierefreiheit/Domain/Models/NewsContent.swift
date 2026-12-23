/// The news items together with how current they are (FR-04, D-24).
///
/// The presentation never shows stored news as fresher than they are, so
/// it has to know where the items come from.
public struct NewsContent: Equatable, Sendable {
    /// The news items, newest first.
    public let articles: [NewsArticle]

    /// Whether the feed could not deliver anything, so the items come from
    /// the last successful download.
    public let isLastKnownState: Bool

    /// Creates the content.
    ///
    /// - Parameters:
    ///   - articles: The news items, newest first.
    ///   - isLastKnownState: Whether the items come from the last
    ///     successful download.
    public init(articles: [NewsArticle], isLastKnownState: Bool = false) {
        self.articles = articles
        self.isLastKnownState = isLastKnownState
    }
}
