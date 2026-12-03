package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast

/**
 * The app's top bar (AGENTS.md §4.4) with, in the high-contrast
 * variant, a visible 2 dp border to the content (AGENTS.md §4.2).
 */
@Composable
fun BrandTopAppBar(
    titleText: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val highContrast = LocalBrandHighContrast.current
    Box(modifier) {
        TopAppBar(
            title = {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            navigationIcon = navigationIcon ?: {},
            actions = actions,
        )
        if (highContrast) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(highContrastBorderWidth)
                    .background(MaterialTheme.colorScheme.onSurface),
            )
        }
    }
}
