package org.digitale_barrierefreiheit.mobile.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.domain.repository.AppearanceSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore-backed implementation of [AppearanceSettingsRepository]
 * (FR-02, FR-05, FR-06).
 *
 * Stores the three appearance preferences and the onboarding flag in a
 * local preferences file; nothing leaves the device (AGENTS.md §10).
 */
class DataStoreAppearanceSettingsRepository(
    private val preferenceDataStore: DataStore<Preferences>,
) : AppearanceSettingsRepository {

    override val settings: Flow<AppearanceSettings> =
        preferenceDataStore.data.map { preferences ->
            AppearanceSettings(
                colorSchemeMode = preferences[COLOR_SCHEME_MODE_KEY]
                    ?.let(ColorSchemeMode::fromStoredValue)
                    ?: AppearanceSettings.default.colorSchemeMode,
                textSizeLevel = preferences[TEXT_SIZE_LEVEL_KEY]
                    ?.let(TextSizeLevel::fromStoredValue)
                    ?: AppearanceSettings.default.textSizeLevel,
                visualStyle = preferences[VISUAL_STYLE_KEY]
                    ?.let(VisualStyle::fromStoredValue)
                    ?: AppearanceSettings.default.visualStyle,
            )
        }

    override val onboardingCompleted: Flow<Boolean> =
        preferenceDataStore.data.map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }

    override suspend fun updateSettings(appearanceSettings: AppearanceSettings) {
        preferenceDataStore.edit { preferences ->
            preferences[COLOR_SCHEME_MODE_KEY] = appearanceSettings.colorSchemeMode.name
            preferences[TEXT_SIZE_LEVEL_KEY] = appearanceSettings.textSizeLevel.name
            preferences[VISUAL_STYLE_KEY] = appearanceSettings.visualStyle.name
        }
    }

    override suspend fun markOnboardingAsCompleted() {
        preferenceDataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    override suspend fun completeOnboardingWithSettings(appearanceSettings: AppearanceSettings) {
        preferenceDataStore.edit { preferences ->
            preferences[COLOR_SCHEME_MODE_KEY] = appearanceSettings.colorSchemeMode.name
            preferences[TEXT_SIZE_LEVEL_KEY] = appearanceSettings.textSizeLevel.name
            preferences[VISUAL_STYLE_KEY] = appearanceSettings.visualStyle.name
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    companion object {

        /** Preference key for the color scheme mode. */
        private val COLOR_SCHEME_MODE_KEY = stringPreferencesKey("color_scheme_mode")

        /** Preference key for the text size level. */
        private val TEXT_SIZE_LEVEL_KEY = stringPreferencesKey("text_size_level")

        /** Preference key for the visual style. */
        private val VISUAL_STYLE_KEY = stringPreferencesKey("visual_style")

        /** Preference key for the onboarding completion flag. */
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
    }
}
