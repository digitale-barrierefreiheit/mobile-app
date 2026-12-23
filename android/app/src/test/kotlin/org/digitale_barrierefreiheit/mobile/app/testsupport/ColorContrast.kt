package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.graphics.Color
import org.digitale_barrierefreiheit.mobile.app.core.theming.ContrastRatioCalculator
import org.digitale_barrierefreiheit.mobile.app.core.theming.rgbChannels

/**
 * The contrast ratio between [foreground] and [background] after WCAG,
 * from 1 (the same color) to 21 (black and white).
 */
fun contrastRatio(foreground: Color, background: Color): Double {
    val foregroundChannels = foreground.rgbChannels()
    val backgroundChannels = background.rgbChannels()
    return ContrastRatioCalculator.contrastRatio(
        foregroundRed = foregroundChannels.first.toDouble(),
        foregroundGreen = foregroundChannels.second.toDouble(),
        foregroundBlue = foregroundChannels.third.toDouble(),
        backgroundRed = backgroundChannels.first.toDouble(),
        backgroundGreen = backgroundChannels.second.toDouble(),
        backgroundBlue = backgroundChannels.third.toDouble(),
    )
}
