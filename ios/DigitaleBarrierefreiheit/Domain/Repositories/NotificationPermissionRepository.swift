import Foundation

/// Reads the state of the push-notification permission on the device
/// (FR-03).
///
/// The state is read from the system on every app start; the app never
/// persists the permission state itself, only the user's consent
/// decision. The read is asynchronous because the platform API reports
/// the settings asynchronously.
public protocol NotificationPermissionRepository: Sendable {
    /// The current permission state as reported by the system.
    func readCurrentState() async -> NotificationPermissionState
}
