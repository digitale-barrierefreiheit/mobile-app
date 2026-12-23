package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import org.digitale_barrierefreiheit.mobile.app.core.AddressLineBreaks

/**
 * A text that contains a web or mail address, whose words stay whole also
 * in very large text (AGENTS.md §7.2, D-48).
 *
 * Screen readers receive [text] exactly as it is, without the invisible
 * characters that allow the line breaks.
 */
@Composable
fun AddressText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textDecoration: TextDecoration? = null,
) {
    Text(
        text = AddressLineBreaks.allowIn(text),
        modifier = modifier.semantics { this.text = AnnotatedString(text) },
        style = style,
        color = color,
        textDecoration = textDecoration,
    )
}
