import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NotificationPermissionRepository` for unit tests.
///
/// Reports a configurable system state so the onboarding consent
/// mapping can be tested for every outcome (FR-03).
final class FakeNotificationPermissionRepository: NotificationPermissionRepository, @unchecked Sendable {
    /// The state the fake reports.
    var currentState = NotificationPermissionState.denied

    /// The number of `readCurrentState` calls.
    private(set) var readCount = 0

    /// The current permission state as reported by the system.
    func readCurrentState() async -> NotificationPermissionState {
        readCount += 1
        return currentState
    }
}