package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import org.digitale_barrierefreiheit.mobile.app.core.theming.focusRing

/**
 * How far an element without a shape of its own reaches beyond its words
 * into the margins of the page, as far as the text buttons do.
 */
private val horizontalReach = 12.dp

/**
 * How far it reaches beyond its words above and below, which is half of
 * the smallest distance between two elements.
 */
private val verticalReach = 4.dp

/**
 * Lets the keyboard stop at words that nobody can press, such as the title
 * of a new step or the text of an article (FR-07, D-54).
 *
 * From there, the page keys scroll through the text. The words are one
 * element for assistive technology. Only people who use a keyboard see the
 * focus ring, because a title also takes the focus after a touch.
 */
@Composable
internal fun Modifier.keyboardStop(): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val hasFocus by interactionSource.collectIsFocusedAsState()
    val isKeyboardInUse = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    return withRoomForFocusRing(
        Modifier
            .semantics(mergeDescendants = true) { }
            .then(if (hasFocus && isKeyboardInUse) Modifier.focusRing() else Modifier)
            .focusable(interactionSource = interactionSource),
    )
}

/**
 * Makes room for the focus ring around the words of an element that has no
 * shape of its own (FR-07, D-54).
 *
 * The words keep their place: the element only reaches into the margins of
 * the page and into the space above and below it.
 *
 * @param focusTarget what takes the focus, for example a
 *   `Modifier.clickable`.
 */
internal fun Modifier.withRoomForFocusRing(focusTarget: Modifier): Modifier =
    layout { measurable, constraints ->
        val horizontal = horizontalReach.roundToPx()
        val vertical = verticalReach.roundToPx()
        val element = measurable.measure(
            constraints.offset(horizontal = 2 * horizontal, vertical = 2 * vertical),
        )
        layout(width = element.width - 2 * horizontal, height = element.height - 2 * vertical) {
            element.place(x = -horizontal, y = -vertical)
        }
    }
        .then(focusTarget)
        .padding(horizontal = horizontalReach, vertical = verticalReach)
