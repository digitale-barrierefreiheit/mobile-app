package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Accessibility specification of the onboarding screen (FR-07,
 * AGENTS.md §7): selection state without color, headings, focus and
 * spoken results for screen readers, and generous touch targets.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class OnboardingAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** The view model of the shown onboarding. */
    private val viewModel by lazy {
        OnboardingViewModel(
            appearanceSettingsRepository = FakeAppearanceSettingsRepository(),
            notificationConsentStateRepository = FakeNotificationConsentStateRepository(),
            notificationPermissionRepository = FakeNotificationPermissionRepository(),
        )
    }

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_offer_the_options_as_radio_buttons_with_their_state() {
        showOnboarding()
        val selectedOption = composeRule.onNodeWithText("Systemstandard").asAssistiveTechnologyNode()
        val otherOption = composeRule.onNodeWithText("Dunkel").asAssistiveTechnologyNode()
        assertEquals("RadioButton", selectedOption.controlName)
        assertTrue(selectedOption.isChecked)
        assertFalse(otherOption.isChecked)
        assertTrue(otherOption.press())
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Dunkel").assertIsSelected()
        assertTrue(otherOption.isChecked)
        assertFalse(selectedOption.isChecked)
    }

    @Test
    fun should_speak_every_option_once_and_without_its_state_as_text() {
        showOnboarding()
        val option = composeRule.onNodeWithText("Systemstandard").asAssistiveTechnologyNode()
        assertEquals("Systemstandard, Folgt der Einstellung des Geräts", option.text)
        assertEquals("", option.label)
        composeRule.onNodeWithText("ausgewählt", substring = true).assertDoesNotExist()
    }

    @Test
    fun should_offer_counter_and_title_of_the_step_as_one_heading() {
        showOnboarding()
        val stepTitle = composeRule.onNodeWithText("Farbschema").asAssistiveTechnologyNode()
        assertTrue(stepTitle.isHeading)
        assertEquals("Schritt 1 von 4, Farbschema", stepTitle.text)
    }

    @Test
    fun should_move_the_focus_to_the_title_of_the_next_step() {
        showOnboarding()
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.onNodeWithText("Textgröße").assertIsFocused()
        composeRule.onNodeWithText("Zurück").performClick()
        composeRule.onNodeWithText("Farbschema").assertIsFocused()
    }

    @Test
    fun should_name_the_screen_for_screen_readers() {
        showOnboarding()
        val screen = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
        assertEquals("Einrichtung", screen.asAssistiveTechnologyNode().screenTitle)
    }

    @Test
    fun should_speak_the_result_of_the_permission_request() {
        val screenReader = SimulatedScreenReader(composeRule.activity)
        showOnboarding()
        repeat(3) { composeRule.onNodeWithText("Weiter").performClick() }
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            viewModel.onPermissionRequestResult(granted = false, rationaleAvailable = true)
        }
        composeRule.waitForIdle()
        assertEquals(
            listOf(
                "Benachrichtigungen wurden abgelehnt. " +
                    "Sie können die Erlaubnis später in den Systemeinstellungen erteilen.",
            ),
            screenReader.spokenMessages,
        )
    }

    @Test
    fun should_keep_prominent_actions_at_the_default_touch_target() {
        showOnboarding()
        listOf("Weiter", "Überspringen").forEach { action ->
            val button = composeRule.onNodeWithText(action).getBoundsInRoot()
            assertTrue(
                "$action must offer at least the 56 dp default target",
                button.bottom - button.top >= 56.dp,
            )
        }
    }

    @Test
    fun should_start_every_step_at_its_top() {
        showOnboarding()
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.onNodeWithText("Extra groß").performScrollTo()
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.onNodeWithText("Gestaltung").assertIsDisplayed()
    }

    /** Shows the onboarding from its first step. */
    private fun showOnboarding() {
        composeRule.setContent { OnboardingScreen(viewModel = viewModel, onCompleted = { }) }
        composeRule.waitForIdle()
    }
}
