/// Consent outcomes of the notification step (FR-03, FR-06).
///
/// ``notRequested`` covers the state before the user taps „Erlauben";
/// ``requestPending`` while the system dialog is open; ``granted``,
/// ``denied`` and ``permanentlyDenied`` are the possible outcomes.
/// Only the terminal outcomes are persisted (FR-06).
public enum NotificationConsentState: Equatable, Sendable {
    /// The user has not been asked yet.
    case notRequested
    /// The system permission dialog is open.
    case requestPending
    /// The user allowed notifications.
    case granted
    /// The user denied once; asking again is allowed.
    case denied
    /// The user denied permanently; only system settings can change it.
    case permanentlyDenied

    /// The raw value of the state, used for local persistence (FR-06).
    public var storedValue: String {
        switch self {
        case .notRequested:
            return "not_requested"
        case .requestPending:
            return "request_pending"
        case .granted:
            return "granted"
        case .denied:
            return "denied"
        case .permanentlyDenied:
            return "permanently_denied"
        }
    }

    /// The state stored under [storedValue]; unknown values yield nil,
    /// so a corrupted store never pretends to a consent outcome
    /// (AGENTS.md §8).
    public static func fromStoredValue(_ storedValue: String?) -> NotificationConsentState? {
        switch storedValue {
        case "not_requested":
            return .notRequested
        case "request_pending":
            return .requestPending
        case "granted":
            return .granted
        case "denied":
            return .denied
        case "permanently_denied":
            return .permanentlyDenied
        case nil:
            return nil
        default:
            return nil
        }
    }

    /// Whether the state is a terminal outcome that must be persisted
    /// (FR-06).
    public var isPersistent: Bool {
        switch self {
        case .granted, .denied, .permanentlyDenied:
            return true
        case .notRequested, .requestPending:
            return false
        }
    }
}
