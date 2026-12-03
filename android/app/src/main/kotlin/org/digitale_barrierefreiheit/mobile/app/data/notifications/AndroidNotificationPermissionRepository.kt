package org.digitale_barrierefreiheit.mobile.app.data.notifications

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationPermissionRepository

/**
 * Platform implementation of [NotificationPermissionRepository] (FR-03).
 *
 * Reads the push-notification permission state from the system: on
 * Android 13+ the runtime permission must be granted, on older versions
 * it is granted by default at install time.
 */
class AndroidNotificationPermissionRepository(
    private val applicationContext: Context,
) : NotificationPermissionRepository {

    override fun readCurrentState(): NotificationPermissionState {
        val alreadyGranted = isNotificationPermissionGranted()
        return if (alreadyGranted) {
            NotificationPermissionState.Granted
        } else {
            NotificationPermissionState.Denied
        }
    }

    private fun isNotificationPermissionGranted(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
}
