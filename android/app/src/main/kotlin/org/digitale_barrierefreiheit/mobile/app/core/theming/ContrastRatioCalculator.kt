package org.digitale_barrierefreiheit.mobile.app.core.theming

import kotlin.math.pow

/**
 * Computes WCAG 2.x relative luminance and contrast ratios.
 *
 * Pure arithmetic without platform dependencies so the contrast
 * specification (AGENTS.md §4.1 contrast gate) runs as a fast unit test.
 */
object ContrastRatioCalculator {

    /** Threshold below which the sRGB channel is in the linear segment. */
    private const val SRGB_LINEAR_THRESHOLD = 0.03928

    /**
     * The WCAG relative luminance of a color given as 0–255 channels.
     */
    fun relativeLuminance(red: Double, green: Double, blue: Double): Double {
        val linearRed = linearize(red / 255.0)
        val linearGreen = linearize(green / 255.0)
        val linearBlue = linearize(blue / 255.0)
        return 0.2126 * linearRed + 0.7152 * linearGreen + 0.0722 * linearBlue
    }

    /**
     * The WCAG contrast ratio between two colors given as 0–255 channels.
     *
     * The result is between 1 (identical colors) and 21 (black on white).
     */
    fun contrastRatio(
        foregroundRed: Double,
        foregroundGreen: Double,
        foregroundBlue: Double,
        backgroundRed: Double,
        backgroundGreen: Double,
        backgroundBlue: Double,
    ): Double {
        val foregroundLuminance =
            relativeLuminance(foregroundRed, foregroundGreen, foregroundBlue)
        val backgroundLuminance =
            relativeLuminance(backgroundRed, backgroundGreen, backgroundBlue)
        val lighterLuminance = maxOf(foregroundLuminance, backgroundLuminance)
        val darkerLuminance = minOf(foregroundLuminance, backgroundLuminance)
        return (lighterLuminance + 0.05) / (darkerLuminance + 0.05)
    }

    /**
     * Converts a single sRGB channel (0–1) to its linearized value.
     */
    private fun linearize(channel: Double): Double =
        if (channel <= SRGB_LINEAR_THRESHOLD) {
            channel / 12.92
        } else {
            ((channel + 0.055) / 1.055).pow(2.4)
        }
}
