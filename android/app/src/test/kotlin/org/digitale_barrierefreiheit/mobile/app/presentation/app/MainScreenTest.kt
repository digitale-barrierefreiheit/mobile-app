package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UI component specification of the main screen with its two sections
 * (FR-04, FR-05, AGENTS.md §5.1): nobody loses their place.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class MainScreenTest {

    /** Hosts the main screen. */
    @get:Rule
    val composeRule = createAndroidComposeRule(activityClass = TestActivity::class.java)

    /** The main screen with more news items than fit on the screen. */
    private val scenario = MainScreenScenario(
        newsArticles = (1..20).map { number ->
            sampleNewsArticle(identifier = "$number", title = "Nachricht Nummer $number")
        },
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
    fun should_keep_the_position_of_the_list_while_an_article_is_open() {
        showMainScreen()
        composeRule.onNodeWithText("Nachricht Nummer 15").performScrollTo().performClick()
        composeRule.onNodeWithText("Nachricht Nummer 1").assertDoesNotExist()
        goBack()
        composeRule.onNodeWithText("Nachricht Nummer 15").assertIsDisplayed()
    }

    @Test
    fun should_keep_the_position_of_the_list_while_the_settings_are_open() {
        showMainScreen()
        composeRule.onNodeWithText("Nachricht Nummer 15").performScrollTo()
        sectionButton("Einstellungen").performClick()
        composeRule.onNodeWithText("Erscheinungsbild").assertIsDisplayed()
        goBack()
        composeRule.onNodeWithText("Nachricht Nummer 15").assertIsDisplayed()
    }

    @Test
    fun should_keep_the_news_section_selected_while_an_article_is_open() {
        showMainScreen()
        composeRule.onNodeWithText("Nachricht Nummer 1").performClick()
        sectionButton("Nachrichten").assertIsSelected()
    }

    @Test
    fun should_leave_closing_the_app_to_the_device_on_the_news_list() {
        showMainScreen()
        goBack()
        assertTrue(composeRule.activity.isFinishing)
    }

    @Test
    fun should_leave_room_for_the_system_bars_only_once() {
        showMainScreen()
        val sectionBarHeight = 640.dp - scrollingPartBottom()
        showSystemBars(topPixels = 40, bottomPixels = 48)
        assertEquals(640.dp - sectionBarHeight - 48.dp, scrollingPartBottom())
    }

    /** Shows the main screen with the news list. */
    private fun showMainScreen() {
        composeRule.setContent { scenario.Content() }
        composeRule.waitForIdle()
    }

    /** Goes back the way the person does it with the device. */
    private fun goBack() {
        composeRule.waitForIdle()
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    /** The button in the navigation bar that leads to the section [name]. */
    private fun sectionButton(name: String) = composeRule.onNode(hasText(name) and isSelectable())

    /** The lower edge of the part of the screen that scrolls. */
    private fun scrollingPartBottom() = composeRule.onNode(hasScrollAction()).getBoundsInRoot().bottom

    /**
     * Lets the device show a status bar and a navigation bar over the app.
     */
    private fun showSystemBars(topPixels: Int, bottomPixels: Int) {
        val composeView =
            (composeRule.onNode(isRoot()).fetchSemanticsNode().root as ViewRootForTest).view
        val systemBars = WindowInsetsCompat.Builder()
            .setInsets(
                WindowInsetsCompat.Type.systemBars(),
                Insets.of(0, topPixels, 0, bottomPixels),
            )
            .build()
        composeRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(composeView, systemBars) }
        composeRule.waitForIdle()
    }
}
