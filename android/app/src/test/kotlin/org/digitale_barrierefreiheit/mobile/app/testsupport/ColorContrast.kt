package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The light that WCAG adds to every color, because no screen is really dark. */
private const val STRAY_LIGHT = 0.05

/**
 * The contrast ratio between [foreground] and [background] after WCAG,
 * from 1 (the same color) to 21 (black and white).
 */
fun contrastRatio(foreground: Color, background: Color): Double {
    val (darker, brighter) = listOf(foreground.luminance(), background.luminance()).sorted()
    return (brighter + STRAY_LIGHT) / (darker + STRAY_LIGHT)
}
