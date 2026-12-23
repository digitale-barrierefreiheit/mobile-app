package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * The brand colors of one theme variant (AGENTS.md §4.2).
 *
 * Material has almost fifty color roles and fills every role that an app
 * leaves out with its own lavender tones. This class names the few color
 * decisions of a variant, and [toMaterialColorScheme] fills every role
 * from them, so no color from outside the palette can appear.
 *
 * @param surface the background of the screens.
 * @param raisedSurface the background of cards and of the navigation bar.
 * @param text the color of running text and headings.
 * @param quietText the color of text that accompanies other text.
 * @param accent the color of text buttons, symbols and progress rings.
 * @param onAccent the color of symbols and text on [accent].
 * @param button the background of filled buttons.
 * @param onButton the color of the text on filled buttons.
 * @param secondAccent the second brand color of the variant.
 * @param onSecondAccent the color of symbols and text on [secondAccent].
 * @param border the line around cards and buttons whose background alone
 *   is hard to tell from [surface]; null where it is not needed.
 */
internal data class BrandVariantColors(
    val surface: Color,
    val raisedSurface: Color,
    val text: Color,
    val quietText: Color,
    val accent: Color,
    val onAccent: Color,
    val button: Color,
    val onButton: Color,
    val secondAccent: Color,
    val onSecondAccent: Color,
    val border: BorderStroke?,
) {

    /**
     * Fills every color role of Material from this variant.
     */
    fun toMaterialColorScheme(): ColorScheme =
        withFixedAccents(withAccents(withSurfaces(lightColorScheme())))

    /**
     * Replaces the roles of [colorScheme] for backgrounds, texts and lines.
     *
     * The tint is the surface itself, because Material would otherwise mix
     * a new color wherever an element is raised.
     */
    private fun withSurfaces(colorScheme: ColorScheme): ColorScheme = colorScheme.copy(
        background = surface,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = raisedSurface,
        onSurfaceVariant = quietText,
        surfaceTint = surface,
        inverseSurface = text,
        inverseOnSurface = surface,
        surfaceBright = surface,
        surfaceDim = raisedSurface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = raisedSurface,
        surfaceContainer = raisedSurface,
        surfaceContainerHigh = raisedSurface,
        surfaceContainerHighest = raisedSurface,
        outline = quietText,
        outlineVariant = quietText,
        scrim = BrandColorPalette.surfaceBlack,
    )

    /**
     * Replaces the roles of [colorScheme] for accents.
     *
     * The palette has no color of its own for errors; every error says in
     * words what happened (AGENTS.md §7.5).
     */
    private fun withAccents(colorScheme: ColorScheme): ColorScheme = colorScheme.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = button,
        onPrimaryContainer = onButton,
        inversePrimary = surface,
        secondary = secondAccent,
        onSecondary = onSecondAccent,
        secondaryContainer = raisedSurface,
        onSecondaryContainer = text,
        tertiary = secondAccent,
        onTertiary = onSecondAccent,
        tertiaryContainer = raisedSurface,
        onTertiaryContainer = text,
        error = accent,
        onError = onAccent,
        errorContainer = raisedSurface,
        onErrorContainer = text,
    )

    /**
     * Replaces the accents of [colorScheme] that Material keeps the same
     * in light and dark.
     */
    private fun withFixedAccents(colorScheme: ColorScheme): ColorScheme = colorScheme.copy(
        primaryFixed = button,
        primaryFixedDim = button,
        onPrimaryFixed = onButton,
        onPrimaryFixedVariant = onButton,
        secondaryFixed = secondAccent,
        secondaryFixedDim = secondAccent,
        onSecondaryFixed = onSecondAccent,
        onSecondaryFixedVariant = onSecondAccent,
        tertiaryFixed = secondAccent,
        tertiaryFixedDim = secondAccent,
        onTertiaryFixed = onSecondAccent,
        onTertiaryFixedVariant = onSecondAccent,
    )
}
