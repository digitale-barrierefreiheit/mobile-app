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
/// the list keeps the repository order unchanged. A refresh keeps the
/// loaded articles visible and reports its outcome separately, so a
/// failed refresh never removes the content (FR-07).
@MainActor
@Observable
public final class NewsListViewModel {
    /// The current content state of the list (FR-04).
    public private(set) var contentState: NewsListContentState

    /// Whether a pull-to-refresh is currently in flight (FR-04).
    public private(set) var isRefreshing = false

    /// Whether the last refresh failed while the content stays visible (FR-04).
    public private(set) var hasRefreshFailed = false

    /// The content seam (FR-04, AGENTS.md §5.1).
    private let newsRepository: NewsRepository

    /// The in-flight load task, cancelled before a retry starts.
    private var loadTask: Task<Void, Never>?

    /// The in-flight refresh task, cancelled before a new refresh starts.
    private var refreshTask: Task<Void, Never>?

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
        isRefreshing = false
        hasRefreshFailed = false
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

    /// Refreshes the content while the loaded articles stay visible (FR-04).
    ///
    /// This is the pull-to-refresh action of the loaded list. The
    /// repository resolves the fresh feed with its cache fallback (D-24),
    /// so a refresh delivers new or last-known content. When nothing can
    /// be resolved, the loaded articles stay and [hasRefreshFailed]
    /// reports the outcome so the view can announce it (FR-07, §8).
    /// Refreshes are ignored while a load or a refresh is in flight.
    public func refreshNewsArticles() {
        guard case .loaded = contentState, !isRefreshing else {
            return
        }
        isRefreshing = true
        hasRefreshFailed = false
        refreshTask?.cancel()
        refreshTask = Task { [newsRepository] in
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
                hasRefreshFailed = true
            }
            isRefreshing = false
        }
    }
}