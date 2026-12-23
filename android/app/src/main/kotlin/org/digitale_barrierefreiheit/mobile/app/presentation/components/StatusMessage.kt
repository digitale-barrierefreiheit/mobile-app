package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.AddressLineBreaks

/**
 * The height that keeps an empty message perceivable for services.
 */
private val emptyMessageHeight = 1.dp

/**
 * A message about what is happening, which appears on the screen and is
 * spoken by screen readers at the same time (FR-07, AGENTS.md §7.5).
 *
 * TalkBack only speaks a change of an element that it already knows, and
 * only when that very element is marked as a live region. The message is
 * therefore one single element that stays on the screen without words
 * until there is something to say.
 *
 * @param message what to say; null while there is nothing to say.
 * @param liveRegionMode whether the message waits until the screen reader
 *   has finished (polite) or interrupts it (assertive).
 * @param isInProgress whether a progress ring stands beside the message.
 */
@Composable
fun StatusMessage(
    message: String?,
    modifier: Modifier = Modifier,
    liveRegionMode: LiveRegionMode = LiveRegionMode.Polite,
    isInProgress: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = emptyMessageHeight)
            .clearAndSetSemantics {
                liveRegion = liveRegionMode
                message?.let { text = AnnotatedString(it) }
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        message?.let { MessageContent(message = it, isInProgress = isInProgress) }
    }
}

/**
 * The visible words of a message, with a progress ring where something is
 * still going on.
 */
@Composable
private fun MessageContent(message: String, isInProgress: Boolean) {
    if (isInProgress) {
        CircularProgressIndicator(modifier = Modifier.size(32.dp))
    }
    Text(
        text = AddressLineBreaks.allowIn(message),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}
