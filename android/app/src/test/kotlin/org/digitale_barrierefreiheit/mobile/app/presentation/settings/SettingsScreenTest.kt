package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import android.annotation.SuppressLint
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UI component specification for the settings screen (FR-05, AC-05).
 *
 * Constructing [SettingsViewModel] inside the composable is the standard
 * way to inject the fake repository into a Compose test; the androidx
 * lint check is aimed at production composables and is suppressed here.
 */
@SuppressLint("ViewModelConstructorInComposable")
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class SettingsScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    private val repository = FakeAppearanceSettingsRepository()

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_show_the_appearance_settings_app_info_and_links() {
        composeRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(repository), onOpenExternalLink = { true })
        }
        composeRule.onNodeWithText("Erscheinungsbild").assertIsDisplayed()
        composeRule.onNodeWithText("Digitale Barrierefreiheit e.V.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("verein@digitale-barrierefreiheit.org")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verein und Rechtliches – öffnet digitale-barrierefreiheit.org im Browser")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wissenswertes – öffnet digitale-barrierefreiheit.org/kb im Browser")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mitglied werden – öffnet mitgliedsantrag.pdf im Browser")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun should_persist_a_color_scheme_change_immediately() {
        composeRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(repository), onOpenExternalLink = { true })
        }
        composeRule.onNodeWithContentDescription("Dunkel").performClick()
        assertEquals(ColorSchemeMode.Dark, repository.currentSettings.colorSchemeMode)
    }

    @Test
    fun should_persist_a_visual_style_change_immediately() {
        composeRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(repository), onOpenExternalLink = { true })
        }
        composeRule.onNodeWithContentDescription("Hoher Kontrast, Flach, ohne Schatten, Verläufe und Effekte")
            .performScrollTo().performClick()
        assertEquals(VisualStyle.HighContrast, repository.currentSettings.visualStyle)
    }

    @Test
    fun should_open_an_external_link_when_tapped() {
        var openedLink: String? = null
        composeRule.setContent {
            SettingsScreen(viewModel = SettingsViewModel(repository)) { openedLink = it; true }
        }
        composeRule.onNodeWithText("Verein und Rechtliches – öffnet digitale-barrierefreiheit.org im Browser")
            .performScrollTo().performClick()
        assertEquals("https://www.digitale-barrierefreiheit.org/", openedLink)
    }
}