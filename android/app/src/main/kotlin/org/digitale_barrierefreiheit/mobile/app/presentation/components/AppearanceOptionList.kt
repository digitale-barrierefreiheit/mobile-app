package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandBorder
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast
import org.digitale_barrierefreiheit.mobile.app.core.theming.asGermanTitle

/**
 * A list of mutually exclusive appearance options (FR-02, FR-05).
 *
 * The rows are radio buttons of one group. The device itself therefore
 * tells screen readers the role, the position in the group and whether an
 * option is selected, also at the moment when the selection changes
 * (AGENTS.md §7.5). For everybody else the filled symbol shows the
 * selection, never color alone. The high-contrast variant draws a visible
 * border around each row (AGENTS.md §4.2).
 *
 * @param options the choices from top to bottom.
 * @param selectedIdentifier the identifier of the chosen option.
 * @param onOptionSelected receives the option that the person presses.
 * @param changesTextSize whether the options change the size of the text.
 *   The whole screen then grows or shrinks around the chosen option, so
 *   the list scrolls back to it.
 */
@Composable
fun AppearanceOptionList(
    options: List<AppearanceOption>,
    selectedIdentifier: String,
    onOptionSelected: (AppearanceOption) -> Unit,
    modifier: Modifier = Modifier,
    changesTextSize: Boolean = false,
) {
    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.identifier == selectedIdentifier
            AppearanceOptionRow(
                option = option,
                isSelected = isSelected,
                onOptionSelected = onOptionSelected,
                modifier = Modifier.staysInView(isActive = changesTextSize && isSelected),
            )
        }
    }
}

/**
 * A single selectable option row with symbol, title and optional
 * description.
 */
@Composable
private fun AppearanceOptionRow(
    option: AppearanceOption,
    isSelected: Boolean,
    onOptionSelected: (AppearanceOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minimumButtonTargetHeight)
            .optionBorder()
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = { onOptionSelected(option) },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector =
                if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
        )
        AppearanceOptionText(option = option)
    }
}

/**
 * The title of an option and, where it has one, its description.
 */
@Composable
private fun AppearanceOptionText(option: AppearanceOption) {
    Column {
        Text(
            text = option.title,
            style = MaterialTheme.typography.bodyLarge.asGermanTitle(),
        )
        if (option.description.isNotBlank()) {
            Text(
                text = option.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Scrolls the element back into view when the text of the screen changes
 * its size, because everything above it then moves it away (FR-07).
 *
 * @param isActive whether this is the element that the person has chosen.
 */
@Composable
private fun Modifier.staysInView(isActive: Boolean): Modifier {
    val visibility = remember { BringIntoViewRequester() }
    val textDensity = LocalDensity.current
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(isActive, textDensity) {
        if (isActive && hasAppeared) {
            withFrameNanos { }
            visibility.bringIntoView()
        }
        hasAppeared = true
    }
    return bringIntoViewRequester(visibility)
}

/**
 * The border around an option row, which only the high-contrast variant
 * has (AGENTS.md §4.2).
 */
@Composable
private fun Modifier.optionBorder(): Modifier {
    val border = LocalBrandBorder.current
    return if (border != null && LocalBrandHighContrast.current) border(border) else this
}
