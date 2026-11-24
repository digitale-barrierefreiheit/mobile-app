package de.digitalebarrierefreiheit.app.testsupport

import de.digitalebarrierefreiheit.app.domain.model.NotificationPermissionState
import de.digitalebarrierefreiheit.app.domain.repository.NotificationPermissionRepository

/**
 * In-memory test double of [NotificationPermissionRepository] for the
 * onboarding tests (FR-03).
 */
class FakeNotificationPermissionRepository : NotificationPermissionRepository {

    /** The system permission state delivered by this fake. */
    var systemPermissionState: NotificationPermissionState =
        NotificationPermissionState.NotDetermined

    override fun readCurrentState(): NotificationPermissionState = systemPermissionState
}
