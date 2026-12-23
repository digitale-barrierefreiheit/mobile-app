package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A button without a background for actions beside the main one, such as
 * „Überspringen“, with the app's default touch target (AGENTS.md §4.4).
 */
@Composable
fun BrandTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = minimumButtonTargetHeight),
        shape = brandButtonShape,
    ) {
        Text(text = label)
    }
}
