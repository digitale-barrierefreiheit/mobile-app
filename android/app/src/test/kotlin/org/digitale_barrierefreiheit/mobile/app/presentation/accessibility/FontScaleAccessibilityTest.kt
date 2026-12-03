package org.digitale_barrierefreiheit.mobile.app.presentation.accessibility

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandTheme
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListView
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
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 2.0f),
            ) {
                BrandTheme {
                    NewsListView(
                        viewModel = viewModel,
                        onNewsArticleSelected = { },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(
            "Erste Nachricht, 1. Februar 2026, Zum Öffnen antippen",
        ).assertIsDisplayed()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(
            "Zweite Nachricht, 15. Januar 2026, Zum Öffnen antippen",
        ).performScrollTo().assertIsDisplayed()
    }
}