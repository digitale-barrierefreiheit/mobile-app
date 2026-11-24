import Foundation

/// News content from the association's RSS feed (FR-04, D-21, D-24).
///
/// Downloads the feed document and maps it through
/// ``RssNewsContentParser``. The feed address, the network call and the
/// content cache are injectable so unit tests stay hermetic (no network
/// access in CI). When the feed cannot be reached or is unreadable, the
/// repository falls back to the last cached feed document, so the list
/// keeps working offline. An empty feed without cache is treated as a
/// content error: a healthy association feed always carries items, so
/// the screen offers a retry instead of a silently empty list.
public struct RssNewsRepository: NewsRepository {
    /// The address of the association's RSS feed (D-21).
    public static let associationFeedAddress =
        "https://news.api.digitale-barrierefreiheit.org/rss"

    /// The network timeout of the feed download in seconds.
    ///
    /// The association feed is small; a longer window would leave the
    /// user staring at a loading state on a slow or broken connection
    /// (AGENTS.md §7.8).
    public static let feedRequestTimeout: TimeInterval = 15

    /// The RSS feed address of this repository.
    private let feedAddress: String

    /// The local cache of the last usable feed document (D-24).
    private let newsContentCache: NewsContentCache?

    /// Downloads the raw feed content for an address; injectable for
    /// hermetic tests.
    private let fetchFeedContent: @Sendable (String) async throws -> Data

    /// Creates the repository with its feed address, content cache and
    /// network call.
    ///
    /// - Parameters:
    ///   - feedAddress: The RSS feed address; defaults to the
    ///     association feed (D-21).
    ///   - newsContentCache: The offline fallback cache; defaults to no
    ///     cache, so the repository stays usable where nothing is
    ///     persisted (D-24).
    ///   - fetchFeedContent: Downloads the feed document; injectable so
    ///     unit tests stay hermetic.
    public init(
        feedAddress: String = RssNewsRepository.associationFeedAddress,
        newsContentCache: NewsContentCache? = nil,
        fetchFeedContent: @escaping @Sendable (String) async throws -> Data
    ) {
        self.feedAddress = feedAddress
        self.newsContentCache = newsContentCache
        self.fetchFeedContent = fetchFeedContent
    }

    /// Creates the repository with the system session download.
    ///
    /// Swift default arguments may not reference static methods of the
    /// same type, so the network call is injected in this separate
    /// initializer.
    ///
    /// - Parameters:
    ///   - feedAddress: The RSS feed address; defaults to the
    ///     association feed (D-21).
    ///   - newsContentCache: The offline fallback cache; defaults to no
    ///     cache (D-24).
    public init(
        feedAddress: String = RssNewsRepository.associationFeedAddress,
        newsContentCache: NewsContentCache? = nil
    ) {
        self.init(
            feedAddress: feedAddress,
            newsContentCache: newsContentCache,
            fetchFeedContent: RssNewsRepository.defaultFetchFeedContent
        )
    }

    /// Loads all news items, newest first (FR-04, D-21, D-24).
    ///
    /// Falls back to the cached feed document when the download fails
    /// or the fresh content is unreadable or empty.
    ///
    /// - Throws: ``NewsLoadError`` when neither the fresh feed nor the
    ///   cache can be evaluated.
    public func loadNewsArticles() async throws -> [NewsArticle] {
        let feedXml = try await resolveFeedXml()
        let articles = RssNewsContentParser.parseNewsArticles(fromRssXml: feedXml)
        guard !articles.isEmpty else {
            throw NewsLoadError.invalidFeedContent
        }
        return articles
    }

    /// Resolves the feed document: the fresh download, and on failure
    /// the cached document (D-24).
    ///
    /// - Throws: ``NewsLoadError/feedUnreachable`` when the download
    ///   fails and nothing is cached.
    private func resolveFeedXml() async throws -> String {
        do {
            let feedContent = try await fetchFeedContent(feedAddress)
            guard let freshFeedXml = String(data: feedContent, encoding: .utf8) else {
                throw NewsLoadError.invalidFeedContent
            }
            guard RssNewsContentParser.parseNewsArticles(fromRssXml: freshFeedXml).isEmpty else {
                newsContentCache?.saveCachedFeedContent(freshFeedXml)
                return freshFeedXml
            }
            if let cachedFeedXml = newsContentCache?.loadCachedFeedContent() {
                return cachedFeedXml
            }
            throw NewsLoadError.invalidFeedContent
        } catch is CancellationError {
            throw NewsLoadError.feedUnreachable
        } catch let error as NewsLoadError {
            if let cachedFeedXml = newsContentCache?.loadCachedFeedContent() {
                return cachedFeedXml
            }
            throw error
        } catch {
            if let cachedFeedXml = newsContentCache?.loadCachedFeedContent() {
                return cachedFeedXml
            }
            throw NewsLoadError.feedUnreachable
        }
    }

    /// The default network call: system session with a bounded timeout,
    /// requires an HTTP 2xx status, throws
    /// ``NewsLoadError/feedUnreachable`` otherwise.
    ///
    /// Internal so it can serve as the default fetch of the
    /// initializer.
    static func defaultFetchFeedContent(from feedAddress: String) async throws -> Data {
        guard let feedUrl = URL(string: feedAddress) else {
            throw NewsLoadError.feedUnreachable
        }
        let feedRequest = URLRequest(
            url: feedUrl,
            timeoutInterval: RssNewsRepository.feedRequestTimeout
        )
        let (data, response) = try await URLSession.shared.data(for: feedRequest)
        guard let httpResponse = response as? HTTPURLResponse,
              (200..<300).contains(httpResponse.statusCode)
        else {
            throw NewsLoadError.feedUnreachable
        }
        return data
    }
}
