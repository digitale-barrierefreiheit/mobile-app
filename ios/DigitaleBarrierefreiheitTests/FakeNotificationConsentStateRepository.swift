import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NotificationConsentStateRepository` for unit
/// tests.
///
/// Stores the persisted consent state and records the save calls so
/// the onboarding consent mapping can be verified without touching the
/// device (FR-03, FR-06).
final class FakeNotificationConsentStateRepository:
    NotificationConsentStateRepository, @unchecked Sendable {
    /// The persisted consent state, or nil when nothing was stored.
    var storedConsentState: NotificationConsentState?

    /// The number of `savePersistedConsentState` calls.
    private(set) var saveCount = 0

    /// The persisted consent state, or nil when nothing was stored.
    func loadPersistedConsentState() -> NotificationConsentState? {
        storedConsentState
    }

    /// Persists [consentState] as the new consent state.
    func savePersistedConsentState(_ consentState: NotificationConsentState) {
        saveCount += 1
        guard consentState.isPersistent else {
            return
        }
        storedConsentState = consentState
    }
}
