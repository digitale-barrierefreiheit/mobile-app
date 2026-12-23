package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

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
 * The text scale from which a line on a phone has room for only about
 * twenty letters, so many German words do not fit on it.
 */
private const val SCALE_WITH_SHORT_LINES = 1.75f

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
 * (AGENTS.md §4.4), which every prominent action of the app uses.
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
        contentPadding = buttonPadding(),
    ) {
        content()
    }
}

/**
 * The space around the label of a button at the current text size.
 */
@Composable
private fun buttonPadding(): PaddingValues {
    val hasShortLines = LocalDensity.current.fontScale >= SCALE_WITH_SHORT_LINES
    return if (hasShortLines) shortLineButtonPadding else usualButtonPadding
}
