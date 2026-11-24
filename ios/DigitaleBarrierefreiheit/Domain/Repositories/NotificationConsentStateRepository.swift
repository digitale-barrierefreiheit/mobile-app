/// Persistence seam for the notification consent state (FR-03, FR-06).
///
/// Only terminal outcomes are stored (see
/// ``NotificationConsentState/isPersistent``); nothing leaves the
/// device (AGENTS.md §10).
public protocol NotificationConsentStateRepository: Sendable {
    /// The persisted consent state, or nil when nothing was stored.
    func loadPersistedConsentState() -> NotificationConsentState?

    /// Persists [consentState] as the new consent state.
    ///
    /// Implementations ignore transient states (FR-06).
    func savePersistedConsentState(_ consentState: NotificationConsentState)
}
