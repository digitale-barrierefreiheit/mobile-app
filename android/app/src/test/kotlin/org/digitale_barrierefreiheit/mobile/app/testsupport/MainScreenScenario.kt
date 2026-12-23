package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.NewsArticle
import org.digitale_barrierefreiheit.mobile.app.presentation.app.AppNavigationState
import org.digitale_barrierefreiheit.mobile.app.presentation.app.MainScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsViewModel

/**
 * The main screen with its real view models and navigation, but without
 * network and storage.
 *
 * The settings of the person take effect as in the app, so a test sees
 * what happens when somebody changes them.
 *
 * @param newsArticles the news that the feed delivers.
 * @param appearanceSettings what the person has chosen before.
 */
class MainScreenScenario(
    newsArticles: List<NewsArticle>,
    appearanceSettings: AppearanceSettings = AppearanceSettings.default,
) {

    /** The navigation of the app, which has just reached the main screen. */
    val navigationState = AppNavigationState().apply { finishSplash(onboardingCompleted = true) }

    /** Delivers the news and lets a test simulate a failure. */
    val newsRepository = FakeNewsRepository(newsArticles)

    /** Holds the settings that the person changes. */
    private val settingsRepository = FakeAppearanceSettingsRepository(appearanceSettings)

    /** Loads the news. */
    private val newsListViewModel by lazy { NewsListViewModel(newsRepository) }

    /** Changes the settings. */
    private val settingsViewModel by lazy { SettingsViewModel(settingsRepository) }

    /** The main screen in the appearance that the person has chosen. */
    @Composable
    fun Content() {
        val uiState by navigationState.uiState.collectAsStateWithLifecycle()
        val appearanceSettings by settingsRepository.settings.collectAsStateWithLifecycle(
            initialValue = AppearanceSettings.default,
        )
        AppearanceTheme(appearanceSettings = appearanceSettings) {
            MainScreen(
                uiState = uiState,
                navigationState = navigationState,
                newsListViewModel = newsListViewModel,
                settingsViewModel = settingsViewModel,
            )
        }
    }
}
