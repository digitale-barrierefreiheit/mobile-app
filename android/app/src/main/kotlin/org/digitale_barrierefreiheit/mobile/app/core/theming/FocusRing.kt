package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.border
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.RippleThemeConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandYellow
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceDark

/**
 * The width of each of the two lines of the focus ring.
 */
private val focusRingLineWidth = 3.dp

/**
 * Where the elements of Material show the focus ring: two lines side by
 * side, directly inside the edge of the element that a keyboard would
 * press (FR-07, D-54).
 *
 * The usual sign of Material is a light tint that only differs by 1.2:1
 * from the background, so hardly anybody can see it.
 */
internal val focusRingPlace = RippleThemeConfiguration(
    RippleThemeConfiguration.Focus.InsetRing(
        outerStrokeInset = 0.dp,
        outerStrokeWidth = focusRingLineWidth,
        innerStrokeInset = focusRingLineWidth,
        innerStrokeWidth = focusRingLineWidth,
    ),
)

/**
 * The focus ring in the light variants: a dark line with a yellow one
 * around it.
 */
private val focusRingOnLight = RippleConfiguration.Focus.InsetRing(
    outerStrokeColor = brandYellow,
    innerStrokeColor = onLightPrimary,
)

/**
 * The focus ring in the dark variants: a yellow line with a dark one
 * around it.
 */
private val focusRingOnDark = RippleConfiguration.Focus.InsetRing(
    outerStrokeColor = surfaceDark,
    innerStrokeColor = brandYellow,
)

/**
 * Picks the colors of the focus ring for light or dark.
 *
 * One of its two lines stands out on every background of the app, also on
 * filled buttons, because the lines themselves differ by 14.5:1.
 */
internal fun resolveFocusRing(darkTheme: Boolean): RippleConfiguration.Focus.InsetRing =
    if (darkTheme) focusRingOnDark else focusRingOnLight

/**
 * The colors of the focus ring in the active variant, for elements that do
 * not come from Material.
 */
internal val LocalBrandFocusRing = staticCompositionLocalOf { focusRingOnLight }

/**
 * Draws the focus ring inside the edge of an element that does not come
 * from Material (D-54).
 */
@Composable
internal fun Modifier.focusRing(): Modifier {
    val ring = LocalBrandFocusRing.current
    return border(focusRingLineWidth, ring.outerStrokeColor)
        .border(focusRingLineWidth * 2, ring.innerStrokeColor)
}
