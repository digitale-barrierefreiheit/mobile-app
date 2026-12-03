package org.digitale_barrierefreiheit.mobile.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationConsentStateRepository
import kotlinx.coroutines.flow.first

/**
 * DataStore-backed implementation of [NotificationConsentStateRepository]
 * (FR-03, FR-06).
 *
 * Stores the user's consent decision in the app-wide preferences file
 * shared with the appearance settings ([AppPreferencesDataStore]);
 * nothing leaves the device (AGENTS.md §10).
 */
class DataStoreNotificationConsentStateRepository(
    private val preferenceDataStore: DataStore<Preferences>,
) : NotificationConsentStateRepository {

    override suspend fun persistedConsentState(): NotificationConsentState? {
        val storedValue = preferenceDataStore.data.first()[NOTIFICATION_CONSENT_STATE_KEY]
        return NotificationConsentState.fromStoredValue(storedValue)
    }

    override suspend fun persistConsentState(state: NotificationConsentState) {
        if (state.isTransientConsentState) return
        preferenceDataStore.edit { preferences ->
            preferences[NOTIFICATION_CONSENT_STATE_KEY] = state.name
        }
    }

    companion object {

        /** Preference key for the persisted consent decision. */
        private val NOTIFICATION_CONSENT_STATE_KEY =
            stringPreferencesKey("notification_consent_state")
    }
}

/**
 * Whether [this] is a transient consent state that the
 * [NotificationConsentStateRepository] must not persist (FR-03).
 */
private val NotificationConsentState.isTransientConsentState: Boolean
    get() = this == NotificationConsentState.NotRequested ||
        this == NotificationConsentState.RequestPending
