package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.digitale_barrierefreiheit.design.DbfColors
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppRepositories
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Specification of the whole app from its start on (FR-01, FR-02, FR-05,
 * AGENTS.md §5.1).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class RootScreenTest {

    /** Hosts the app. */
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
    fun should_lead_a_new_person_through_the_onboarding_to_the_news() {
        val repositories = startApp()
        composeRule.onNodeWithText("Schritt 1 von 4").assertIsDisplayed()
        repeat(3) { composeRule.onNodeWithText("Weiter").performClick() }
        composeRule.onNodeWithText("Fertig").performClick()
        composeRule.onNodeWithText("Stammtisch in Nürnberg").assertIsDisplayed()
        assertEquals(1, repositories.appearanceSettingsRepository.markOnboardingAsCompletedCount)
    }

    @Test
    fun should_show_the_whole_app_in_the_look_that_the_person_chooses_in_the_onboarding() {
        startApp()
        assertEquals(DbfColors.Light.background, backgroundColor())
        composeRule.onNodeWithText("Dunkel").performClick()
        assertEquals(DbfColors.Dark.background, backgroundColor())
        composeRule.onNodeWithText("Überspringen").performClick()
        composeRule.onNodeWithText("Stammtisch in Nürnberg").assertIsDisplayed()
        assertEquals(DbfColors.Dark.background, backgroundColor())
    }

    @Test
    fun should_open_the_news_in_the_stored_look_for_a_person_who_comes_back() {
        startApp(
            FakeAppRepositories(AppearanceSettings(colorSchemeMode = ColorSchemeMode.Dark)).apply {
                appearanceSettingsRepository.completeOnboarding()
            },
        )
        composeRule.onNodeWithText("Stammtisch in Nürnberg").assertIsDisplayed()
        assertEquals(DbfColors.Dark.background, backgroundColor())
    }

    /** Starts the app with [repositories] and returns them. */
    private fun startApp(repositories: FakeAppRepositories = FakeAppRepositories()): FakeAppRepositories {
        composeRule.setContent { RootScreen(repositories = repositories) }
        composeRule.waitForIdle()
        return repositories
    }

    /** The color at the upper left corner of the screen. */
    private fun backgroundColor(): Color {
        composeRule.waitForIdle()
        return composeRule.onRoot().captureToImage().toPixelMap()[0, 0]
    }
}
