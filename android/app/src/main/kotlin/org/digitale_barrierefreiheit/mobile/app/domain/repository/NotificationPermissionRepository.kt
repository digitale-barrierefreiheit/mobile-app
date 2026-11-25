package org.digitale_barrierefreiheit.mobile.app.domain.repository

import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState

/**
 * Reads the state of the push-notification permission on the device
 * (FR-03).
 *
 * The state is read from the system on every app start; the app never
 * persists the permission state itself, only the user's consent decision.
 */
interface NotificationPermissionRepository {

    /** The current permission state as reported by the system. */
    fun readCurrentState(): NotificationPermissionState
}
