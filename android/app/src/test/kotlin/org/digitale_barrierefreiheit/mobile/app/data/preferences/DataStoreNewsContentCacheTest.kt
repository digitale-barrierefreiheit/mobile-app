package org.digitale_barrierefreiheit.mobile.app.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Specification for the DataStore-backed news content cache (D-24).
 *
 * The cache holds the last-known-good feed document so the news list
 * keeps working offline; only feed content is stored, no personal data
 * (AGENTS.md §10).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataStoreNewsContentCacheTest {

    private val feedDocument =
        """<?xml version="1.0" encoding="UTF-8"?><rss version="2.0"><channel></channel></rss>"""

    private lateinit var cache: DataStoreNewsContentCache

    @Before
    fun createCacheWithEmptyPreferencesFile() {
        val preferencesFile = File.createTempFile("news-content-cache-test", ".preferences_pb")
        preferencesFile.delete()
        val preferenceDataStore = PreferenceDataStoreFactory.create { preferencesFile }
        cache = DataStoreNewsContentCache(preferenceDataStore)
    }

    @Test
    fun `should deliver no cached content before a feed was stored`() = runBlocking {
        assertNull(cache.cachedFeedContent())
    }

    @Test
    fun `should deliver the stored feed content afterwards`() = runBlocking {
        cache.storeFeedContent(feedDocument)
        assertEquals(feedDocument, cache.cachedFeedContent())
    }

    @Test
    fun `should keep only the newest stored feed document`() = runBlocking {
        cache.storeFeedContent(feedDocument)
        cache.storeFeedContent("neue-dokument")
        assertEquals("neue-dokument", cache.cachedFeedContent())
    }
}
