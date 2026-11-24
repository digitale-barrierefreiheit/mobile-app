import Observation

/// The content state of the news list (FR-04, D-21).
///
/// The content now loads over the network, so the screen must be able
/// to show loading, a loaded list and a failure with a retry action
/// (AGENTS.md §8: errors are announced and actionable).
public enum NewsListContentState: Equatable {
    /// The content is currently loading.
    case loading
    /// The content is available, newest first.
    case loaded([NewsArticle])
    /// The content could not be loaded; a retry is offered.
    case failed
}

/// View model of the news list (FR-04, D-21).
///
/// Loads the content through the `NewsRepository` seam; the
/// presentation layer never learns which implementation is active
/// (AGENTS.md §5.1). The repository delivers the items newest first, so
/// the list keeps the repository order unchanged.
@MainActor
@Observable
public final class NewsListViewModel {
    /// The current content state of the list (FR-04).
    public private(set) var contentState: NewsListContentState

    /// The content seam (FR-04, AGENTS.md §5.1).
    private let newsRepository: NewsRepository

    /// The in-flight load task, cancelled before a retry starts.
    private var loadTask: Task<Void, Never>?

    /// Creates the model and starts loading the news content.
    ///
    /// - Parameter newsRepository: The repository delivering the content.
    public init(newsRepository: NewsRepository) {
        self.newsRepository = newsRepository
        self.contentState = .loading
        loadNewsArticles()
    }

    /// The loaded articles (empty while loading or after a failure).
    public var articles: [NewsArticle] {
        guard case .loaded(let loadedArticles) = contentState else {
            return []
        }
        return loadedArticles
    }

    /// Loads (or reloads) the content from the repository (FR-04).
    ///
    /// This is also the retry action of the failed state. The state
    /// returns to loading immediately; concurrent loads are cancelled,
    /// so a stale result never overwrites a newer one. A cancelled load
    /// reports no failure at all: the state of the load that replaced
    /// it wins (FR-04, AGENTS.md §8).
    public func loadNewsArticles() {
        contentState = .loading
        loadTask?.cancel()
        loadTask = Task { [newsRepository] in
            do {
                let loadedArticles = try await newsRepository.loadNewsArticles()
                guard !Task.isCancelled else {
                    return
                }
                contentState = .loaded(loadedArticles)
            } catch {
                guard !Task.isCancelled else {
                    return
                }
                contentState = .failed
            }
        }
    }
}