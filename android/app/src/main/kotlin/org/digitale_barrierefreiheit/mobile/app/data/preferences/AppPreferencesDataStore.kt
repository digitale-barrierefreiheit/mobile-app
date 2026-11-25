package org.digitale_barrierefreiheit.mobile.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File

/**
 * The app-wide preferences file shared by the appearance settings and
 * the notification consent state (FR-03, FR-06).
 *
 * DataStore allows only one active store per file, so the composition
 * root creates this store exactly once and injects the same instance
 * into every repository that reads or writes the file (Android parity
 * to the single iOS [UserDefaults] suite behind the repositories).
 */
object AppPreferencesDataStore {

    /**
     * The file name of the app-wide preferences file.
     */
    const val PREFERENCES_FILE_NAME = "appearance_settings.preferences_pb"

    /**
     * Creates the single active [DataStore] for the app-wide
     * preferences file of [context].
     */
    fun create(context: Context): DataStore<Preferences> {
        val preferencesFile = File(context.filesDir, PREFERENCES_FILE_NAME)
        return PreferenceDataStoreFactory.create { preferencesFile }
    }
}
