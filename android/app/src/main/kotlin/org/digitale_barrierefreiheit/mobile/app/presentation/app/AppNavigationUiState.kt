package org.digitale_barrierefreiheit.mobile.app.presentation.app

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle

/**
 * Immutable snapshot of the top-level navigation state (AGENTS.md §5.1).
 *
 * [phase] is the active top-level phase, [mainSection] the active tab of
 * the main phase, [selectedNewsArticle] the open news detail (FR-04).
 */
data class AppNavigationUiState(
    val phase: AppPhase,
    val mainSection: MainSection,
    val selectedNewsArticle: NewsArticle?,
) {

    /**
     * Whether going back leads to an earlier screen of the app instead of
     * closing it (FR-04, FR-05, D-46).
     */
    val canNavigateBack: Boolean
        get() = phase == AppPhase.Main &&
            (selectedNewsArticle != null || mainSection != MainSection.News)

    companion object {

        /** The state before the splash phase finished. */
        val initial: AppNavigationUiState =
            AppNavigationUiState(AppPhase.Splash, MainSection.News, null)
    }
}
