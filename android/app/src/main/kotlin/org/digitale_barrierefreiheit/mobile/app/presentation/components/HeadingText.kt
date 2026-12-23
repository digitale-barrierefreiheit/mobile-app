package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * A heading in the color of headings that screen readers offer as a
 * heading (AGENTS.md §7.1).
 *
 * Large text alone only shows a heading to people who see it. With the
 * heading semantics, people who use TalkBack can jump from one heading to
 * the next.
 */
@Composable
fun HeadingText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        color = DbfTheme.colors.heading,
        style = style,
    )
}
