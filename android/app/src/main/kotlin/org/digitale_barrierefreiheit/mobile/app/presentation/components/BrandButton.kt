package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast

/**
 * The app's default touch target height (AGENTS.md §4.4, §7.4).
 *
 * The audience of this app needs generous tap areas, so the default
 * target is 56 dp instead of the 48 dp minimum.
 */
internal val minimumButtonTargetHeight = 56.dp

/**
 * The width of the visible border of the high-contrast variant
 * (AGENTS.md §4.2).
 */
internal val highContrastBorderWidth = 2.dp

/**
 * A filled Material button with the app's default touch target
 * (AGENTS.md §4.4) and, in the high-contrast variant, a visible
 * 2 dp border (AGENTS.md §4.2).
 *
 * Every prominent action of the app uses this button, so the target
 * size and the flat rendering are single theme-level decisions instead
 * of per-view conditionals.
 */
@Composable
fun BrandButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val highContrast = LocalBrandHighContrast.current
    val targetModifier = modifier.heightIn(min = minimumButtonTargetHeight)
    if (highContrast) {
        Button(
            onClick = onClick,
            modifier = targetModifier
                .border(highContrastBorderWidth, MaterialTheme.colorScheme.onSurface),
            enabled = enabled,
        ) { content() }
    } else {
        Button(onClick = onClick, modifier = targetModifier, enabled = enabled) {
            content()
        }
    }
}
