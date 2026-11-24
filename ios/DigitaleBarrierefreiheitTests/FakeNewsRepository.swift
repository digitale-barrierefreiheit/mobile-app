import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NewsRepository` for unit tests.
///
/// Delivers a configurable article list, records the number of loads
/// and can simulate a load failure, so tests can verify the
/// presentation layer against the seam (FR-04, AGENTS.md §5.1).
final class FakeNewsRepository: NewsRepository, @unchecked Sendable {
    /// The articles the fake delivers.
    private let articles: [NewsArticle]

    /// The error the fake throws on every load, when set.
    private let loadError: NewsLoadError?

    /// The number of `loadNewsArticles` calls.
    private(set) var loadCount = 0

    /// Creates the fake with a fixed article list.
    ///
    /// - Parameters:
    ///   - articles: The articles to deliver.
    ///   - loadError: Error to throw on every load, or nil for success.
    init(
        articles: [NewsArticle] = [],
        loadError: NewsLoadError? = nil
    ) {
        self.articles = articles
        self.loadError = loadError
    }

    /// All available news items, newest first.
    func loadNewsArticles() async throws -> [NewsArticle] {
        loadCount += 1
        if let loadError {
            throw loadError
        }
        return articles
    }
}