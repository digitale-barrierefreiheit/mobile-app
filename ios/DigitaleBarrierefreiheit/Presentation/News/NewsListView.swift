import SwiftUI

/// The news list (FR-04, D-21).
///
/// Shows the feed items, newest first, with title, date and teaser; the
/// teaser is a shortened form of the body (AGENTS.md §5.1: the
/// presentation never learns where the content comes from). Tapping a
/// row opens the detail screen through the shared navigation state.
/// Loading and failure are shown with their own content, and the
/// failure offers a retry action that is announced to VoiceOver
/// (FR-07, AGENTS.md §8). The loaded list can be pulled down to refresh
/// the content, and a failed refresh is announced so a VoiceOver user
/// always perceives the outcome (FR-07).
public struct NewsListView: View {
    /// The news content of this screen.
    public let newsListViewModel: NewsListViewModel

    /// The shared navigation state opening the detail (FR-04).
    public let navigationState: AppNavigationState

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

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
        Group {
            switch newsListViewModel.contentState {
            case .loading:
                loadingContent
            case .failed:
                failedContent
            case .loaded(let articles):
                articleList(articles)
            }
        }
        .navigationTitle("news_list_title")
        .onChange(of: newsListViewModel.contentState) { _, state in
            announceStateChange(state)
        }
        .onChange(of: newsListViewModel.hasRefreshFailed) { _, hasRefreshFailed in
            guard hasRefreshFailed else {
                return
            }
            AccessibilityNotification.Announcement(
                String(localized: "news_list_refresh_failed")
            ).post()
        }
    }

    /// The content while the feed is loading (FR-04).
    private var loadingContent: some View {
        VStack(spacing: 16) {
            ProgressView()
            Text("news_list_loading")
                .font(.body)
                .multilineTextAlignment(.center)
        }
        .padding(16)
        .accessibilityElement(children: .combine)
        .accessibilityLabel(Text("news_list_loading"))
    }

    /// The content when the feed could not be loaded (FR-04, AGENTS.md §8).
    private var failedContent: some View {
        VStack(spacing: 16) {
            Text("news_list_error")
                .font(.body)
                .multilineTextAlignment(.center)
            Button {
                newsListViewModel.loadNewsArticles()
            } label: {
                Text("news_list_retry")
                    .frame(maxWidth: .infinity, minHeight: 56)
            }
            .buttonStyle(.borderedProminent)
            .accessibilityHint(Text("news_list_retry_hint"))
        }
        .padding(16)
    }

    /// The list of loaded feed items (FR-04).
    ///
    /// Pulling the list down refreshes the content through the view
    /// model; SwiftUI keeps the rows visible and shows the system
    /// progress indicator until the refresh finishes (FR-04, FR-07).
    private func articleList(_ articles: [NewsArticle]) -> some View {
        List {
            ForEach(articles) { article in
                NewsListRow(newsArticle: article) {
                    navigationState.openNewsArticle(article)
                }
            }
        }
        .refreshable {
            newsListViewModel.refreshNewsArticles()
        }
    }

    /// Announces a content state change to VoiceOver (FR-07).
    private func announceStateChange(_ state: NewsListContentState) {
        guard case .failed = state else {
            return
        }
        AccessibilityNotification.Announcement(
            String(localized: "news_list_error")
        ).post()
    }
}

/// One row of the news list (FR-04, D-21).
private struct NewsListRow: View {
    /// The article to show.
    let newsArticle: NewsArticle

    /// Opens the detail of the article.
    let onOpen: () -> Void

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The border width of the high-contrast variant (AGENTS.md §4.2).
    private var highContrastBorderWidth: CGFloat {
        2
    }

    var body: some View {
        Button(action: onOpen) {
            VStack(alignment: .leading, spacing: 4) {
                Text(newsArticle.title)
                    .font(.headline)
                Text(germanDate)
                    .font(.subheadline)
                    .foregroundStyle(brandTheme.secondary.asColor)
                Text(NewsTeaserText.teaser(for: newsArticle.body))
                    .font(.body)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("news_list_row")
        .accessibilityElement(children: .combine)
        .accessibilityHint(Text("news_list_item_hint"))
        .overlay(highContrastRowBorder)
    }

    /// The visible border of the high-contrast variant, so the list
    /// rows never rely on color alone (AGENTS.md §4.2, §7.5).
    @ViewBuilder
    private var highContrastRowBorder: some View {
        if brandTheme.isHighContrast {
            Rectangle()
                .stroke(brandTheme.onSurface.asColor, lineWidth: highContrastBorderWidth)
        }
    }

    /// The German publication date of the row.
    private var germanDate: String {
        NewsDateFormatter.format(newsArticle.publishedAt)
    }
}