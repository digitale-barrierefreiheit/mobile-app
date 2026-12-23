import SwiftUI
import UserNotifications

/// The root view composed by the app (AGENTS.md §5.1).
///
/// Renders the navigation state machine: splash, onboarding or main
/// (FR-01…FR-05). It owns the view models and shows everything in the
/// look of the design system, so the appearance settings are the single
/// source of truth for every screen (AGENTS.md §4.2). During the
/// onboarding the draft decides about the look, so the whole UI reacts
/// directly to every selection (FR-02, D-22).
@MainActor
struct RootView: View {
    /// The app-wide composition root (AGENTS.md §5.1, D-06).
    let appDependencies: AppDependencies

    /// The splash logic (FR-01), kept alive across the phase.
    @State private var splashViewModel: SplashViewModel

    /// The onboarding logic (FR-02, FR-03), kept alive across the phase.
    @State private var onboardingViewModel: OnboardingViewModel

    /// The news content (FR-04), kept alive across the phase.
    @State private var newsListViewModel: NewsListViewModel

    /// The settings logic (FR-05), kept alive across the phase.
    @State private var settingsViewModel: SettingsViewModel

    /// Creates the root view and all view models.
    ///
    /// - Parameter appDependencies: The composition root.
    init(appDependencies: AppDependencies) {
        self.appDependencies = appDependencies
        _splashViewModel = State(
            initialValue: SplashViewModel(
                appearanceSettingsRepository: appDependencies.appearanceSettingsRepository
            )
        )
        _onboardingViewModel = State(
            initialValue: OnboardingViewModel(
                appearanceState: appDependencies.appearanceState,
                appearanceSettingsRepository: appDependencies.appearanceSettingsRepository,
                notificationConsentStateRepository: appDependencies.notificationConsentStateRepository,
                notificationPermissionRepository: appDependencies.notificationPermissionRepository,
                requestNotificationPermission: Self.requestSystemNotificationPermission
            )
        )
        _newsListViewModel = State(
            initialValue: NewsListViewModel(newsRepository: appDependencies.newsRepository)
        )
        _settingsViewModel = State(
            initialValue: SettingsViewModel(appearanceState: appDependencies.appearanceState)
        )
    }

    var body: some View {
        Group {
            phaseContent
        }
        .appearanceTheme(effectiveAppearanceSettings)
    }

    /// The settings the look follows: the onboarding draft while the
    /// workflow is on screen, otherwise the persisted settings
    /// (FR-02, FR-05, D-22).
    private var effectiveAppearanceSettings: AppearanceSettings {
        if appDependencies.navigationState.phase == .onboarding {
            return onboardingViewModel.draftAppearanceSettings
        }
        return appDependencies.appearanceState.appearanceSettings
    }

    /// The screen for the current navigation phase (AGENTS.md §5.1).
    @ViewBuilder
    private var phaseContent: some View {
        switch appDependencies.navigationState.phase {
        case .splash:
            SplashView(splashViewModel: splashViewModel) {
                appDependencies.navigationState.finishSplash(
                    onboardingCompleted: splashViewModel.onboardingCompleted
                )
            }
        case .onboarding:
            OnboardingView(onboardingViewModel: onboardingViewModel) {
                appDependencies.navigationState.finishOnboarding()
            }
        case .main:
            MainView(
                navigationState: appDependencies.navigationState,
                newsListViewModel: newsListViewModel,
                settingsViewModel: settingsViewModel
            )
        }
    }

    /// Asks the system for the notification permission (FR-03).
    static func requestSystemNotificationPermission() async -> Bool {
        let center = UNUserNotificationCenter.current()
        do {
            return try await center.requestAuthorization(options: [.alert, .sound, .badge])
        } catch {
            return false
        }
    }
}