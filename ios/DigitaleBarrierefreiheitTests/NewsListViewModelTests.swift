import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the news list model (FR-04, D-21).
///
/// The model loads the content through the `NewsRepository` seam, keeps
/// the repository order (newest first) and offers a retry after a
/// failure.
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