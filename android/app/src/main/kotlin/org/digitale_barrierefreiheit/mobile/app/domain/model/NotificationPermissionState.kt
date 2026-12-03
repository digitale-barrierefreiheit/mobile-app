package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * State of the push-notification permission on the device (FR-03).
 *
 * [Granted] covers both an explicit grant and devices where the permission
 * does not require a runtime request. [NotDetermined] means the system has
 * never asked the user (reported by iOS; Android reports [Denied] for any
 * ungranted state because it cannot distinguish the two). [Denied] means
 * the user refused once (re-asking is allowed), [PermanentlyDenied] means
 * the user chose „Niemals wieder" (only the system settings can change it).
 */
enum class NotificationPermissionState {

    Granted,
    NotDetermined,
    Denied,
    PermanentlyDenied,
}
