package org.digitale_barrierefreiheit.mobile.app.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Specification for the DataStore-backed appearance settings
 * repository (FR-02, FR-05, FR-06).
 *
 * The repository must deliver the default values on first start,
 * keep user changes and the onboarding flag in the local
 * preferences file, and restore them for a later repository
 * instance (nothing leaves the device, AGENTS.md §10).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataStoreAppearanceSettingsRepositoryTest {

    /** The preferences file shared by the repository instances. */
    private lateinit var preferencesFile: File

    /** The repository under test, bound to the empty file. */
    private lateinit var repository: DataStoreAppearanceSettingsRepository

    /** Creates the repository on a fresh, empty preferences file. */
    @Before
    fun createRepositoryWithEmptyPreferencesFile() {
        preferencesFile = File.createTempFile("appearance-settings-test", ".preferences_pb")
        preferencesFile.delete()
        repository = createRepositoryForFile(preferencesFile)
    }

    /** Binds a repository to the preferences file [file]. */
    private fun createRepositoryForFile(file: File): DataStoreAppearanceSettingsRepository {
        val preferenceDataStore = PreferenceDataStoreFactory.create { file }
        return DataStoreAppearanceSettingsRepository(preferenceDataStore)
    }

    /**
     * Waits until the preferences file on disk contains [marker].
     *
     * DataStore flushes edits to disk asynchronously, so a fresh
     * repository instance only sees a value once the write landed.
     * Polling a real file condition (rather than sleeping) keeps the
     * test deterministic.
     */
    private fun waitForPreferencesFileToContain(file: File, marker: String) {
        val start = System.currentTimeMillis()
        while (!file.readText(Charsets.ISO_8859_1).contains(marker)) {
            val elapsed = System.currentTimeMillis() - start
            if (elapsed > PREFERENCES_FILE_WAIT_TIMEOUT_MS) {
                throw IllegalStateException(
                    "the preferences file did not contain \"$marker\" within $PREFERENCES_FILE_WAIT_TIMEOUT_MS ms",
                )
            }
            Thread.sleep(PREFERENCES_FILE_POLL_INTERVAL_MS)
        }
    }

    /** Before any choice the settings are the defaults and onboarding is pending. */
    @Test
    fun `should start with the default settings and onboarding pending`() = runBlocking {
        assertEquals(AppearanceSettings.default, repository.settings.first())
        assertFalse(repository.onboardingCompleted.first())
    }

    /** An updated choice is visible in the settings flow afterwards. */
    @Test
    fun `should keep the updated appearance settings after the update`() = runBlocking {
        val updatedSettings = AppearanceSettings(
            colorSchemeMode = ColorSchemeMode.Dark,
            textSizeLevel = TextSizeLevel.ExtraLarge,
            visualStyle = VisualStyle.HighContrast,
        )
        repository.updateSettings(updatedSettings)
        assertEquals(updatedSettings, repository.settings.first())
    }

    /** The onboarding completion flag stays set once it was written. */
    @Test
    fun `should keep the onboarding completion flag after it was set`() = runBlocking {
        repository.markOnboardingAsCompleted()
        assertTrue(repository.onboardingCompleted.first())
    }

    /** A fresh repository instance restores both persisted values.
     *
     * DataStore allows only one active store per file, so the restart is
     * simulated with a copy of the persisted file: a new DataStore on the
     * copy reads exactly the bytes the previous process wrote.
     */
    @Test
    fun `should restore the persisted values for a fresh repository instance`() = runBlocking {
        val updatedSettings = AppearanceSettings(
            colorSchemeMode = ColorSchemeMode.Light,
            textSizeLevel = TextSizeLevel.Small,
            visualStyle = VisualStyle.Normal,
        )
        repository.updateSettings(updatedSettings)
        repository.markOnboardingAsCompleted()
        waitForPreferencesFileToContain(preferencesFile, "onboarding_completed")
        val restoredFile = File.createTempFile("appearance-settings-restored", ".preferences_pb")
        restoredFile.delete()
        preferencesFile.copyTo(restoredFile, overwrite = true)
        val reopenedRepository = createRepositoryForFile(restoredFile)
        assertEquals(updatedSettings, reopenedRepository.settings.first())
        assertTrue(reopenedRepository.onboardingCompleted.first())
    }

    companion object {

        /** How long to wait for DataStore to flush the preferences file. */
        private const val PREFERENCES_FILE_WAIT_TIMEOUT_MS = 5_000L

        /** The poll interval while waiting for the preferences file flush. */
        private const val PREFERENCES_FILE_POLL_INTERVAL_MS = 50L
    }
}