package de.digitalebarrierefreiheit.app.presentation.onboarding

import de.digitalebarrierefreiheit.app.domain.model.AppearanceSettings
import de.digitalebarrierefreiheit.app.domain.model.ColorSchemeMode
import de.digitalebarrierefreiheit.app.domain.model.NotificationConsentState
import de.digitalebarrierefreiheit.app.domain.model.TextSizeLevel
import de.digitalebarrierefreiheit.app.domain.model.VisualStyle

/**
 * Immutable state of the onboarding workflow (FR-02, FR-03).
 *
 * [currentStep] addresses the active step; the three appearance values
 * are the in-memory draft (persisted only on skip or finish, AC-02a);
 * [notificationConsentState] tracks the consent outcome of FR-03.
 */
data class OnboardingUiState(
    val currentStep: OnboardingStep,
    val colorSchemeMode: ColorSchemeMode,
    val textSizeLevel: TextSizeLevel,
    val visualStyle: VisualStyle,
    val notificationConsentState: NotificationConsentState,
) {
    /**
     * The in-memory draft as appearance settings (FR-02).
     *
     * The onboarding screen applies this draft as its theme, so every
     * selection is reflected across the whole screen immediately.
     */
    val draftAppearanceSettings: AppearanceSettings
        get() = AppearanceSettings(
            colorSchemeMode = colorSchemeMode,
            textSizeLevel = textSizeLevel,
            visualStyle = visualStyle,
        )

    companion object {

        /**
         * The state on workflow start (FR-02): first step, system
         * defaults and normal style preselected.
         */
        val initial: OnboardingUiState = OnboardingUiState(
            currentStep = OnboardingStep.ColorScheme,
            colorSchemeMode = ColorSchemeMode.SystemDefault,
            textSizeLevel = TextSizeLevel.SystemDefault,
            visualStyle = VisualStyle.Normal,
            notificationConsentState = NotificationConsentState.NotRequested,
        )
    }
}