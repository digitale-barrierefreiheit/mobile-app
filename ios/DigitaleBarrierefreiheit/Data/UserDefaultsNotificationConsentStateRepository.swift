import Foundation

/// UserDefaults-backed implementation of
/// `NotificationConsentStateRepository` (FR-03, FR-06).
///
/// Stores only terminal consent outcomes locally; the transient states
/// are never written, so a crash mid-dialog never stores a stale
/// outcome (FR-06). Nothing leaves the device (AGENTS.md §10).
public final class UserDefaultsNotificationConsentStateRepository:
    NotificationConsentStateRepository, @unchecked Sendable {
    /// The user defaults instance the repository reads and writes.
    private let userDefaults: UserDefaults

    /// Consent state storage key.
    private let consentStateKey = "notification_consent_state"

    /// The launch argument that requests a persisted state reset.
    private let persistedStateResetLaunchArgument = "--reset-persisted-state"

    /// Creates the repository on top of [userDefaults].
    ///
    /// - Parameter userDefaults: The user defaults to read and write;
    ///   defaults to the standard app suite.
    public init(userDefaults: UserDefaults = .standard) {
        self.userDefaults = userDefaults
    }

    /// Removes the persisted consent state when the launch argument is
    /// set (FR-02, AC-02a).
    ///
    /// The argument is only settable by the UI test runner through
    /// `launchArguments`, so no user interaction can trigger the
    /// reset; it exists so the UI flow tests start from a
    /// deterministic first-launch state.
    public func resetPersistedStateIfRequested() {
        guard CommandLine.arguments.contains(persistedStateResetLaunchArgument) else {
            return
        }
        userDefaults.removeObject(forKey: consentStateKey)
    }

    /// The persisted consent state, or nil when nothing was stored.
    public func loadPersistedConsentState() -> NotificationConsentState? {
        userDefaults
            .string(forKey: consentStateKey)
            .flatMap(NotificationConsentState.fromStoredValue)
    }

    /// Persists [consentState] as the new consent state.
    ///
    /// Transient states are ignored (FR-06).
    public func savePersistedConsentState(_ consentState: NotificationConsentState) {
        guard consentState.isPersistent else {
            return
        }
        userDefaults.set(consentState.storedValue, forKey: consentStateKey)
    }
}
