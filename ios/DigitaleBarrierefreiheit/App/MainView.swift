import SwiftUI

/// The main phase of the app: the two sections News and Settings
/// (FR-04, FR-05).
///
/// Each section owns its own `NavigationStack` (AGENTS.md §6.2). The
/// tab selection is driven by the shared navigation state, so the
/// state machine — not the tabs — decides what is shown
/// (AGENTS.md §5.1).
@MainActor
struct MainView: View {
    /// The shared navigation state (AGENTS.md §5.1).
    let navigationState: AppNavigationState

    /// The news content of the news section (FR-04).
    let newsListViewModel: NewsListViewModel

    /// The settings logic of the settings section (FR-05).
    let settingsViewModel: SettingsViewModel

    var body: some View {
        TabView(selection: selectedSection) {
            newsTab
                .readableTabBar()
                .tabItem { Label("news_tab", systemImage: "newspaper") }
                .tag(MainSection.news)
            settingsTab
                .readableTabBar()
                .tabItem { Label("settings_tab", systemImage: "gear") }
                .tag(MainSection.settings)
        }
    }

    /// The news section with its navigation stack (FR-04).
    private var newsTab: some View {
        NavigationStack {
            NewsListView(
                newsListViewModel: newsListViewModel,
                navigationState: navigationState
            )
            .navigationDestination(item: selectedNewsArticle) { article in
                NewsDetailView(newsArticle: article)
            }
        }
    }

    /// The settings section with its navigation stack (FR-05).
    private var settingsTab: some View {
        NavigationStack {
            AppearanceSettingsView(settingsViewModel: settingsViewModel)
        }
    }

    /// The tab selection bound to the shared navigation state
    /// (AGENTS.md §5.1).
    private var selectedSection: Binding<MainSection> {
        Binding(
            get: { navigationState.mainSection },
            set: { navigationState.selectMainSection($0) }
        )
    }

    /// The open news detail bound to the shared navigation state
    /// (FR-04); popping the detail clears the selection.
    private var selectedNewsArticle: Binding<NewsArticle?> {
        Binding(
            get: { navigationState.selectedNewsArticle },
            set: { newValue in
                if let article = newValue {
                    navigationState.openNewsArticle(article)
                } else {
                    navigationState.closeNewsArticle()
                }
            }
        )
    }
}