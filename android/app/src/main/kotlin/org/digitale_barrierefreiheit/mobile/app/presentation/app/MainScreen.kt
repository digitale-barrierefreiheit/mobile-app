package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.presentation.components.ExternalAddressOpener
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsDetailView
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListView
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsViewModel

/**
 * The main screen with the two tabs News and Settings (FR-04, FR-05).
 *
 * Renders the navigation state; the news detail replaces the list
 * content of the news tab until it is closed (AGENTS.md §5.1). Going back
 * leads from an article or the settings to the news list instead of
 * closing the app, and the list still stands where the person left it
 * (D-46).
 */
@Composable
fun MainScreen(
    uiState: AppNavigationUiState,
    navigationState: AppNavigationState,
    newsListViewModel: NewsListViewModel,
    settingsViewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    val openExternalAddress = { address: String -> ExternalAddressOpener.open(context, address) }

    BackHandler(enabled = uiState.canNavigateBack, onBack = navigationState::navigateBack)

    Scaffold(
        bottomBar = {
            MainNavigationBar(
                selectedSection = uiState.mainSection,
                onSectionSelected = navigationState::selectMainSection,
            )
        },
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
    ) { barPadding ->
        Box(modifier = Modifier.padding(barPadding).consumeWindowInsets(barPadding)) {
            MainContent(
                uiState = uiState,
                navigationState = navigationState,
                newsListViewModel = newsListViewModel,
                settingsViewModel = settingsViewModel,
                onOpenExternalAddress = openExternalAddress,
            )
        }
    }
}

/**
 * The open article, or else the active section, which keeps its scroll
 * position while it is not on the screen.
 */
@Composable
private fun MainContent(
    uiState: AppNavigationUiState,
    navigationState: AppNavigationState,
    newsListViewModel: NewsListViewModel,
    settingsViewModel: SettingsViewModel,
    onOpenExternalAddress: (String) -> Boolean,
) {
    val sectionStates = rememberSaveableStateHolder()
    val openArticle = uiState.selectedNewsArticle
    if (openArticle != null) {
        NewsDetailView(
            newsArticle = openArticle,
            onBack = navigationState::closeNewsArticle,
            onOpenExternalAddress = onOpenExternalAddress,
        )
        return
    }
    sectionStates.SaveableStateProvider(key = uiState.mainSection.name) {
        when (uiState.mainSection) {
            MainSection.News ->
                NewsListView(
                    viewModel = newsListViewModel,
                    onNewsArticleSelected = navigationState::openNewsArticle,
                )
            MainSection.Settings ->
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onOpenExternalAddress = onOpenExternalAddress,
                )
        }
    }
}
