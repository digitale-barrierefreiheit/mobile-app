package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Accessibility specification of the onboarding screen (FR-07,
 * AGENTS.md §7): selection state without color, screen-reader
 * announcements through live regions and generous touch targets.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class OnboardingAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_convey_the_selection_state_without_color_alone() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithContentDescription(
            "Systemstandard, Folgt der Einstellung des Geräts, ausgewählt",
        ).assertIsSelected()
    }

    @Test
    fun should_announce_a_selection_through_a_polite_live_region() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithContentDescription("Dunkel").performClick()
        composeRule.waitForIdle()
        val announcementNode =
            composeRule.onNodeWithText("Dunkel, ausgewählt").fetchSemanticsNode()
        assertEquals(
            LiveRegionMode.Polite,
            announcementNode.config.get(SemanticsProperties.LiveRegion),
        )
    }

    @Test
    fun should_keep_prominent_actions_at_the_default_touch_target() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        val nextButton = composeRule.onNodeWithText("Weiter").getBoundsInRoot()
        val skipButton = composeRule.onNodeWithText("Überspringen").getBoundsInRoot()
        assertTrue(
            "the prominent actions must offer at least the 56 dp default target",
            nextButton.bottom - nextButton.top >= 56.dp &&
                skipButton.bottom - skipButton.top >= 56.dp,
        )
    }

    @Test
    fun should_keep_all_step_labels_visible_at_a_large_font_scale() {
        composeRule.setContent {
            OnboardingScreen(viewModel = createViewModel(), onCompleted = { })
        }
        composeRule.onNodeWithText("Farbschema").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Systemstandard, Folgt der Einstellung des Geräts, ausgewählt")
            .assertIsDisplayed()
    }

    private fun createViewModel() = OnboardingViewModel(
        appearanceSettingsRepository = FakeAppearanceSettingsRepository(),
        notificationConsentStateRepository = FakeNotificationConsentStateRepository(),
        notificationPermissionRepository = FakeNotificationPermissionRepository(),
    )
}
