package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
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
import org.robolectric.annotation.GraphicsMode

/**
 * UI component specification for the onboarding workflow (FR-02, FR-03,
 * D-08, AC-02a, AC-02b).
 *
 * The live reflection of the draft across the whole screen (not only the
 * preview pane) is covered by the text-size geometry test here and by
 * the theme variant tests for the variant mapping: the onboarding screen
 * applies the draft through the same [AppearanceTheme] as the root
 * screen.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class OnboardingScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    private val repository = FakeAppearanceSettingsRepository()

    private val consentStateRepository = FakeNotificationConsentStateRepository()

    private val permissionRepository = FakeNotificationPermissionRepository()

    /** Creates the view model with the test doubles. */
    private fun createViewModel() = OnboardingViewModel(
        appearanceSettingsRepository = repository,
        notificationConsentStateRepository = consentStateRepository,
        notificationPermissionRepository = permissionRepository,
    )

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_preselect_the_system_defaults_on_first_start() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Schritt 1 von 4").assertIsDisplayed()
        composeRule.onNodeWithText("Farbschema").assertIsDisplayed()
        composeRule.onNodeWithText("Systemstandard").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun should_move_to_the_next_step_when_continuing() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.onNodeWithText("Schritt 2 von 4").assertIsDisplayed()
        composeRule.onNodeWithText("Textgröße").assertIsDisplayed()
    }

    @Test
    fun should_move_back_to_the_previous_step() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.onNodeWithText("Zurück").performClick()
        composeRule.onNodeWithText("Schritt 1 von 4").assertIsDisplayed()
    }

    @Test
    fun should_not_offer_going_back_on_the_first_step() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Zurück").assertDoesNotExist()
    }

    @Test
    fun should_go_back_one_step_with_the_back_gesture_of_the_device() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Weiter").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.onNodeWithText("Schritt 1 von 4").assertIsDisplayed()
        assertFalse("the app must stay open", composeRule.activity.isFinishing)
    }

    @Test
    fun should_show_the_skip_action_at_all_times() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Überspringen").assertIsDisplayed()
    }

    @Test
    fun should_persist_the_current_values_when_skipping() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Dunkel").performClick()
        composeRule.onNodeWithText("Überspringen").performClick()
        assertEquals(ColorSchemeMode.Dark, repository.currentSettings.colorSchemeMode)
        assertEquals(1, repository.markOnboardingAsCompletedCount)
    }

    @Test
    fun should_show_the_notification_step_after_the_appearance_steps() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        repeat(3) { composeRule.onNodeWithText("Weiter").performClick() }
        composeRule.onNodeWithText("Benachrichtigungen").assertIsDisplayed()
        composeRule.onNodeWithText("Erlauben").assertIsDisplayed()
        composeRule.onNodeWithText("Fertig").assertIsDisplayed()
    }

    @Test
    fun should_notice_a_permission_that_was_given_in_the_system_settings() {
        consentStateRepository.persistedState = NotificationConsentState.PermanentlyDenied
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        repeat(3) { composeRule.onNodeWithText("Weiter").performClick() }
        composeRule.onNodeWithText(
            "Benachrichtigungen sind nicht erlaubt. " +
                "Sie können sie in den Systemeinstellungen erlauben.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Zu den Systemeinstellungen").assertIsDisplayed()
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        permissionRepository.systemPermissionState = NotificationPermissionState.Granted
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.onNodeWithText("Zu den Systemeinstellungen").assertDoesNotExist()
        composeRule.onNodeWithText("Benachrichtigungen sind erlaubt.", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun should_reflect_the_selected_text_size_across_the_whole_screen() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Weiter").performClick()
        val normalTitleBounds = composeRule.onNodeWithText("Textgröße").getBoundsInRoot()
        composeRule.onNodeWithText("Extra groß").performClick()
        composeRule.waitForIdle()
        val largeTitleBounds = composeRule.onNodeWithText("Textgröße").getBoundsInRoot()
        assertTrue(
            "the step title must grow with the selected text size",
            largeTitleBounds.bottom - largeTitleBounds.top >
                normalTitleBounds.bottom - normalTitleBounds.top,
        )
    }
}
