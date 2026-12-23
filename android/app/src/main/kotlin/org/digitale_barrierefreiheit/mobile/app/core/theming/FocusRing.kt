package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.digitale_barrierefreiheit.design.DbfTokens
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

/**
 * Draws the focus ring of the design system inside the edge of an element
 * that comes neither from Material nor from the InCL library (FR-07,
 * D-54). Their elements draw the same ring by themselves.
 *
 * The ring has a dark line and a bright one, so one of them stands out
 * from every background.
 */
@Composable
internal fun Modifier.focusRing(): Modifier {
    val colors = DbfTheme.colors
    val outerLineWidth = DbfTokens.Sizes.focusHalo - DbfTokens.Sizes.focusOutline
    return border(outerLineWidth, colors.focusOuter)
        .border(DbfTokens.Sizes.focusHalo, colors.focusInner)
}
