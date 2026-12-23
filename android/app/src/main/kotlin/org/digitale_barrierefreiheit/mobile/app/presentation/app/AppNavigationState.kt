package org.digitale_barrierefreiheit.mobile.app.presentation.app

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The single navigation state machine of the app (AGENTS.md §5.1).
 *
 * Screens render the emitted [uiState] and forward user intents to the
 * methods of this class; they never navigate themselves. The machine
 * moves through [AppPhase.Splash], then to [AppPhase.Onboarding] or
 * [AppPhase.Main], and inside the main phase switches between
 * [MainSection.News] and [MainSection.Settings] (FR-02 … FR-05).
 */
class AppNavigationState {

    private val mutableUiState: MutableStateFlow<AppNavigationUiState> =
        MutableStateFlow(AppNavigationUiState.initial)

    /** The current navigation state, emitted on every transition. */
    val uiState: StateFlow<AppNavigationUiState> = mutableUiState.asStateFlow()

    /**
     * Ends the splash phase (FR-01).
     *
     * Goes to [AppPhase.Onboarding] when onboarding has not been
     * completed yet, otherwise to [AppPhase.Main] (FR-02).
     */
    fun finishSplash(onboardingCompleted: Boolean) {
        mutableUiState.value = mutableUiState.value.copy(
            phase = if (onboardingCompleted) AppPhase.Main else AppPhase.Onboarding,
        )
    }

    /** Ends the onboarding workflow and moves to [AppPhase.Main]. */
    fun finishOnboarding() {
        mutableUiState.value = mutableUiState.value.copy(phase = AppPhase.Main)
    }

    /**
     * Switches the active main section (FR-04, FR-05).
     *
     * Closing an open news detail first, so switching tabs never keeps a
     * stale detail behind the user.
     */
    fun selectMainSection(mainSection: MainSection) {
        mutableUiState.value = mutableUiState.value.copy(
            mainSection = mainSection,
            selectedNewsArticle = null,
        )
    }

    /** Opens the detail of [newsArticle] inside the news section (FR-04). */
    fun openNewsArticle(newsArticle: NewsArticle) {
        mutableUiState.value = mutableUiState.value.copy(
            mainSection = MainSection.News,
            selectedNewsArticle = newsArticle,
        )
    }

    /** Closes the open news detail and returns to the news list (FR-04). */
    fun closeNewsArticle() {
        mutableUiState.value = mutableUiState.value.copy(selectedNewsArticle = null)
    }

    /**
     * Goes back one step when the person uses the back gesture or button
     * of the device (D-46): from an article to the news list, and from the
     * settings to the news list, which is where the app starts.
     *
     * Does nothing on the news list itself, where the device closes the
     * app as usual.
     */
    fun navigateBack() {
        if (mutableUiState.value.canNavigateBack) selectMainSection(MainSection.News)
    }
}
