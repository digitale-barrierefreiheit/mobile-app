package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.tornWords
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
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Accessibility specification of the onboarding at the largest text that
 * a person can choose: 200 % on the device and „Extra groß“ in the app
 * (FR-02, FR-07, AC-02b).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class OnboardingLargestTextTest {

    /** Hosts the onboarding screen. */
    private val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** Sets the text size of the device before the activity starts. */
    @get:Rule
    val rules: RuleChain =
        RuleChain.outerRule(DeviceFontScale(DeviceFontScale.LARGEST)).around(composeRule)

    @Before
    fun installTestDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun should_show_the_question_and_the_first_option_without_scrolling() {
        showOnboarding()
        composeRule.onNodeWithText("Farbschema").assertIsDisplayed()
        composeRule.onAllNodes(isSelectable()).onFirst().assertIsDisplayed()
    }

    @Test
    fun should_let_the_person_reach_every_action() {
        showOnboarding()
        composeRule.onNodeWithText("Überspringen").performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasText("Weiter")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun should_keep_the_chosen_text_size_in_view() {
        showOnboarding(textSizeLevel = TextSizeLevel.Small)
        composeRule.onNodeWithText("Weiter").performScrollTo().performClick()
        val largestOption = composeRule.onNodeWithText("Extra groß")
        largestOption.performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(largestOption.getUnclippedBoundsInRoot(), largestOption.getBoundsInRoot())
    }

    @Test
    fun should_not_tear_words_apart() {
        showOnboarding()
        repeat(4) {
            assertEquals(emptyList<String>(), composeRule.tornWords())
            composeRule.onNode(hasText("Weiter") or hasText("Fertig")).performScrollTo().performClick()
        }
    }

    /** Shows the first step with the largest text of the app, or with [textSizeLevel]. */
    private fun showOnboarding(textSizeLevel: TextSizeLevel = TextSizeLevel.ExtraExtraLarge) {
        val viewModel = OnboardingViewModel(
            appearanceSettingsRepository = FakeAppearanceSettingsRepository(),
            notificationConsentStateRepository = FakeNotificationConsentStateRepository(),
            notificationPermissionRepository = FakeNotificationPermissionRepository(),
        )
        viewModel.selectTextSize(textSizeLevel)
        composeRule.setContent { OnboardingScreen(viewModel = viewModel, onCompleted = { }) }
        composeRule.waitForIdle()
    }
}
