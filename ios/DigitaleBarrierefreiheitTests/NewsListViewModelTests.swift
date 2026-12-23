import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the news list model (FR-04, D-21).
///
/// The model loads the content through the `NewsRepository` seam, keeps
/// the repository order (newest first) and offers a retry after a
/// failure. A refresh keeps the loaded articles visible, and exactly one
/// status says what is happening with the content (FR-07, D-24, D-47).
@MainActor
@Suite
struct NewsListViewModelTests {
    /// The content that the feed delivers in most tests.
    private let newsContent = NewsContent(articles: SampleNewsArticle.newestFirst)

    /// The model loads the articles from the repository (FR-04).
    @Test
    func shouldLoadArticlesFromRepository() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let viewModel = makeViewModel(newsRepository)
        #expect(viewModel.status == .loading)
        await viewModel.reaches(.upToDate)
        #expect(viewModel.articles == SampleNewsArticle.newestFirst)
        #expect(newsRepository.loadCount == 1)
    }

    /// The model keeps the repository order untouched (FR-04).
    @Test
    func shouldKeepRepositoryOrder() async {
        let articles = [SampleNewsArticle.unlinked, SampleNewsArticle.linked]
        let viewModel = makeViewModel(FakeNewsRepository(articles: articles))
        await viewModel.reaches(.upToDate)
        #expect(viewModel.articles == articles)
    }

    /// Stored news never appear as fresh ones (FR-04, D-24).
    @Test
    func shouldSayThatTheArticlesAreTheLastKnownOnes() async {
        let storedContent = NewsContent(
            articles: SampleNewsArticle.newestFirst,
            isLastKnownState: true
        )
        let viewModel = makeViewModel(FakeNewsRepository(outcomes: [.success(storedContent)]))
        await viewModel.reaches(.lastKnownState)
        #expect(viewModel.articles == SampleNewsArticle.newestFirst)
    }

    /// A repository failure leads to the failed state (FR-04, §8).
    @Test
    func shouldReportAFailureWhenNothingCanBeLoaded() async {
        let viewModel = makeViewModel(FakeNewsRepository(outcomes: [.failure(.feedUnreachable)]))
        await viewModel.reaches(.loadFailed)
        #expect(viewModel.articles.isEmpty)
        #expect(viewModel.canRefresh == false)
    }

    /// The retry action shows the progress at once, loads the content
    /// again and says that it has arrived (FR-04, FR-07).
    @Test
    func shouldReloadTheContentOnRetry() async {
        let newsRepository = FakeNewsRepository(
            outcomes: [.failure(.feedUnreachable), .success(newsContent)]
        )
        let viewModel = makeViewModel(newsRepository)
        await viewModel.reaches(.loadFailed)
        viewModel.retryLoadingNewsArticles()
        #expect(viewModel.status == .loading)
        await viewModel.reaches(.refreshed)
        #expect(viewModel.articles == SampleNewsArticle.newestFirst)
        #expect(newsRepository.loadCount == 2)
    }

    /// A retry that fails as well leads back to the failed state (FR-04).
    @Test
    func shouldReportAFailedRetry() async {
        let viewModel = makeViewModel(FakeNewsRepository(outcomes: [.failure(.feedUnreachable)]))
        await viewModel.reaches(.loadFailed)
        viewModel.retryLoadingNewsArticles()
        #expect(viewModel.status == .loading)
        await viewModel.reaches(.loadFailed)
    }

    /// A refresh keeps the loaded articles visible while it runs, and a
    /// second one is ignored meanwhile (FR-04).
    @Test
    func shouldKeepTheArticlesWhileOneRefreshIsInFlight() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let refreshGate = newsRepository.gate(forLoad: 2)
        let viewModel = makeViewModel(newsRepository)
        await viewModel.reaches(.upToDate)
        #expect(viewModel.canRefresh)
        let refresh = Task { await viewModel.refreshNewsArticles() }
        await viewModel.reaches(.refreshing)
        #expect(viewModel.articles == SampleNewsArticle.newestFirst)
        #expect(viewModel.canRefresh == false)
        await viewModel.refreshNewsArticles()
        #expect(viewModel.status == .refreshing)
        refreshGate.open()
        await refresh.value
        #expect(viewModel.status == .refreshed)
        #expect(newsRepository.loadCount == 2)
    }

    /// A successful refresh replaces the content with the new items
    /// (FR-04).
    @Test
    func shouldReplaceTheArticlesWhenTheRefreshSucceeds() async {
        let newContent = NewsContent(articles: [SampleNewsArticle.linked])
        let viewModel = makeViewModel(
            FakeNewsRepository(outcomes: [.success(newsContent), .success(newContent)])
        )
        await viewModel.reaches(.upToDate)
        await viewModel.refreshNewsArticles()
        #expect(viewModel.status == .refreshed)
        #expect(viewModel.articles == [SampleNewsArticle.linked])
    }

    /// A failed refresh keeps the articles and says that they are the last
    /// known ones (FR-04, D-24, §8).
    @Test
    func shouldKeepTheArticlesWhenTheRefreshFails() async {
        let viewModel = makeViewModel(
            FakeNewsRepository(outcomes: [.success(newsContent), .failure(.feedUnreachable)])
        )
        await viewModel.reaches(.upToDate)
        await viewModel.refreshNewsArticles()
        #expect(viewModel.status == .lastKnownState)
        #expect(viewModel.articles == SampleNewsArticle.newestFirst)
        #expect(viewModel.canRefresh)
    }

    /// The system cancels the task of the pulling gesture when the list
    /// changes; the refresh goes on nevertheless (FR-04, D-42).
    @Test
    func shouldFinishTheRefreshWhenTheGestureIsCancelled() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let refreshGate = newsRepository.gate(forLoad: 2)
        let viewModel = makeViewModel(newsRepository)
        await viewModel.reaches(.upToDate)
        let gesture = Task { await viewModel.refreshNewsArticles() }
        await viewModel.reaches(.refreshing)
        gesture.cancel()
        refreshGate.open()
        await viewModel.reaches(.refreshed)
    }

    /// A refresh is ignored while the first load is still running (FR-04).
    @Test
    func shouldIgnoreARefreshWhileTheFirstLoadIsInFlight() async {
        let newsRepository = FakeNewsRepository(articles: SampleNewsArticle.newestFirst)
        let firstLoadGate = newsRepository.gate(forLoad: 1)
        let viewModel = makeViewModel(newsRepository)
        await viewModel.refreshNewsArticles()
        #expect(viewModel.status == .loading)
        firstLoadGate.open()
        await viewModel.reaches(.upToDate)
        #expect(newsRepository.loadCount == 1)
    }

    /// A refresh is ignored when no content is loaded (FR-04).
    @Test
    func shouldIgnoreARefreshWhenNoContentIsLoaded() async {
        let newsRepository = FakeNewsRepository(outcomes: [.failure(.feedUnreachable)])
        let viewModel = makeViewModel(newsRepository)
        await viewModel.reaches(.loadFailed)
        await viewModel.refreshNewsArticles()
        #expect(viewModel.status == .loadFailed)
        #expect(newsRepository.loadCount == 1)
    }

    /// The message about the progress stays long enough to be noticed,
    /// also when the attempt fails at once (FR-07, D-47).
    @Test
    func shouldShowTheProgressLongEnoughToBeNoticed() async {
        let leastProgressTime = Duration.milliseconds(200)
        let viewModel = NewsListViewModel(
            newsRepository: FakeNewsRepository(articles: SampleNewsArticle.newestFirst),
            leastProgressTime: leastProgressTime
        )
        await viewModel.reaches(.upToDate)
        let duration = await ContinuousClock().measure {
            await viewModel.refreshNewsArticles()
        }
        #expect(duration >= leastProgressTime)
        #expect(NewsListViewModel.usualLeastProgressTime == .milliseconds(500))
    }

    /// Creates the model under test, which does not wait for anybody to
    /// notice its progress.
    private func makeViewModel(_ newsRepository: FakeNewsRepository) -> NewsListViewModel {
        NewsListViewModel(newsRepository: newsRepository, leastProgressTime: .zero)
    }
}

/// Specification of what the news list says about its content (FR-07).
@Suite
struct NewsListStatusTests {
    /// Every status has its own words; only a list that is up to date has
    /// nothing to say (FR-07, D-47).
    @Test
    func shouldTellEveryStatusExceptUpToDateInWords() {
        let messages = NewsListStatus.allCases.compactMap(\.message)
        #expect(NewsListStatus.upToDate.message == nil)
        #expect(Set(messages).count == NewsListStatus.allCases.count - 1)
        #expect(messages.allSatisfy { $0.contains("Nachrichten") })
    }
}

/// Test helper waiting for the expected status.
@MainActor
private extension NewsListViewModel {
    /// Waits until the list has the given status.
    ///
    /// - Parameter expectedStatus: The status to wait for.
    func reaches(_ expectedStatus: NewsListStatus) async {
        let deadline = ContinuousClock.now + .seconds(5)
        while status != expectedStatus {
            guard ContinuousClock.now < deadline else {
                Issue.record("The list stays \(status) instead of \(expectedStatus).")
                return
            }
            try? await Task.sleep(for: .milliseconds(5))
        }
    }
}
