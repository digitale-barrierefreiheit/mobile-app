package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.KeyboardUser
import org.digitale_barrierefreiheit.mobile.app.testsupport.MainScreenScenario
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The last words of an article whose original cannot be opened. */
private const val LAST_WORDS = "Der Originalartikel ist in dieser App nicht verlinkt."

/**
 * Accessibility specification for words that nobody can press but that the
 * keyboard has to reach (FR-02, FR-04, FR-07, D-54).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class KeyboardReadingTest {

    /** Hosts the screens. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** The person who reads. */
    private val person = KeyboardUser(composeRule)

    /** The main screen with an article that is much longer than the window. */
    private val longArticle = MainScreenScenario(
        newsArticles = listOf(
            sampleNewsArticle(title = "Langer Beitrag", body = "Noch ein Satz. ".repeat(300)),
        ),
    )

    /** The state of an onboarding that has just begun. */
    private val onboardingViewModel by lazy {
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
    fun should_read_a_long_article_to_its_end_and_back_with_a_keyboard() {
        person.opens { longArticle.Content() }
        person.takesKeyboard()
        composeRule.onNodeWithText("Langer Beitrag").requestFocus()
        person.presses(Key.Enter)
        composeRule.onNodeWithText(LAST_WORDS).assertIsNotDisplayed()

        composeRule.onNodeWithContentDescription("Zurück zur Liste").requestFocus()
        person.presses(Key.Tab)
        composeRule.onNodeWithText("Noch ein Satz.", substring = true).assertIsFocused()

        person.presses(Key.PageDown, times = 10)
        composeRule.onNodeWithText(LAST_WORDS).assertIsDisplayed()

        person.presses(Key.PageUp, times = 10)
        composeRule.onNodeWithText("Langer Beitrag").assertIsDisplayed()
    }

    @Test
    fun should_show_a_person_with_a_keyboard_where_the_new_step_begins() {
        person.opens { OnboardingScreen(onboardingViewModel, onCompleted = { }) }
        person.takesKeyboard()
        composeRule.onNodeWithText("Weiter").requestFocus()
        person.presses(Key.Enter)
        composeRule.onNodeWithText("Textgröße").assertIsFocused()
        assertTrue(composeRule.onNodeWithText("Textgröße").hasFocusRing())
    }

    @Test
    fun should_only_show_the_ring_around_a_title_once_a_person_takes_a_keyboard() {
        person.opens { OnboardingScreen(onboardingViewModel, onCompleted = { }) }
        composeRule.onNodeWithText("Weiter").performClick()
        val title = composeRule.onNodeWithText("Textgröße")
        title.assertIsFocused()
        assertFalse("a ring after a touch", title.hasFocusRing())

        person.takesKeyboard()
        title.assertIsFocused()
        assertTrue("no ring for the keyboard", title.hasFocusRing())
    }

    /** Whether the yellow line of the ring is visible around this element. */
    private fun SemanticsNodeInteraction.hasFocusRing(): Boolean {
        val picture = captureToImage().toPixelMap()
        return (0 until picture.width).any { x ->
            (0 until picture.height).any { y -> picture[x, y] == BrandColorPalette.brandYellow }
        }
    }
}
