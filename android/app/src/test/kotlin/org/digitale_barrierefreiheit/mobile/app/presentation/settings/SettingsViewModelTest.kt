package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Specification for the settings view model (FR-05, AC-05).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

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
    fun `should persist an immediate color scheme change`() = runTest {
        val viewModel = SettingsViewModel(repository)
        viewModel.selectColorScheme(ColorSchemeMode.Dark)
        assertEquals(ColorSchemeMode.Dark, viewModel.appearanceSettings.value.colorSchemeMode)
        assertEquals(ColorSchemeMode.Dark, repository.currentSettings.colorSchemeMode)
    }

    @Test
    fun `should persist an immediate text size change`() = runTest {
        val viewModel = SettingsViewModel(repository)
        viewModel.selectTextSize(TextSizeLevel.ExtraLarge)
        assertEquals(TextSizeLevel.ExtraLarge, viewModel.appearanceSettings.value.textSizeLevel)
    }

    @Test
    fun `should persist an immediate visual style change`() = runTest {
        val viewModel = SettingsViewModel(repository)
        viewModel.selectVisualStyle(VisualStyle.HighContrast)
        assertEquals(VisualStyle.HighContrast, viewModel.appearanceSettings.value.visualStyle)
    }
}