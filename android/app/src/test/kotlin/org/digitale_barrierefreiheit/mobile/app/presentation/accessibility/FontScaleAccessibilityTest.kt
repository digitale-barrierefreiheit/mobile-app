package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performScrollTo
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListView
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNewsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.sampleNewsArticle
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Accessibility specification for text scaling at large system font
 * scales (FR-07, AGENTS.md §7.2).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class FontScaleAccessibilityTest {

    /** Hosts the news list. */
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
    fun should_keep_all_labels_visible_at_a_large_font_scale() {
        val viewModel = NewsListViewModel(
            FakeNewsRepository(
                listOf(
                    sampleNewsArticle(identifier = "one", title = "Erste Nachricht", publishedAt = "2026-02-01"),
                    sampleNewsArticle(identifier = "two", title = "Zweite Nachricht", publishedAt = "2026-01-15"),
                ),
            ),
        )
        composeRule.setContent {
            AppearanceTheme(appearanceSettings = AppearanceSettings.default) {
                NewsListView(
                    viewModel = viewModel,
                    onNewsArticleSelected = { },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNode(hasText("Erste Nachricht") and hasText("1. Februar 2026"))
            .assertIsDisplayed()
        composeRule.onNode(hasText("Zweite Nachricht") and hasText("15. Januar 2026"))
            .performScrollTo().assertIsDisplayed()
    }
}
