import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the news list model (FR-04, D-21).
///
/// The model loads the content through the `NewsRepository` seam, keeps
/// the repository order (newest first) and offers a retry after a
/// failure. A refresh keeps the loaded articles visible and reports its
/// outcome separately (FR-04, FR-07).
@MainActor
@Suite
struct NewsListViewModelTests {
    /// The model loads the articles from the repository (FR-04).
    @Test
    func shouldLoadArticlesFromRepository() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        #expect(viewModel.contentState == .loaded(SampleNewsArticle.newestFirst))
        #expect(newsRepository.loadCount == 1)
    }

    /// The model keeps the repository order untouched (FR-04).
    @Test
    func shouldKeepRepositoryOrder() async {
        let articles = [
            SampleNewsArticle.unlinked,
            SampleNewsArticle.linked,
        ]
        let viewModel = NewsListViewModel(newsRepository: FakeNewsRepository(articles: articles))
        await viewModel.showsLoadedState()
        #expect(viewModel.contentState == .loaded(articles))
    }

    /// A repository failure leads to the failed state (FR-04, §8).
    @Test
    func shouldShowFailedStateWhenTheRepositoryFails() async {
        let viewModel = NewsListViewModel(
            newsRepository: FakeNewsRepository(loadError: .feedUnreachable)
        )
        await viewModel.showsFailedState()
        #expect(viewModel.contentState == .failed)
        #expect(viewModel.articles.isEmpty)
    }

    /// The retry action loads the content again (FR-04).
    @Test
    func shouldReloadTheContentOnRetry() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        viewModel.loadNewsArticles()
        await viewModel.showsLoadingState()
        await viewModel.showsLoadedState()
        #expect(newsRepository.loadCount == 2)
        #expect(viewModel.contentState == .loaded(SampleNewsArticle.newestFirst))
    }

    /// A refresh keeps the loaded articles visible while it runs (FR-04).
    @Test
    func shouldKeepTheLoadedArticlesWhileTheRefreshIsInFlight() async {
        let newsRepository = GatedNewsRepository(articles: SampleNewsArticle.newestFirst)
        let refreshGate = newsRepository.gate(forCall: 2)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        viewModel.refreshNewsArticles()
        #expect(viewModel.isRefreshing)
        #expect(viewModel.hasRefreshFailed == false)
        #expect(viewModel.contentState == .loaded(SampleNewsArticle.newestFirst))
        refreshGate.open()
        await viewModel.showsRefreshFinishedState()
        #expect(viewModel.isRefreshing == false)
        #expect(newsRepository.loadCount == 2)
    }

    /// A successful refresh replaces the content with the new items (FR-04).
    @Test
    func shouldReplaceTheArticlesWhenTheRefreshSucceeds() async {
        let newsRepository = TwoLoadNewsRepository(
            firstArticles: SampleNewsArticle.newestFirst,
            secondArticles: [SampleNewsArticle.linked]
        )
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        viewModel.refreshNewsArticles()
        await viewModel.showsRefreshFinishedState()
        #expect(newsRepository.loadCount == 2)
        #expect(viewModel.contentState == .loaded([SampleNewsArticle.linked]))
    }

    /// A failed refresh keeps the articles and reports the failure (FR-04, §8).
    @Test
    func shouldKeepTheArticlesAndReportTheFailureWhenTheRefreshFails() async {
        let newsRepository = FailingRefreshNewsRepository(
            articles: SampleNewsArticle.newestFirst
        )
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        viewModel.refreshNewsArticles()
        await viewModel.showsRefreshFinishedState()
        #expect(viewModel.isRefreshing == false)
        #expect(viewModel.hasRefreshFailed)
        #expect(viewModel.contentState == .loaded(SampleNewsArticle.newestFirst))
        #expect(newsRepository.loadCount == 2)
    }

    /// A refresh is ignored while the initial load is still running (FR-04).
    @Test
    func shouldIgnoreARefreshWhileTheInitialLoadIsInFlight() async {
        let newsRepository = GatedNewsRepository(articles: SampleNewsArticle.newestFirst)
        let initialLoadGate = newsRepository.gate(forCall: 1)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        viewModel.refreshNewsArticles()
        #expect(viewModel.isRefreshing == false)
        #expect(viewModel.contentState == .loading)
        initialLoadGate.open()
        await viewModel.showsLoadedState()
        #expect(newsRepository.loadCount == 1)
    }

    /// A second refresh is ignored while one is already running (FR-04).
    @Test
    func shouldIgnoreASecondRefreshWhileOneIsRunning() async {
        let newsRepository = GatedNewsRepository(articles: SampleNewsArticle.newestFirst)
        let refreshGate = newsRepository.gate(forCall: 2)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsLoadedState()
        viewModel.refreshNewsArticles()
        viewModel.refreshNewsArticles()
        #expect(viewModel.isRefreshing)
        refreshGate.open()
        await viewModel.showsRefreshFinishedState()
        #expect(newsRepository.loadCount == 2)
    }

    /// A refresh is ignored when no content is loaded yet (FR-04).
    @Test
    func shouldIgnoreARefreshWhenNoContentIsLoaded() async {
        let newsRepository = FakeNewsRepository(loadError: .feedUnreachable)
        let viewModel = NewsListViewModel(newsRepository: newsRepository)
        await viewModel.showsFailedState()
        viewModel.refreshNewsArticles()
        #expect(viewModel.isRefreshing == false)
        #expect(viewModel.hasRefreshFailed == false)
        #expect(newsRepository.loadCount == 1)
    }
}

/// A repository that delivers two different article lists, newest first
/// on the first load and the updated items on the refresh (FR-04).
final class TwoLoadNewsRepository: NewsRepository, @unchecked Sendable {
    /// The articles of the first load.
    private let firstArticles: [NewsArticle]

    /// The articles of the refresh.
    private let secondArticles: [NewsArticle]

    /// The number of `loadNewsArticles` calls.
    private(set) var loadCount = 0

    /// Creates the fake with two article lists.
    ///
    /// - Parameters:
    ///   - firstArticles: Articles of the first load.
    ///   - secondArticles: Articles of the refresh.
    init(firstArticles: [NewsArticle], secondArticles: [NewsArticle]) {
        self.firstArticles = firstArticles
        self.secondArticles = secondArticles
    }

    /// All available news items, newest first.
    func loadNewsArticles() async throws -> [NewsArticle] {
        loadCount += 1
        return loadCount == 1 ? firstArticles : secondArticles
    }
}

/// A repository whose first load succeeds and whose refresh fails, so the
/// refresh-failure state can be verified (FR-04, §8).
final class FailingRefreshNewsRepository: NewsRepository, @unchecked Sendable {
    /// The articles of the first load.
    private let articles: [NewsArticle]

    /// The number of `loadNewsArticles` calls.
    private(set) var loadCount = 0

    /// Creates the fake with the initial article list.
    ///
    /// - Parameter articles: Articles of the first load.
    init(articles: [NewsArticle]) {
        self.articles = articles
    }

    /// All available news items, newest first.
    func loadNewsArticles() async throws -> [NewsArticle] {
        loadCount += 1
        if loadCount == 1 {
            return articles
        }
        throw NewsLoadError.feedUnreachable
    }
}

/// A one-shot gate holding a repository load in flight until the test
/// opens it, so in-flight states can be observed deterministically
/// (FR-04).
///
/// Opening the gate before the load waits on it is safe: the waiting
/// load is then let through immediately.
final class LoadGate: @unchecked Sendable {
    /// Whether the gate lets loads through.
    private var isOpen = false

    /// The load currently waiting at the gate.
    private var waitingLoad: CheckedContinuation<Void, Never>?

    /// Keeps the calling load in flight until the gate is opened (FR-04).
    func waitForOpening() async {
        guard !isOpen else {
            return
        }
        await withCheckedContinuation { continuation in
            waitingLoad = continuation
            if isOpen {
                waitingLoad = nil
                continuation.resume()
            }
        }
    }

    /// Lets the waiting load through; calling it twice is harmless (FR-04).
    func open() {
        isOpen = true
        waitingLoad?.resume()
        waitingLoad = nil
    }
}

/// A repository whose selected loads can be held in flight through
/// per-call gates, so in-flight states can be observed deterministically
/// (FR-04).
final class GatedNewsRepository: NewsRepository, @unchecked Sendable {
    /// The articles the repository delivers.
    private let articles: [NewsArticle]

    /// The error the repository throws on every load, when set.
    private let loadError: NewsLoadError?

    /// The gates holding the individual loads in flight.
    private var loadGates: [Int: LoadGate] = [:]

    /// The number of `loadNewsArticles` calls.
    private(set) var loadCount = 0

    /// Creates the repository with a fixed article list.
    ///
    /// - Parameters:
    ///   - articles: The articles to deliver.
    ///   - loadError: Error to throw on every load, or nil for success.
    init(articles: [NewsArticle] = [], loadError: NewsLoadError? = nil) {
        self.articles = articles
        self.loadError = loadError
    }

    /// The gate keeping the given `loadNewsArticles` call in flight (FR-04).
    ///
    /// - Parameter callNumber: The call number to hold in flight.
    func gate(forCall callNumber: Int) -> LoadGate {
        let gate = LoadGate()
        loadGates[callNumber] = gate
        return gate
    }

    /// All available news items, newest first.
    func loadNewsArticles() async throws -> [NewsArticle] {
        loadCount += 1
        if let gate = loadGates[loadCount] {
            await gate.waitForOpening()
        }
        if let loadError {
            throw loadError
        }
        return articles
    }
}

/// Test helpers waiting for the expected content state.
@MainActor
private extension NewsListViewModel {
    /// Waits until the content state is loaded.
    func showsLoadedState() async {
        await waitFor { if case .loaded = self.contentState { return true }; return false }
    }

    /// Waits until the content state is loading.
    func showsLoadingState() async {
        await waitFor { self.contentState == .loading }
    }

    /// Waits until the content state is failed.
    func showsFailedState() async {
        await waitFor { self.contentState == .failed }
    }

    /// Waits until a refresh is no longer in flight (FR-04).
    func showsRefreshFinishedState() async {
        await waitFor { self.isRefreshing == false }
    }

    /// Polls a condition until it holds or the test deadline is hit.
    func waitFor(_ condition: @MainActor () -> Bool) async {
        let deadline = Date.now.addingTimeInterval(5)
        while !condition() {
            if Date.now > deadline {
                Issue.record("The expected content state was not reached in time.")
                return
            }
            try? await Task.sleep(for: .milliseconds(20))
        }
    }
}