import Foundation
import UserNotifications

/// The single composition root of the iOS app (AGENTS.md §5.1).
///
/// Constructs and owns the repository implementations; presentation
/// code receives interfaces, so every layer stays testable in
/// isolation. Deliberately manual — no DI framework (decision D-06).
@MainActor
public final class AppDependencies {
    /// Appearance preferences, onboarding flag and draft persistence,
    /// stored locally (FR-02, FR-05, FR-06).
    public let appearanceSettingsRepository: AppearanceSettingsRepository

    /// News content from the association's RSS feed (FR-04, D-21).
    public let newsRepository: NewsRepository

    /// Push-notification permission state from the system (FR-03).
    public let notificationPermissionRepository: NotificationPermissionRepository

    /// Notification consent state, persisted locally (FR-03, FR-06).
    public let notificationConsentStateRepository: NotificationConsentStateRepository

    /// Local cache of the last usable feed document (FR-04, D-24).
    public let newsContentCache: NewsContentCache

    /// The app-wide navigation state machine (AGENTS.md §5.1).
    public let navigationState: AppNavigationState

    /// The app-wide appearance settings state (FR-05, FR-06).
    public let appearanceState: AppAppearanceState

    /// Creates all repository implementations with their platform
    /// defaults.
    public init() {
        let appearanceSettingsRepository = UserDefaultsAppearanceSettingsRepository()
        appearanceSettingsRepository.resetPersistedStateIfRequested()
        self.appearanceSettingsRepository = appearanceSettingsRepository
        appearanceState = AppAppearanceState(appearanceSettingsRepository: appearanceSettingsRepository)
        let newsContentCache = UserDefaultsNewsContentCache()
        newsContentCache.resetPersistedStateIfRequested()
        self.newsContentCache = newsContentCache
        newsRepository = RssNewsRepository(newsContentCache: newsContentCache)
        notificationPermissionRepository = UNUserNotificationCenterPermissionRepository()
        let notificationConsentStateRepository = UserDefaultsNotificationConsentStateRepository()
        notificationConsentStateRepository.resetPersistedStateIfRequested()
        self.notificationConsentStateRepository = notificationConsentStateRepository
        navigationState = AppNavigationState()
    }
}
