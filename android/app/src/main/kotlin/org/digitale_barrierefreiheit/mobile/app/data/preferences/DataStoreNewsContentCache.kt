package org.digitale_barrierefreiheit.mobile.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsContentCache
import kotlinx.coroutines.flow.first
import java.io.File

/**
 * DataStore-backed implementation of [NewsContentCache] (D-24).
 *
 * Stores the raw feed document in a dedicated local preferences file so
 * the news list can show the last-known-good content when the feed is
 * unreachable; only feed content is stored, no personal data
 * (AGENTS.md §10).
 */
class DataStoreNewsContentCache(
    private val preferenceDataStore: DataStore<Preferences>,
) : NewsContentCache {

    override suspend fun cachedFeedContent(): String? =
        preferenceDataStore.data.first()[FEED_CONTENT_KEY]

    override suspend fun storeFeedContent(feedContent: String) {
        preferenceDataStore.edit { preferences ->
            preferences[FEED_CONTENT_KEY] = feedContent
        }
    }

    companion object {

        /** Preference key for the cached feed document. */
        private val FEED_CONTENT_KEY = stringPreferencesKey("news_feed_content")

        /**
         * Creates the cache bound to the dedicated news preferences
         * file in [context].
         */
        fun create(context: Context): DataStoreNewsContentCache {
            val file = File(context.filesDir, "news_content.preferences_pb")
            val preferenceDataStore = PreferenceDataStoreFactory.create { file }
            return DataStoreNewsContentCache(preferenceDataStore)
        }
    }
}
