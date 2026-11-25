package org.digitale_barrierefreiheit.mobile.app.presentation.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsDetailView
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListViewModel
import org.digitale_barrierefreiheit.mobile.app.presentation.news.NewsListView
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.settings.SettingsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * The main screen with the two tabs News and Settings (FR-04, FR-05).
 *
 * Renders the navigation state; the news detail replaces the list
 * content of the news tab until it is closed (AGENTS.md §5.1).
 */
@Composable
fun MainScreen(
    uiState: AppNavigationUiState,
    navigationState: AppNavigationState,
    newsListViewModel: NewsListViewModel,
    settingsViewModel: SettingsViewModel,
) {
    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected =
                        uiState.mainSection == MainSection.News &&
                        uiState.selectedNewsArticle == null,
                    onClick = { navigationState.selectMainSection(MainSection.News) },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Newspaper,
                            contentDescription = stringResource(id = R.string.news_tab),
                        )
                    },
                    label = { Text(text = stringResource(id = R.string.news_tab)) },
                )
                NavigationBarItem(
                    selected = uiState.mainSection == MainSection.Settings,
                    onClick = { navigationState.selectMainSection(MainSection.Settings) },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(id = R.string.settings_tab),
                        )
                    },
                    label = { Text(text = stringResource(id = R.string.settings_tab)) },
                )
            }
        },
    ) { paddingValues ->
        val selectedArticle = uiState.selectedNewsArticle
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedArticle) {
                null -> when (uiState.mainSection) {
                    MainSection.News ->
                        NewsListView(
                            viewModel = newsListViewModel,
                            onNewsArticleSelected = { navigationState.openNewsArticle(it) },
                        )
                    MainSection.Settings ->
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onOpenExternalLink = { url -> openInExternalBrowser(context, url) },
                        )
                }
                else ->
                    NewsDetailView(
                        newsArticle = selectedArticle,
                        onBack = { navigationState.closeNewsArticle() },
                    )
            }
        }
    }
}

/**
 * Opens [url] in the external browser (FR-04, FR-05, decision D-02).
 *
 * @return true when the system accepted the link, false when no app can
 *   open it, so the screen can show an actionable error (AGENTS.md §8).
 */
private fun openInExternalBrowser(context: android.content.Context, url: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    return try {
        context.startActivity(intent)
        true
    } catch (noBrowserAvailable: android.content.ActivityNotFoundException) {
        false
    }
}