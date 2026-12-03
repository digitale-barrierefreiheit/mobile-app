package org.digitale_barrierefreiheit.mobile.app.data.notifications

import android.Manifest
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Specification for the platform notification permission
 * repository (FR-03).
 *
 * On Android 13+ (Tiramisu and newer) the runtime permission
 * decides the reported state; on older versions the permission
 * is granted by default at install time.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidNotificationPermissionRepositoryTest {

    /** The repository under test, bound to the test application. */
    private lateinit var repository: AndroidNotificationPermissionRepository

    /** Creates the repository on the Robolectric application context. */
    @Before
    fun createRepository() {
        repository = AndroidNotificationPermissionRepository(RuntimeEnvironment.application)
    }

    /** Without a granted runtime permission the state is denied. */
    @Test
    fun `should report denied while the runtime permission is not granted`() {
        assertEquals(
            NotificationPermissionState.Denied,
            repository.readCurrentState(),
        )
    }

    /** With a granted runtime permission the state is granted. */
    @Test
    fun `should report granted once the runtime permission is granted`() {
        shadowOf(RuntimeEnvironment.application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(
            NotificationPermissionState.Granted,
            repository.readCurrentState(),
        )
    }
}