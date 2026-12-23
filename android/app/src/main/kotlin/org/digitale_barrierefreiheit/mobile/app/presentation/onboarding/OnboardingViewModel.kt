package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.domain.repository.AppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationPermissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * View model of the onboarding workflow (FR-02, FR-03).
 *
 * Holds the in-memory draft of the appearance settings, drives the step
 * navigation (one decision per step) and maps the system permission
 * outcome onto the consent state. The draft is persisted only when the
 * workflow ends via skip or finish (AC-02a). The draft is seeded from
 * the persisted settings and the consent state from the system and the
 * persisted consent decision on every start (FR-03, §6.1).
 */
class OnboardingViewModel(
    private val appearanceSettingsRepository: AppearanceSettingsRepository,
    private val notificationConsentStateRepository: NotificationConsentStateRepository,
    private val notificationPermissionRepository: NotificationPermissionRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(OnboardingUiState.initial)

    /** The current onboarding state. */
    val uiState: StateFlow<OnboardingUiState> = mutableUiState.asStateFlow()

    init {
        seedDraftFromPersistedSettings()
        seedNotificationConsentState()
    }

    /** Selects the color scheme in the draft (FR-02). */
    fun selectColorScheme(colorSchemeMode: ColorSchemeMode) {
        mutableUiState.value = mutableUiState.value.copy(colorSchemeMode = colorSchemeMode)
    }

    /** Selects the text size level in the draft (FR-02). */
    fun selectTextSize(textSizeLevel: TextSizeLevel) {
        mutableUiState.value = mutableUiState.value.copy(textSizeLevel = textSizeLevel)
    }

    /** Selects the visual style in the draft (FR-02). */
    fun selectVisualStyle(visualStyle: VisualStyle) {
        mutableUiState.value = mutableUiState.value.copy(visualStyle = visualStyle)
    }

    /** Moves one step forward; stays on the last step (FR-02). */
    fun next() {
        val steps = OnboardingStep.entries
        val currentIndex = steps.indexOf(mutableUiState.value.currentStep)
        if (currentIndex < steps.lastIndex) {
            mutableUiState.value = mutableUiState.value.copy(currentStep = steps[currentIndex + 1])
        }
    }

    /** Moves one step back; stays on the first step (FR-02). */
    fun previous() {
        val steps = OnboardingStep.entries
        val currentIndex = steps.indexOf(mutableUiState.value.currentStep)
        if (currentIndex > 0) {
            mutableUiState.value = mutableUiState.value.copy(currentStep = steps[currentIndex - 1])
        }
    }

    /**
     * Marks the consent request as pending (FR-03).
     *
     * The screen triggers the system dialog exactly when this is called.
     */
    fun requestNotificationPermission() {
        mutableUiState.value = mutableUiState.value.copy(
            notificationConsentState = NotificationConsentState.RequestPending,
        )
    }

    /**
     * Maps the system permission result onto the consent state (FR-03).
     *
     * The outcome is persisted, so the consent decision survives restarts
     * (FR-03, FR-06).
     *
     * @param granted whether the system granted the permission.
     * @param rationaleAvailable whether the system reports a re-askable
     *        denial (false means the user chose „Niemals wieder“).
     */
    fun onPermissionRequestResult(granted: Boolean, rationaleAvailable: Boolean) {
        val consentState = when {
            granted -> NotificationConsentState.Granted
            rationaleAvailable -> NotificationConsentState.Denied
            else -> NotificationConsentState.PermanentlyDenied
        }
        mutableUiState.value = mutableUiState.value.copy(notificationConsentState = consentState)
        viewModelScope.launch {
            notificationConsentStateRepository.persistConsentState(consentState)
        }
    }

    /**
     * Reads the notification permission from the system again (FR-03).
     *
     * The person can change it in the system settings while the app waits
     * in the background; without this, the step would keep saying that
     * notifications are not allowed. An open system dialog is left alone,
     * because it reports its result itself.
     */
    fun refreshNotificationConsentState() {
        val knownState = mutableUiState.value.notificationConsentState
        if (knownState == NotificationConsentState.RequestPending) return
        mutableUiState.value = mutableUiState.value.copy(
            notificationConsentState = resolvedConsentState(knownState),
        )
    }

    /**
     * Ends the workflow without further questions (D-08): persists the
     * current draft and marks onboarding completed (AC-02a).
     */
    fun skip() {
        persistDraftAndMarkCompleted()
    }

    /**
     * Finishes the workflow after the consent step: persists the draft
     * and marks onboarding completed (FR-02, AC-02a).
     */
    fun finish() {
        persistDraftAndMarkCompleted()
    }

    /**
     * Persists the current draft and marks onboarding completed in one
     * atomic write (AC-02a), so a crash can never leave new appearance
     * settings behind an uncompleted onboarding flag.
     */
    private fun persistDraftAndMarkCompleted() {
        val draft = mutableUiState.value.draftAppearanceSettings
        viewModelScope.launch {
            appearanceSettingsRepository.completeOnboardingWithSettings(draft)
        }
    }

    /**
     * Seeds the draft from the persisted settings (AC-02a), so a
     * re-opened onboarding resumes with the current values instead of
     * silently resetting the user's choices.
     */
    private fun seedDraftFromPersistedSettings() {
        viewModelScope.launch {
            val persistedSettings = appearanceSettingsRepository.settings.first()
            mutableUiState.value = mutableUiState.value.copy(
                colorSchemeMode = persistedSettings.colorSchemeMode,
                textSizeLevel = persistedSettings.textSizeLevel,
                visualStyle = persistedSettings.visualStyle,
            )
        }
    }

    /**
     * Seeds the consent state from the system permission state and the
     * persisted consent decision (FR-03, §6.1): a granted permission
     * skips the request entirely, an ungranted one resumes with the
     * persisted outcome when there is one.
     */
    private fun seedNotificationConsentState() {
        viewModelScope.launch {
            val persistedState = notificationConsentStateRepository.persistedConsentState()
            mutableUiState.value = mutableUiState.value.copy(
                notificationConsentState = resolvedConsentState(
                    knownState = persistedState ?: NotificationConsentState.NotRequested,
                ),
            )
        }
    }

    /**
     * The consent state that fits [knownState], the last decision the app
     * knows of, and what the system allows right now.
     *
     * The system has the last word: a consent that the person has taken
     * back in the system settings counts as not given.
     */
    private fun resolvedConsentState(
        knownState: NotificationConsentState,
    ): NotificationConsentState {
        val systemState = notificationPermissionRepository.readCurrentState()
        return when {
            systemState == NotificationPermissionState.Granted -> NotificationConsentState.Granted
            knownState == NotificationConsentState.Granted -> NotificationConsentState.Denied
            else -> knownState
        }
    }

    companion object {

        /**
         * Creates a [ViewModelProvider.Factory] bound to the repositories
         * of the onboarding workflow.
         */
        fun createFactory(
            appearanceSettingsRepository: AppearanceSettingsRepository,
            notificationConsentStateRepository: NotificationConsentStateRepository,
            notificationPermissionRepository: NotificationPermissionRepository,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return OnboardingViewModel(
                        appearanceSettingsRepository,
                        notificationConsentStateRepository,
                        notificationPermissionRepository,
                    ) as T
                }
            }
    }
}
