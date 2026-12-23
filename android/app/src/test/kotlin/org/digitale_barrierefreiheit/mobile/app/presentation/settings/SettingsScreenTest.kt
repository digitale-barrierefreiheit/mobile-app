package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.SimulatedScreenReader
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.asAssistiveTechnologyNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UI component specification for the settings screen (FR-05, FR-07, AC-05).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class SettingsScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    private val repository = FakeAppearanceSettingsRepository()

    /** The addresses that the screen wanted to open, in order. */
    private val openedAddresses = mutableListOf<String>()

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
        showSettings()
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
        showSettings()
        composeRule.onNodeWithText("Dunkel").performClick()
        assertEquals(ColorSchemeMode.Dark, repository.currentSettings.colorSchemeMode)
    }

    @Test
    fun should_persist_a_visual_style_change_immediately() {
        showSettings()
        composeRule.onNodeWithText("Hoher Kontrast").performScrollTo().performClick()
        assertEquals(VisualStyle.HighContrast, repository.currentSettings.visualStyle)
    }

    @Test
    fun should_open_an_external_link_when_tapped() {
        showSettings()
        composeRule.onNodeWithText("Verein und Rechtliches – öffnet digitale-barrierefreiheit.org im Browser")
            .performScrollTo().performClick()
        assertEquals(listOf("https://www.digitale-barrierefreiheit.org/"), openedAddresses)
    }

    @Test
    fun should_start_a_mail_or_a_call_when_the_contact_is_pressed() {
        showSettings()
        val mailRow =
            composeRule.onNodeWithText("verein@digitale-barrierefreiheit.org").performScrollTo()
        assertEquals("E-Mail schreiben", mailRow.asAssistiveTechnologyNode().pressLabel)
        mailRow.performClick()
        val phoneRow = composeRule.onNodeWithText("0911 477 94 24-0").performScrollTo()
        assertEquals("Anrufen", phoneRow.asAssistiveTechnologyNode().pressLabel)
        phoneRow.performClick()
        assertEquals(
            listOf("mailto:verein@digitale-barrierefreiheit.org", "tel:+4991147794240"),
            openedAddresses,
        )
    }

    @Test
    fun should_say_next_to_the_contact_when_the_device_has_no_app_for_it() {
        val screenReader = SimulatedScreenReader(composeRule.activity)
        showSettings(deviceHasApps = false)
        composeRule.onNodeWithText("0911 477 94 24-0").performScrollTo().performClick()
        composeRule.waitForIdle()
        val failureText =
            "Auf diesem Gerät gibt es keine App zum Telefonieren. Unsere Nummer ist: 0911 477 94 24-0"
        composeRule.onNodeWithText(failureText).assertIsDisplayed()
        assertEquals(listOf(failureText), screenReader.spokenMessages)
    }

    @Test
    fun should_offer_every_title_as_a_heading() {
        showSettings()
        val screenTitle = composeRule.onNodeWithText("Einstellungen").asAssistiveTechnologyNode()
        assertTrue(screenTitle.isHeading)
        listOf(
            "Erscheinungsbild", "Farbschema", "Textgröße", "Gestaltung", "App-Info", "Links",
        ).forEach { title ->
            val heading =
                composeRule.onNodeWithText(title).performScrollTo().asAssistiveTechnologyNode()
            assertTrue("$title must be a heading", heading.isHeading)
        }
    }

    @Test
    fun should_speak_label_and_value_of_the_app_info_together() {
        showSettings()
        val versionRow = composeRule.onNodeWithText("Version").performScrollTo()
        assertEquals("Version, 1.0.0", versionRow.asAssistiveTechnologyNode().text)
    }

    /**
     * Shows the settings on a device that has apps for all addresses, or
     * for none of them.
     */
    private fun showSettings(deviceHasApps: Boolean = true) {
        val viewModel = SettingsViewModel(repository)
        composeRule.setContent {
            SettingsScreen(viewModel = viewModel) { address ->
                openedAddresses += address
                deviceHasApps
            }
        }
        composeRule.waitForIdle()
    }
}
