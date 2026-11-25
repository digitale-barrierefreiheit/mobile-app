package org.digitale_barrierefreiheit.mobile.app.presentation.splash

import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Specification for the splash view model (FR-01, AC-01, AC-02).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository = FakeAppearanceSettingsRepository()

    @BeforeEach
    fun installTestDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `should report ready after the persistence read finished`() = runTest {
        val viewModel = SplashViewModel(repository)
        assertTrue(viewModel.isReady.value)
    }

    @Test
    fun `should report an incomplete onboarding`() = runTest {
        val viewModel = SplashViewModel(repository)
        assertFalse(viewModel.onboardingCompleted.value)
    }

    @Test
    fun `should report a completed onboarding`() = runTest {
        repository.completeOnboarding()
        val viewModel = SplashViewModel(repository)
        assertTrue(viewModel.onboardingCompleted.value)
    }
}