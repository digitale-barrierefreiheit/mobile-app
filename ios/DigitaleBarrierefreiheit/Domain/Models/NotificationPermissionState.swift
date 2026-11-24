import Foundation

/// State of the push-notification permission on the device (FR-03).
///
/// ``notDetermined`` covers the default state before the user was asked;
/// ``granted`` covers both an explicit grant and the provisional state;
/// ``denied`` means the user refused once (re-asking is allowed);
/// ``permanentlyDenied`` means the user chose „Niemals wieder" (only the
/// system settings can change it).
public enum NotificationPermissionState: Equatable, Codable, Sendable {
    /// The user has not been asked yet.
    case notDetermined
    /// Notifications are allowed.
    case granted
    /// The user denied once; asking again is allowed.
    case denied
    /// The user denied permanently; only system settings can change it.
    case permanentlyDenied
}
