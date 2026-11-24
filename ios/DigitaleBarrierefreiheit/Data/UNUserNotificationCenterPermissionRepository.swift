import UserNotifications

/// Platform implementation of `NotificationPermissionRepository` (FR-03).
///
/// Reads the push-notification authorization state from the system via
/// the user notification center.
public struct UNUserNotificationCenterPermissionRepository:
    NotificationPermissionRepository {
    /// The current permission state as reported by the system.
    ///
    /// The system distinguishes between a one-time denial and a
    /// permanent one only through the authorization status; iOS has no
    /// separate „permanently denied" status, so the one-time denial is
    /// ``NotificationPermissionState/denied`` and the re-ask path of
    /// the consent step stays available (FR-03).
    public func readCurrentState() async -> NotificationPermissionState {
        let notificationSettings =
            await UNUserNotificationCenter.current().notificationSettings()
        switch notificationSettings.authorizationStatus {
        case .authorized, .provisional:
            return .granted
        case .notDetermined:
            return .notDetermined
        case .denied:
            return .denied
        @unknown default:
            return .notDetermined
        }
    }
}
