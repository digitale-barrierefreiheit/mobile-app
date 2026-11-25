package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandHighContrast

/**
 * A list of mutually exclusive appearance options (FR-02, FR-05).
 *
 * Each row is a real selection control: the selection state is conveyed
 * by the filled outline icon plus the [androidx.compose.ui.semantics.selected]
 * semantics, never by color alone (AGENTS.md §7.5). Every selection is
 * announced to the screen reader through the live region below the
 * rows (AGENTS.md §7.5), and the high-contrast variant draws a visible
 * 2 dp border around each row (AGENTS.md §4.2).
 */
@Composable
fun AppearanceOptionList(
    options: List<AppearanceOption>,
    selectedIdentifier: String,
    onOptionSelected: (AppearanceOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectionAnnouncement = remember { mutableStateOf("") }
    val selectedLabel = stringResource(id = R.string.appearance_option_selected)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            AppearanceOptionRow(
                option = option,
                isSelected = option.identifier == selectedIdentifier,
                selectedLabel = selectedLabel,
                onOptionSelected = {
                    selectionAnnouncement.value =
                        buildSelectionAnnouncement(option, selectedLabel)
                    onOptionSelected(option)
                },
            )
        }
        SelectionAnnouncement(announcement = selectionAnnouncement.value)
    }
}

/**
 * A single selectable option row with icon, title and optional
 * description.
 */
@Composable
private fun AppearanceOptionRow(
    option: AppearanceOption,
    isSelected: Boolean,
    selectedLabel: String,
    onOptionSelected: (AppearanceOption) -> Unit,
) {
    val highContrast = LocalBrandHighContrast.current
    val borderModifier =
        if (highContrast) Modifier.border(
            highContrastBorderWidth,
            MaterialTheme.colorScheme.onSurface,
        ) else Modifier
    Row(
        modifier = Modifier
            .then(borderModifier)
            .selectable(
                selected = isSelected,
                onClick = { onOptionSelected(option) },
            )
            .fillMaxWidth()
            .heightIn(min = minimumButtonTargetHeight)
            .clearAndSetSemantics {
                contentDescription = buildString {
                    append(option.title)
                    if (option.description.isNotBlank()) append(", ${option.description}")
                    if (isSelected) append(", $selectedLabel")
                }
                selected = isSelected
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector =
                if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = option.title,
                style = MaterialTheme.typography.bodyLarge,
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
}

/**
 * The screen-reader announcement of the latest selection (AGENTS.md
 * §7.5).
 *
 * Rendered with zero alpha so it stays out of the visual layout while
 * remaining a live region for TalkBack: a polite live region re-reads
 * its content whenever it changes.
 */
@Composable
private fun SelectionAnnouncement(announcement: String) {
    Text(
        text = announcement,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .alpha(0f)
            .semantics {
                this[SemanticsProperties.LiveRegion] = LiveRegionMode.Polite
            },
    )
}

/**
 * Builds the announcement text of a selection: the option title, its
 * description and the selection state, separated as the screen reader
 * reads them aloud.
 */
private fun buildSelectionAnnouncement(
    option: AppearanceOption,
    selectedLabel: String,
): String = buildString {
    append(option.title)
    if (option.description.isNotBlank()) append(", ${option.description}")
    append(", $selectedLabel")
}
