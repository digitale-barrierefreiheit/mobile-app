package org.digitale_barrierefreiheit.mobile.app.presentation.app

import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification for the navigation state machine (AGENTS.md §5.1, FR-01…FR-05).
 */
class AppNavigationStateTest {

    @Test
    fun `should start in the splash phase`() {
        val navigationState = AppNavigationState()
        assertEquals(AppPhase.Splash, navigationState.uiState.value.phase)
        assertEquals(MainSection.News, navigationState.uiState.value.mainSection)
        assertNull(navigationState.uiState.value.selectedNewsArticle)
    }

    @Test
    fun `should go to onboarding when onboarding is not completed`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = false)
        assertEquals(AppPhase.Onboarding, navigationState.uiState.value.phase)
    }

    @Test
    fun `should go to main when onboarding is completed`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        assertEquals(AppPhase.Main, navigationState.uiState.value.phase)
    }

    @Test
    fun `should go to main after onboarding finishes`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = false)
        navigationState.finishOnboarding()
        assertEquals(AppPhase.Main, navigationState.uiState.value.phase)
    }

    @Test
    fun `should switch between the main sections`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        navigationState.selectMainSection(MainSection.Settings)
        assertEquals(MainSection.Settings, navigationState.uiState.value.mainSection)
        navigationState.selectMainSection(MainSection.News)
        assertEquals(MainSection.News, navigationState.uiState.value.mainSection)
    }

    @Test
    fun `should open and close a news detail`() = runTest(UnconfinedTestDispatcher()) {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        val newsArticle = sampleNewsArticle()
        navigationState.openNewsArticle(newsArticle)
        assertEquals(newsArticle, navigationState.uiState.value.selectedNewsArticle)
        navigationState.closeNewsArticle()
        assertNull(navigationState.uiState.value.selectedNewsArticle)
    }

    @Test
    fun `should close an open detail when the user switches tabs`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        navigationState.openNewsArticle(sampleNewsArticle())
        navigationState.selectMainSection(MainSection.Settings)
        assertNull(navigationState.uiState.value.selectedNewsArticle)
    }

    @Test
    fun `should go back from an article to the news list`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        navigationState.openNewsArticle(sampleNewsArticle())
        assertTrue(navigationState.uiState.value.canNavigateBack)
        navigationState.navigateBack()
        assertNull(navigationState.uiState.value.selectedNewsArticle)
        assertEquals(MainSection.News, navigationState.uiState.value.mainSection)
    }

    @Test
    fun `should go back from the settings to the news list`() {
        val navigationState = AppNavigationState()
        navigationState.finishSplash(onboardingCompleted = true)
        navigationState.selectMainSection(MainSection.Settings)
        assertTrue(navigationState.uiState.value.canNavigateBack)
        navigationState.navigateBack()
        assertEquals(MainSection.News, navigationState.uiState.value.mainSection)
    }

    @Test
    fun `should leave going back to the device on the news list and before the main phase`() {
        val navigationState = AppNavigationState()
        assertFalse(navigationState.uiState.value.canNavigateBack)
        navigationState.finishSplash(onboardingCompleted = true)
        assertFalse(navigationState.uiState.value.canNavigateBack)
        val stateBefore = navigationState.uiState.value
        navigationState.navigateBack()
        assertEquals(stateBefore, navigationState.uiState.value)
    }

    private fun sampleNewsArticle(): NewsArticle = NewsArticle(
        identifier = "sample-article",
        title = "Beispiel-Titel",
        publishedAt = "2026-03-10",
        body = "Beispiel-Text.",
        originalArticleUrl = null,
    )
}
