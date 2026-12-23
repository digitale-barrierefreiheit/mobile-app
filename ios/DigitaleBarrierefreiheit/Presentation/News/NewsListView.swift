import DbfUI
import SwiftUI

/// The news list (FR-04, D-21).
///
/// Shows the feed items, newest first, with title, date and teaser; the
/// teaser is a shortened form of the body (AGENTS.md §5.1: the
/// presentation never learns where the content comes from). Tapping a
/// row opens the detail screen through the shared navigation state. A
/// message above the items says what is happening with the content, for
/// example that it is loading or that it is only the last known state
/// (D-24), and VoiceOver speaks it (FR-07, AGENTS.md §8).
///
/// The person refreshes the list with the button „Aktualisieren“ or by
/// pulling it down (D-42, D-47): the gesture alone would shut out people
/// who cannot pull.
public struct NewsListView: View {
    /// The name of the row with the message, to which the list can scroll.
    private static let statusMessageRow = "news_list_status"

    /// The news content of this screen.
    public let newsListViewModel: NewsListViewModel

    /// The shared navigation state opening the detail (FR-04).
    public let navigationState: AppNavigationState

    /// The text size of the app.
    @Environment(\.dynamicTypeSize) private var textSize

    /// Creates the news list screen.
    ///
    /// - Parameters:
    ///   - newsListViewModel: The news content.
    ///   - navigationState: Navigation state for opening the detail.
    public init(
        newsListViewModel: NewsListViewModel,
        navigationState: AppNavigationState
    ) {
        self.newsListViewModel = newsListViewModel
        self.navigationState = navigationState
    }

    public var body: some View {
        ScrollViewReader { scrollProxy in
            screenContent
                .toolbar {
                    if hasRefreshButtonInBar {
                        ToolbarItem(placement: .primaryAction) {
                            Button("news_list_refresh") {
                                scrollToBeginning(with: scrollProxy)
                                refresh()
                            }
                            .foregroundStyle(.dbf(refreshButtonColorInBar))
                        }
                    }
                }
        }
        .screenSurface()
        .navigationTitle("news_list_title")
    }

    /// The list or, as long as there is none, the message about it.
    ///
    /// The stack stays the same view when the articles arrive. Only then
    /// does it notice the change that it has to announce.
    private var screenContent: some View {
        ZStack {
            if newsListViewModel.articles.isEmpty {
                contentWithoutArticles
            } else {
                articleList
            }
        }
        .onChange(of: newsListViewModel.status) { _, status in
            guard let message = status.message else {
                return
            }
            VoiceOver.speakNext(message)
        }
    }

    /// Whether „Aktualisieren“ stands in the bar beside the title.
    ///
    /// The letters in a bar of iOS hardly grow. With very large text, the
    /// button therefore stands above the list (FR-07).
    private var hasRefreshButtonInBar: Bool {
        !newsListViewModel.articles.isEmpty && !textSize.isAccessibilitySize
    }

    /// The color of „Aktualisieren“ in the bar.
    ///
    /// Since iOS 26, a button in a bar has a shape of its own, and its
    /// words have the color of texts. Before, only the color of links shows
    /// that it is a button (AGENTS.md §4.1).
    private var refreshButtonColorInBar: DbfColorRole {
        if #available(iOS 26, *) {
            return .text
        }
        return .link
    }

    /// The message while nothing is there yet or when nothing could be
    /// loaded (FR-04, AGENTS.md §8).
    private var contentWithoutArticles: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                statusMessage
                if newsListViewModel.status == .loadFailed {
                    BrandButton(titleKey: "news_list_retry", fillsWidth: true) {
                        newsListViewModel.retryLoadingNewsArticles()
                    }
                    .accessibilityHint(Text("news_list_retry_hint"))
                }
            }
            .padding(16)
        }
    }

    /// The list of loaded feed items below the message about them (FR-04).
    private var articleList: some View {
        List {
            Group {
                if textSize.isAccessibilitySize {
                    Section {
                        BrandTextButton(titleKey: "news_list_refresh", action: refresh)
                    }
                }
                if newsListViewModel.status.message != nil {
                    Section {
                        statusMessage
                            .id(Self.statusMessageRow)
                    }
                }
                Section {
                    ForEach(newsListViewModel.articles) { article in
                        NewsListRow(newsArticle: article) {
                            navigationState.openNewsArticle(article)
                        }
                    }
                }
            }
            .raisedRows()
        }
        .refreshable {
            await newsListViewModel.refreshNewsArticles()
        }
    }

    /// What is happening with the content; nothing when the list is up to
    /// date.
    @ViewBuilder
    private var statusMessage: some View {
        if let message = newsListViewModel.status.message {
            StatusMessage(message: message, isInProgress: newsListViewModel.status == .loading)
        }
    }

    /// Refreshes the list without a gesture (D-47).
    ///
    /// The button for it stays usable while a refresh is running, because
    /// a disabled button is hard to read; the view model ignores a second
    /// refresh.
    private func refresh() {
        Task {
            await newsListViewModel.refreshNewsArticles()
        }
    }

    /// Goes back to the beginning of the list, because that is where the
    /// message about the refresh stands.
    ///
    /// Before the first refresh there is no message yet. It then appears
    /// above the first article and pushes it down. A list that already
    /// shows its beginning does not move.
    private func scrollToBeginning(with scrollProxy: ScrollViewProxy) {
        if newsListViewModel.status.message != nil {
            scrollProxy.scrollTo(Self.statusMessageRow)
        } else if let firstArticle = newsListViewModel.articles.first {
            scrollProxy.scrollTo(firstArticle.id)
        }
    }
}
