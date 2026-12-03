package org.digitale_barrierefreiheit.mobile.app.data.notifications

import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Specification for the pre-Tiramisu branch of the platform
 * notification permission repository (FR-03).
 *
 * Below Android 13 the notification permission is granted by
 * default at install time, so the repository always reports
 * granted.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class AndroidNotificationPermissionRepositoryLegacyTest {

    /** The repository under test, bound to the test application. */
    private lateinit var repository: AndroidNotificationPermissionRepository

    /** Creates the repository on the Robolectric application context. */
    @Before
    fun createRepository() {
        repository = AndroidNotificationPermissionRepository(RuntimeEnvironment.application)
    }

    /** Below Android 13 the state is granted without a runtime permission. */
    @Test
    fun `should report granted without any runtime permission below Android 13`() {
        assertEquals(
            NotificationPermissionState.Granted,
            repository.readCurrentState(),
        )
    }
}