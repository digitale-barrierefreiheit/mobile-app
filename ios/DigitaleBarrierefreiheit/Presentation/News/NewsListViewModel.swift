import Observation

/// View model of the news list (FR-04, D-21).
///
/// Loads the content through the `NewsRepository` seam; the
/// presentation layer never learns which implementation is active
/// (AGENTS.md §5.1). The repository delivers the items newest first, so
/// the list keeps the repository order unchanged. A refresh keeps the
/// loaded articles on the screen and reports its outcome through
/// ``status``, so a failed refresh never removes the content (FR-07).
@MainActor
@Observable
public final class NewsListViewModel {
    /// The usual least time for which the list says that it is loading
    /// after the person has asked for new content.
    ///
    /// Without a connection the attempt fails after a few milliseconds.
    /// The message would then change back before anybody could see or hear
    /// it, and the button would seem to do nothing (FR-07).
    public static let usualLeastProgressTime = Duration.milliseconds(500)

    /// What is happening with the content (FR-04).
    public private(set) var status = NewsListStatus.loading

    /// The articles of the list, newest first; empty as long as nothing
    /// could be loaded.
    public private(set) var articles: [NewsArticle] = []

    /// The content seam (FR-04, AGENTS.md §5.1).
    private let newsRepository: NewsRepository

    /// The least time for which the list says that it is loading.
    private let leastProgressTime: Duration

    /// The load or refresh in flight, cancelled before a new load starts.
    private var loadTask: Task<Void, Never>?

    /// Creates the model and starts loading the news content.
    ///
    /// - Parameters:
    ///   - newsRepository: The repository delivering the content.
    ///   - leastProgressTime: The least time for which the list says that
    ///     it is loading; injectable so that tests do not have to wait.
    public init(
        newsRepository: NewsRepository,
        leastProgressTime: Duration = NewsListViewModel.usualLeastProgressTime
    ) {
        self.newsRepository = newsRepository
        self.leastProgressTime = leastProgressTime
        loadTask = Task {
            await loadContent(statusOfNewContent: .upToDate, statusWithoutContent: .loadFailed)
        }
    }

    /// Whether there is a list that can be refreshed right now (D-42).
    public var canRefresh: Bool {
        !articles.isEmpty && status != .refreshing
    }

    /// Loads the content again after a failure (FR-04).
    ///
    /// The status returns to loading immediately, so the screen shows the
    /// progress instead of the old error. A new load cancels the one in
    /// flight, so a stale result never overwrites a newer state.
    public func retryLoadingNewsArticles() {
        loadTask?.cancel()
        articles = []
        status = .loading
        loadTask = Task {
            await loadRequestedContent(statusWithoutContent: .loadFailed)
        }
    }

    /// Refreshes the content while the loaded articles stay on the screen,
    /// and returns when this is done (FR-04).
    ///
    /// This is the action of the button „Aktualisieren“ and of pulling the
    /// list down (D-42, D-47). When the feed delivers nothing, the loaded
    /// articles stay and the status says that they are the last known
    /// ones, so the outcome is always perceivable (FR-07, D-24). Refreshes
    /// are ignored while a load or a refresh is in flight or when no
    /// content is loaded at all.
    ///
    /// The work runs in a task of its own, because the system cancels the
    /// task of the gesture as soon as the list changes.
    public func refreshNewsArticles() async {
        guard canRefresh else {
            return
        }
        status = .refreshing
        let refreshTask = Task {
            await loadRequestedContent(statusWithoutContent: .lastKnownState)
        }
        loadTask = refreshTask
        await refreshTask.value
    }

    /// Loads the content because the person has asked for it.
    ///
    /// The list therefore also says when the content has arrived, and the
    /// message about the progress stays long enough to be noticed.
    ///
    /// - Parameter statusWithoutContent: The status when nothing could be
    ///   loaded.
    private func loadRequestedContent(statusWithoutContent: NewsListStatus) async {
        await loadContent(
            statusOfNewContent: .refreshed,
            statusWithoutContent: statusWithoutContent,
            earliestEnd: .now + leastProgressTime
        )
    }

    /// Loads the content and shows the outcome.
    ///
    /// A cancelled load reports nothing at all, because the state of the
    /// load that replaced it counts (AGENTS.md §8).
    ///
    /// - Parameters:
    ///   - statusOfNewContent: The status when the feed has delivered.
    ///   - statusWithoutContent: The status when nothing could be loaded.
    ///   - earliestEnd: When the outcome may appear at the earliest.
    private func loadContent(
        statusOfNewContent: NewsListStatus,
        statusWithoutContent: NewsListStatus,
        earliestEnd: ContinuousClock.Instant = .now
    ) async {
        let newsContent = try? await newsRepository.loadNewsContent()
        try? await Task.sleep(until: earliestEnd, clock: .continuous)
        guard !Task.isCancelled else {
            return
        }
        guard let newsContent else {
            status = statusWithoutContent
            return
        }
        articles = newsContent.articles
        status = newsContent.isLastKnownState ? .lastKnownState : statusOfNewContent
    }
}
