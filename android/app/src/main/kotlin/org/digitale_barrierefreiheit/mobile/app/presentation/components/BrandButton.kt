package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandBorder
import org.digitale_barrierefreiheit.mobile.app.core.theming.hasShortLines

/**
 * The app's default touch target height (AGENTS.md §4.4, §7.4).
 *
 * The audience of this app needs generous tap areas, so the default
 * target is 56 dp instead of the 48 dp minimum.
 */
internal val minimumButtonTargetHeight = 56.dp

/**
 * The shape of all buttons, with completely round ends as long as the
 * label takes one line.
 *
 * The ends of a Material button become rounder the higher it gets. With
 * very large text, they would then cut off the first letters of a label
 * with several lines (AGENTS.md §7.2, D-48).
 */
internal val brandButtonShape = RoundedCornerShape(minimumButtonTargetHeight / 2)

/**
 * The space between the label and the edges of a button, which is the one
 * of Material.
 */
private val usualButtonPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)

/**
 * The space around a label in very large text, which leaves more of the
 * width to long words.
 */
private val shortLineButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/**
 * A filled Material button with the app's default touch target
 * (AGENTS.md §4.4) and the border of the active variant (AGENTS.md §4.2).
 *
 * Every prominent action of the app uses this button, so the target size,
 * the colors and the border are single theme-level decisions instead of
 * per-view conditionals.
 */
@Composable
fun BrandButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = minimumButtonTargetHeight),
        enabled = enabled,
        shape = brandButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = LocalBrandBorder.current,
        contentPadding =
            if (hasShortLines(LocalDensity.current.fontScale)) shortLineButtonPadding else usualButtonPadding,
    ) {
        content()
    }
}
