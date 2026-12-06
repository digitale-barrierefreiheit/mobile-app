import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NewsRepository` for unit tests.
///
/// Delivers a configurable article list, records the number of loads
/// and can simulate a load failure, so tests can verify the
/// presentation layer against the seam (FR-04, AGENTS.md §5.1).
/// `loadDelay` keeps a load in flight for a test-controlled span so
/// in-flight states can be observed (FR-04).
final class FakeNewsRepository: NewsRepository, @unchecked Sendable {
    /// The articles the fake delivers.
    private let articles: [NewsArticle]

    /// The error the fake throws on every load, when set.
    private let loadError: NewsLoadError?

    /// The span every load takes before it delivers content.
    private let loadDelay: Duration

    /// The number of `loadNewsArticles` calls.
    private(set) var loadCount = 0

    /// Creates the fake with a fixed article list.
    ///
    /// - Parameters:
    ///   - articles: The articles to deliver.
    ///   - loadError: Error to throw on every load, or nil for success.
    ///   - loadDelay: Span to wait before every load delivers content.
    init(
        articles: [NewsArticle] = [],
        loadError: NewsLoadError? = nil,
        loadDelay: Duration = .zero
    ) {
        self.articles = articles
        self.loadError = loadError
        self.loadDelay = loadDelay
    }

    /// All available news items, newest first.
    func loadNewsArticles() async throws -> [NewsArticle] {
        loadCount += 1
        if loadDelay > .zero {
            try? await Task.sleep(for: loadDelay)
        }
        if let loadError {
            throw loadError
        }
        return articles
    }
}