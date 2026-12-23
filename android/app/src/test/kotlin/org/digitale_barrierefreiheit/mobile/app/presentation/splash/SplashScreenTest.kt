package org.digitale_barrierefreiheit.mobile.app.presentation.splash

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.digitale_barrierefreiheit.design.DbfColors
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Specification of the start screen (FR-01): people see that the app is
 * still starting.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-rDE-w360dp-h640dp")
class SplashScreenTest {

    /** Hosts the start screen. */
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
    fun should_show_a_progress_bar_that_moves() {
        composeRule.mainClock.autoAdvance = false
        val viewModel = SplashViewModel(FakeAppearanceSettingsRepository())
        composeRule.setContent {
            AppearanceTheme(appearanceSettings = AppearanceSettings.default) {
                SplashScreen(viewModel = viewModel, onInitialized = { })
            }
        }
        val progressBar =
            composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        val filledShares = List(PICTURES) {
            composeRule.mainClock.advanceTimeBy(MILLISECONDS_BETWEEN_PICTURES)
            progressBar.filledShare()
        }
        assertTrue("$filledShares", filledShares.max() - filledShares.min() > NOTICEABLE_CHANGE)
    }

    /** Which share of the progress bar has the color of the moving part, from 0 to 1. */
    private fun SemanticsNodeInteraction.filledShare(): Float {
        val picture = captureToImage().toPixelMap()
        val filledColumns = (0 until picture.width).count { x ->
            picture[x, picture.height / 2] == DbfColors.Light.action
        }
        return filledColumns.toFloat() / picture.width
    }

    private companion object {

        /** How many pictures of the progress bar the test takes. */
        const val PICTURES = 10

        /** The time between two pictures. */
        const val MILLISECONDS_BETWEEN_PICTURES = 150L

        /** How much of the bar has to change so that people notice it. */
        const val NOTICEABLE_CHANGE = 0.3f
    }
}
