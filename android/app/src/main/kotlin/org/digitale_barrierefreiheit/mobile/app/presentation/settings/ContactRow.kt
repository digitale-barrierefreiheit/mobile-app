package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AddressText
import org.digitale_barrierefreiheit.mobile.app.presentation.components.ExternalAddressLink
import org.digitale_barrierefreiheit.mobile.app.presentation.components.minimumButtonTargetHeight
import org.digitale_barrierefreiheit.mobile.app.presentation.components.withRoomForFocusRing
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * A mail address or phone number that the person can press instead of
 * having to copy it by hand (FR-05, D-51).
 *
 * The underline shows without color that the row can be pressed
 * (AGENTS.md §7.5).
 *
 * @param label the kind of contact, for example „E-Mail“.
 * @param value the visible address or number.
 * @param address the same in the form that other apps understand.
 * @param actionLabel what happens when the row is pressed.
 * @param failureText what the person can do when there is no suitable app.
 * @param onOpenExternalAddress opens the address in another app.
 */
@Composable
internal fun ContactRow(
    label: String,
    value: String,
    address: String,
    actionLabel: String,
    failureText: String,
    onOpenExternalAddress: (String) -> Boolean,
) {
    ExternalAddressLink(
        address = address,
        failureText = failureText,
        onOpenExternalAddress = onOpenExternalAddress,
    ) { onOpen ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minimumButtonTargetHeight)
                .withRoomForFocusRing(
                    Modifier.clickable(
                        onClickLabel = actionLabel,
                        role = Role.Button,
                        onClick = onOpen,
                    ),
                ),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AddressText(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = DbfTheme.colors.link,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}
