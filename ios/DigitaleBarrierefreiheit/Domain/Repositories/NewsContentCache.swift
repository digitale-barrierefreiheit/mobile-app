/// Local cache of the last usable feed document (FR-04, D-24).
///
/// Stores the raw feed content on-device only; nothing leaves the
/// device (AGENTS.md §10). The cache lets the news list show the last
/// known content when the feed cannot be reached.
public protocol NewsContentCache: Sendable {
    /// The cached feed content, or nil when nothing was cached.
    func loadCachedFeedContent() -> String?

    /// Stores [feedContent] as the new cached feed content.
    func saveCachedFeedContent(_ feedContent: String)
}
