package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.roundToIntRect
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FocusPictures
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Accessibility specification for people who use a keyboard instead of a
 * finger (FR-07, AGENTS.md §7.5, D-54): they always see where they are.
 *
 * The screens are drawn as on a device. The window is so high that nothing
 * has to scroll, and it has one pixel per dp.
 *
 * @param colorSchemeMode light or dark.
 * @param visualStyle with or without high contrast.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h1800dp-mdpi")
class KeyboardFocusTest(
    private val colorSchemeMode: ColorSchemeMode,
    private val visualStyle: VisualStyle,
) {

    /** Hosts the screens. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** The person who moves the focus. */
    private val person = KeyboardUser(composeRule)

    /** The main screen with one news item, in the appearance of this test. */
    private val scenario = MainScreenScenario(
        newsArticles = listOf(
            sampleNewsArticle(
                title = "Stammtisch in Nürnberg",
                originalArticleUrl = "https://www.digitale-barrierefreiheit.org/kb",
            ),
        ),
        appearanceSettings = AppearanceSettings.default.copy(
            colorSchemeMode = colorSchemeMode,
            visualStyle = visualStyle,
        ),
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
    fun should_show_the_focus_in_the_news_list() {
        person.opens { scenario.Content() }
        person.takesKeyboard()
        assertFocusIsClearEverywhere()
    }

    @Test
    fun should_show_the_focus_in_an_article() {
        person.opens { scenario.Content() }
        person.takesKeyboard()
        composeRule.onNodeWithText("Stammtisch in Nürnberg").performClick()
        assertFocusIsClearEverywhere()
    }

    @Test
    fun should_show_the_focus_in_the_settings() {
        person.opens { scenario.Content() }
        person.takesKeyboard()
        composeRule.onNode(hasText("Einstellungen") and isSelectable()).performClick()
        assertFocusIsClearEverywhere()
    }

    @Test
    fun should_show_the_focus_in_the_onboarding() {
        val viewModel = OnboardingViewModel(
            appearanceSettingsRepository = FakeAppearanceSettingsRepository(),
            notificationConsentStateRepository = FakeNotificationConsentStateRepository(),
            notificationPermissionRepository = FakeNotificationPermissionRepository(),
        )
        viewModel.selectColorScheme(colorSchemeMode)
        viewModel.selectVisualStyle(visualStyle)
        person.opens { OnboardingScreen(viewModel = viewModel, onCompleted = { }) }
        person.takesKeyboard()
        assertFocusIsClearEverywhere()
    }

    /**
     * Moves the focus through the whole screen and checks every stop.
     */
    private fun assertFocusIsClearEverywhere() {
        val elements = composeRule.onAllNodes(isFocusable())
        val elementCount = elements.fetchSemanticsNodes().size
        assertTrue("the keyboard does not stop anywhere", elementCount > 0)
        val problems = (0 until elementCount).mapNotNull { index ->
            elements[(index + 1) % elementCount].requestFocus()
            elements[index].focusProblem()
        }
        assertEquals(emptyList<String>(), problems)
    }

    /**
     * What is wrong with the sign for the focus on this element, which does
     * not have the focus yet; null when the sign is clear and leaves the
     * words readable.
     */
    private fun SemanticsNodeInteraction.focusProblem(): String? {
        composeRule.waitForIdle()
        val unfocused = captureToImage().toPixelMap()
        requestFocus()
        composeRule.waitForIdle()
        val pictures = FocusPictures(unfocused = unfocused, focused = captureToImage().toPixelMap())
        return when {
            !pictures.isFocusClear -> "the focus is hard to see on: ${spokenWords()}"
            wordAreas().any { !pictures.keepsLettersIn(it) } -> "the focus covers words on: ${spokenWords()}"
            else -> null
        }
    }

    /** The words by which people know this element. */
    private fun SemanticsNodeInteraction.spokenWords(): String =
        fetchSemanticsNode().config.run {
            getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
                ?: getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()
        }

    /** Where the words of this element stand, measured from its corner. */
    private fun SemanticsNodeInteraction.wordAreas(): List<IntRect> {
        val elementArea = fetchSemanticsNode().boundsInRoot
        return composeRule
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .filter { elementArea.contains(it.center) }
            .map { it.translate(-elementArea.topLeft).roundToIntRect() }
    }

    companion object {

        /** Light and dark, each without and with high contrast. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun appearances(): List<Array<Any>> =
            listOf(ColorSchemeMode.Light, ColorSchemeMode.Dark).flatMap { colorSchemeMode ->
                VisualStyle.entries.map { visualStyle -> arrayOf(colorSchemeMode, visualStyle) }
            }
    }
}
