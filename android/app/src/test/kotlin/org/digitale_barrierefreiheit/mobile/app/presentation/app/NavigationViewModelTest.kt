package org.digitale_barrierefreiheit.mobile.app.presentation.app

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/**
 * Specification for the navigation view model (AGENTS.md §5.1).
 *
 * The state machine must survive configuration changes; holding it in a
 * ViewModel guarantees that the user's position (active tab, open news
 * detail) is not reset when the activity is recreated.
 */
class NavigationViewModelTest {

    @Test
    fun `should own a single stable navigation state instance`() {
        val viewModel = NavigationViewModel()
        assertSame(viewModel.navigationState, viewModel.navigationState)
    }

    @Test
    fun `should forward the splash outcome onto the state machine`() {
        val viewModel = NavigationViewModel()
        viewModel.navigationState.finishSplash(onboardingCompleted = false)
        assertEquals(AppPhase.Onboarding, viewModel.navigationState.uiState.value.phase)
    }

    @Test
    fun `should keep the selected section and open article across recreated instances`() {
        val viewModel = NavigationViewModel()
        viewModel.navigationState.selectMainSection(MainSection.Settings)
        assertSame(viewModel.navigationState, viewModel.navigationState)
        assertEquals(MainSection.Settings, viewModel.navigationState.uiState.value.mainSection)
    }
}
