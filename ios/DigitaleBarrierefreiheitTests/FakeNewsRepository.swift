import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NewsRepository` for unit tests.
///
/// Answers every load with the next prepared outcome, and with the last
/// one from then on. It records the number of loads and can hold a load in
/// flight, so tests can verify the presentation layer against the seam
/// (FR-04, AGENTS.md §5.1).
final class FakeNewsRepository: NewsRepository, @unchecked Sendable {
    /// What the loads deliver, one after the other.
    private let outcomes: [Result<NewsContent, NewsLoadError>]

    /// The gates holding the individual loads in flight.
    private var loadGates: [Int: LoadGate] = [:]

    /// The number of `loadNewsContent` calls.
    private(set) var loadCount = 0

    /// Creates the fake.
    ///
    /// - Parameter outcomes: What the loads deliver, one after the other;
    ///   the last outcome also answers all further loads.
    init(outcomes: [Result<NewsContent, NewsLoadError>]) {
        self.outcomes = outcomes
    }

    /// Creates a fake that delivers the same articles on every load.
    ///
    /// - Parameter articles: The articles to deliver.
    convenience init(articles: [NewsArticle]) {
        self.init(outcomes: [.success(NewsContent(articles: articles))])
    }

    /// Holds a load in flight until the returned gate opens (FR-04).
    ///
    /// - Parameter loadNumber: The load to hold, counted from one.
    @MainActor
    func gate(forLoad loadNumber: Int) -> LoadGate {
        let gate = LoadGate()
        loadGates[loadNumber] = gate
        return gate
    }

    /// Delivers the next prepared outcome.
    func loadNewsContent() async throws -> NewsContent {
        loadCount += 1
        let outcome = outcomes[min(loadCount, outcomes.count) - 1]
        await loadGates[loadCount]?.waitForOpening()
        return try outcome.get()
    }
}
