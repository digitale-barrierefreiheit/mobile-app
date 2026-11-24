package de.digitalebarrierefreiheit.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.digitalebarrierefreiheit.app.domain.model.ColorSchemeMode
import de.digitalebarrierefreiheit.app.domain.model.TextSizeLevel
import de.digitalebarrierefreiheit.app.domain.model.VisualStyle
import de.digitalebarrierefreiheit.app.domain.repository.AppearanceSettingsRepository
import de.digitalebarrierefreiheit.app.domain.model.AppearanceSettings
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * View model of the settings screen (FR-05).
 *
 * Exposes the persisted appearance settings and persists every change
 * immediately, so all three appearance settings from FR-02 are fully
 * editable at any time (AC-05).
 */
class SettingsViewModel(
    private val appearanceSettingsRepository: AppearanceSettingsRepository,
) : ViewModel() {

    /** The current persisted appearance settings (FR-05, FR-06). */
    val appearanceSettings: StateFlow<AppearanceSettings> =
        appearanceSettingsRepository.settings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppearanceSettings.default,
        )

    /** Selects the color scheme and persists it immediately (FR-05). */
    fun selectColorScheme(colorSchemeMode: ColorSchemeMode) {
        updateAndPersist { it.copy(colorSchemeMode = colorSchemeMode) }
    }

    /** Selects the text size level and persists it immediately (FR-05). */
    fun selectTextSize(textSizeLevel: TextSizeLevel) {
        updateAndPersist { it.copy(textSizeLevel = textSizeLevel) }
    }

    /** Selects the visual style and persists it immediately (FR-05). */
    fun selectVisualStyle(visualStyle: VisualStyle) {
        updateAndPersist { it.copy(visualStyle = visualStyle) }
    }

    private fun updateAndPersist(transform: (AppearanceSettings) -> AppearanceSettings) {
        val updated = transform(appearanceSettings.value)
        viewModelScope.launch {
            appearanceSettingsRepository.updateSettings(updated)
        }
    }

    companion object {

        /**
         * Creates a [ViewModelProvider.Factory] bound to [appearanceSettingsRepository].
         */
        fun createFactory(appearanceSettingsRepository: AppearanceSettingsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(appearanceSettingsRepository) as T
                }
            }
    }
}