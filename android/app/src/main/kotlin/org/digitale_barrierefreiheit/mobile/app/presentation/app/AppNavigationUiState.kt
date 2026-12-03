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

    companion object {

        /** The state before the splash phase finished. */
        val initial: AppNavigationUiState =
            AppNavigationUiState(AppPhase.Splash, MainSection.News, null)
    }
}