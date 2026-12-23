package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast
import org.digitale_barrierefreiheit.mobile.app.core.theming.highContrastBorderWidth

/**
 * The height of the top bar as long as its content is not taller, which
 * is the height of the top bar in Material Design.
 */
private val minimumTopBarHeight = 64.dp

/**
 * The app's top bar (AGENTS.md §4.4) with the title as a heading, an
 * optional [navigationIcon] in front of it and an optional [action].
 *
 * The bar of Material squeezes the title when text is very large, until
 * only two letters fit on a line. This bar puts the action below the
 * title instead when both do not fit side by side (AC-02b). In the
 * high-contrast variant a visible line separates it from the content
 * (AGENTS.md §4.2).
 */
@Composable
fun BrandTopAppBar(
    titleText: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    action: @Composable () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minimumTopBarHeight)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.Center,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                navigationIcon()
                HeadingText(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            action()
        }
        if (LocalBrandHighContrast.current) {
            HorizontalDivider(
                thickness = highContrastBorderWidth,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
