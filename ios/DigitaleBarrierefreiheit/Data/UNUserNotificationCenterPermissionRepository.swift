import UserNotifications

/// Platform implementation of `NotificationPermissionRepository` (FR-03).
///
/// Reads the push-notification authorization state from the system via
/// the user notification center.
public struct UNUserNotificationCenterPermissionRepository:
    NotificationPermissionRepository {
    /// The current permission state as reported by the system.
    ///
    /// iOS shows its dialog only once: after a refusal, asking again does
    /// nothing at all. Every refusal is therefore
    /// ``NotificationPermissionState/permanentlyDenied``, so the consent
    /// step leads to the system settings (FR-03).
    public func readCurrentState() async -> NotificationPermissionState {
        let notificationSettings =
            await UNUserNotificationCenter.current().notificationSettings()
        switch notificationSettings.authorizationStatus {
        case .authorized, .provisional, .ephemeral:
            return .granted
        case .notDetermined:
            return .notDetermined
        case .denied:
            return .permanentlyDenied
        @unknown default:
            return .notDetermined
        }
    }
}
