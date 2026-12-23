package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode

/**
 * A control that opens [address] in another app and says directly below
 * itself when that did not work (FR-04, FR-05, AGENTS.md §8).
 *
 * The message stands next to its cause, is spoken at once and scrolls
 * into view, so nobody has to look for it at the end of the screen.
 *
 * @param address the website, mail address or phone number.
 * @param failureText what happened and what the person can do instead.
 * @param onOpenExternalAddress opens the address; returns whether the
 *   device has an app for it.
 * @param control the control itself; it calls its parameter when the
 *   person presses it.
 */
@Composable
fun ExternalAddressLink(
    address: String,
    failureText: String,
    onOpenExternalAddress: (String) -> Boolean,
    control: @Composable (onOpen: () -> Unit) -> Unit,
) {
    var hasOpeningFailed by rememberSaveable(address) { mutableStateOf(false) }
    val failureVisibility = remember { BringIntoViewRequester() }
    Column {
        control { hasOpeningFailed = !onOpenExternalAddress(address) }
        StatusMessage(
            message = failureText.takeIf { hasOpeningFailed },
            modifier = Modifier.bringIntoViewRequester(failureVisibility),
            liveRegionMode = LiveRegionMode.Assertive,
        )
    }
    LaunchedEffect(hasOpeningFailed) {
        if (hasOpeningFailed) {
            withFrameNanos { }
            failureVisibility.bringIntoView()
        }
    }
}
