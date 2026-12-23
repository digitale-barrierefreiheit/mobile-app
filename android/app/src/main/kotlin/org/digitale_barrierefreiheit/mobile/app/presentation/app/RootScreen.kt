package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.digitale_barrierefreiheit.mobile.app.core.theming.AppearanceTheme
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.onboarding.OnboardingViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.splash.SplashScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.splash.SplashViewModel

/**
 * The root screen composed by the main activity (AGENTS.md §5.1).
 *
 * Owns the navigation state machine and applies the look of the design
 * system with the user's appearance settings: the color scheme, the
 * app-level text factor (multiplied on top of the system scale, AGENTS.md
 * §4.3) and more contrast (AGENTS.md §4.2).
 *
 * During onboarding the theme is applied only once, by the onboarding
 * screen itself with the in-memory draft (FR-02, D-22); applying the
 * persisted settings around it as well would compound the font-scale
 * factor and the live preview would show values the persisted result
 * does not have.
 */
@Composable
fun RootScreen(appDependencies: AppDependencies) {
    val navigationViewModel: NavigationViewModel =
        viewModel(factory = NavigationViewModel.createFactory())
    val navigationState = navigationViewModel.navigationState
    val navigationUiState by navigationState.uiState.collectAsStateWithLifecycle()
    val appearanceSettings by
    appDependencies.appearanceSettingsRepository.settings.collectAsStateWithLifecycle(
        initialValue = AppearanceSettings.default,
    )

    val splashViewModel: SplashViewModel =
        viewModel(factory = SplashViewModel.createFactory(appDependencies.appearanceSettingsRepository))
    val onboardingViewModel: OnboardingViewModel =
        viewModel(
            factory = OnboardingViewModel.createFactory(
                appearanceSettingsRepository = appDependencies.appearanceSettingsRepository,
                notificationConsentStateRepository = appDependencies.notificationConsentStateRepository,
                notificationPermissionRepository = appDependencies.notificationPermissionRepository,
            ),
        )
    val newsListViewModel: NewsListViewModel =
        viewModel(factory = NewsListViewModel.createFactory(appDependencies.newsRepository))
    val settingsViewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.createFactory(appDependencies.appearanceSettingsRepository))

    if (navigationUiState.phase == AppPhase.Onboarding) {
        PhaseContent(
            uiState = navigationUiState,
            navigationState = navigationState,
            splashViewModel = splashViewModel,
            onboardingViewModel = onboardingViewModel,
            newsListViewModel = newsListViewModel,
            settingsViewModel = settingsViewModel,
        )
    } else {
        AppearanceTheme(appearanceSettings = appearanceSettings) {
            PhaseContent(
                uiState = navigationUiState,
                navigationState = navigationState,
                splashViewModel = splashViewModel,
                onboardingViewModel = onboardingViewModel,
                newsListViewModel = newsListViewModel,
                settingsViewModel = settingsViewModel,
            )
        }
    }
}

/**
 * Renders the screen of the active navigation phase (AGENTS.md §5.1).
 */
@Composable
private fun PhaseContent(
    uiState: AppNavigationUiState,
    navigationState: AppNavigationState,
    splashViewModel: SplashViewModel,
    onboardingViewModel: OnboardingViewModel,
    newsListViewModel: NewsListViewModel,
    settingsViewModel: SettingsViewModel,
) {
    when (uiState.phase) {
        AppPhase.Splash ->
            SplashScreen(
                viewModel = splashViewModel,
                onInitialized = { navigationState.finishSplash(it) },
            )
        AppPhase.Onboarding ->
            OnboardingScreen(
                viewModel = onboardingViewModel,
                onCompleted = { navigationState.finishOnboarding() },
            )
        AppPhase.Main ->
            MainScreen(
                uiState = uiState,
                navigationState = navigationState,
                newsListViewModel = newsListViewModel,
                settingsViewModel = settingsViewModel,
            )
    }
}
