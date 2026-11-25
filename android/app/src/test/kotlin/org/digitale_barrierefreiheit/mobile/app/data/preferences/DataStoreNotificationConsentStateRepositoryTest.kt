package org.digitale_barrierefreiheit.mobile.app.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Specification for the DataStore-backed notification consent state
 * repository (FR-03, FR-06, D-21 review B5).
 *
 * Only the final consent outcomes are persisted; the transient states
 * of the running request are not (AGENTS.md §10: the consent outcome is
 * the only stored value).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataStoreNotificationConsentStateRepositoryTest {

    private lateinit var repository: DataStoreNotificationConsentStateRepository

    @Before
    fun createRepositoryWithEmptyPreferencesFile() {
        val preferencesFile = File.createTempFile("consent-state-test", ".preferences_pb")
        preferencesFile.delete()
        val preferenceDataStore = PreferenceDataStoreFactory.create { preferencesFile }
        repository = DataStoreNotificationConsentStateRepository(preferenceDataStore)
    }

    @Test
    fun `should deliver no consent decision before the user decided`() = runBlocking {
        assertNull(repository.persistedConsentState())
    }

    @Test
    fun `should persist the final consent outcomes`() = runBlocking {
        repository.persistConsentState(NotificationConsentState.Denied)
        assertEquals(NotificationConsentState.Denied, repository.persistedConsentState())
        repository.persistConsentState(NotificationConsentState.PermanentlyDenied)
        assertEquals(
            NotificationConsentState.PermanentlyDenied,
            repository.persistedConsentState(),
        )
    }

    @Test
    fun `should not persist the transient request states`() = runBlocking {
        repository.persistConsentState(NotificationConsentState.RequestPending)
        repository.persistConsentState(NotificationConsentState.NotRequested)
        assertNull(repository.persistedConsentState())
    }
}
