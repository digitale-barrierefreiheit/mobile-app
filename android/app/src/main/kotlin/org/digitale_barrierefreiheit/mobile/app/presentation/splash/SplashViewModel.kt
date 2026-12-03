package org.digitale_barrierefreiheit.mobile.app.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import org.digitale_barrierefreiheit.mobile.app.domain.repository.AppearanceSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * State of the splash screen (FR-01).
 *
 * The splash stays visible until the appearance settings and the
 * onboarding flag have been read from the local store; then the root
 * screen moves to the next logical phase (AC-02: no dead end).
 */
class SplashViewModel(
    private val appearanceSettingsRepository: AppearanceSettingsRepository,
) : ViewModel() {

    private val mutableIsReady = MutableStateFlow(false)

    private val mutableOnboardingCompleted = MutableStateFlow(false)

    /** Whether the initial persistence read is done and the app can continue. */
    val isReady: StateFlow<Boolean> = mutableIsReady.asStateFlow()

    /** Whether onboarding has already been completed (FR-02). */
    val onboardingCompleted: StateFlow<Boolean> = mutableOnboardingCompleted.asStateFlow()

    init {
        viewModelScope.launch {
            val completed = appearanceSettingsRepository.onboardingCompleted.first()
            appearanceSettingsRepository.settings.first()
            mutableOnboardingCompleted.value = completed
            mutableIsReady.value = true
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
                    return SplashViewModel(appearanceSettingsRepository) as T
                }
            }
    }
}