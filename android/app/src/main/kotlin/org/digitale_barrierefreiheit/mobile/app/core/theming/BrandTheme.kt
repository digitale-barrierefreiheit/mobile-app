package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlue
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceBlack
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceDark
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceLight
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceVariantLight

/**
 * The width of the visible border of the high-contrast variant
 * (AGENTS.md §4.2).
 */
internal val highContrastBorderWidth = 2.dp

/**
 * The width of the border of the normal dark variant, whose cards and
 * buttons are hard to tell from the dark background without a line.
 */
private val normalDarkBorderWidth = 1.dp

/**
 * The colors of the normal light variant (AGENTS.md §4.2).
 */
private val normalLightColors = BrandVariantColors(
    surface = surfaceLight,
    raisedSurface = surfaceVariantLight,
    text = onLightPrimary,
    quietText = onLightSecondary,
    accent = brandMagentaDeep,
    onAccent = surfaceLight,
    button = brandMagentaDeep,
    onButton = surfaceLight,
    secondAccent = brandBlue,
    onSecondAccent = surfaceLight,
    border = null,
)

/**
 * The colors of the normal dark variant (AGENTS.md §4.2).
 *
 * Filled buttons keep [brandMagentaDeep] with white text (D-28). As the
 * color of text and symbols it would only reach 2.5:1 on [surfaceDark],
 * so those use [brandMagentaBright] with 6.5:1 (D-49).
 */
private val normalDarkColors = BrandVariantColors(
    surface = surfaceDark,
    raisedSurface = surfaceDark,
    text = onDarkPrimary,
    quietText = onDarkSecondary,
    accent = brandMagentaBright,
    onAccent = surfaceDark,
    button = brandMagentaDeep,
    onButton = surfaceLight,
    secondAccent = brandBlueBright,
    onSecondAccent = surfaceDark,
    border = BorderStroke(normalDarkBorderWidth, onDarkSecondary),
)

/**
 * The colors of the high-contrast light variant (AGENTS.md §4.2): pure
 * white, [brandMagentaDeep] and [brandBlueDeep] as accents.
 */
private val highContrastLightColors = BrandVariantColors(
    surface = surfaceLight,
    raisedSurface = surfaceLight,
    text = onLightPrimary,
    quietText = onLightPrimary,
    accent = brandMagentaDeep,
    onAccent = surfaceLight,
    button = brandMagentaDeep,
    onButton = surfaceLight,
    secondAccent = brandBlueDeep,
    onSecondAccent = surfaceLight,
    border = BorderStroke(highContrastBorderWidth, onLightPrimary),
)

/**
 * The colors of the high-contrast dark variant (AGENTS.md §4.2): pure
 * black (D-27), white text, [brandMagentaBright] and [brandBlueBright] as
 * accents.
 */
private val highContrastDarkColors = BrandVariantColors(
    surface = surfaceBlack,
    raisedSurface = surfaceBlack,
    text = surfaceLight,
    quietText = surfaceLight,
    accent = brandMagentaBright,
    onAccent = surfaceBlack,
    button = brandMagentaBright,
    onButton = surfaceBlack,
    secondAccent = brandBlueBright,
    onSecondAccent = surfaceBlack,
    border = BorderStroke(highContrastBorderWidth, surfaceLight),
)

/** The Material roles of [normalLightColors]. */
private val normalLightColorScheme = normalLightColors.toMaterialColorScheme()

/** The Material roles of [normalDarkColors]. */
private val normalDarkColorScheme = normalDarkColors.toMaterialColorScheme()

/** The Material roles of [highContrastLightColors]. */
private val highContrastLightColorScheme = highContrastLightColors.toMaterialColorScheme()

/** The Material roles of [highContrastDarkColors]. */
private val highContrastDarkColorScheme = highContrastDarkColors.toMaterialColorScheme()

/**
 * Exposes the active high-contrast variant to descendant components
 * (AGENTS.md §4.2).
 *
 * Components read this local once to switch between elevation and a
 * visible border, so the flat rendering is a single theme-level decision
 * instead of per-view conditionals.
 */
val LocalBrandHighContrast = staticCompositionLocalOf { false }

/**
 * The line around cards and buttons in the active variant (AGENTS.md
 * §4.2); null where their background is enough to see them.
 */
val LocalBrandBorder = staticCompositionLocalOf<BorderStroke?> { null }

/**
 * The app theme for all four appearance variants (AGENTS.md §4.2).
 *
 * [darkTheme] selects light or dark, [highContrast] selects the flat
 * high-contrast variant on top of that. In all of them, a ring shows where
 * the keyboard has stopped (D-54).
 */
@Composable
fun BrandTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val focusRing = resolveFocusRing(darkTheme)
    val fontScale = LocalDensity.current.fontScale
    MaterialTheme(
        colorScheme = resolveColorScheme(darkTheme = darkTheme, highContrast = highContrast),
        typography = remember(fontScale) { brandTypography(fontScale) },
    ) {
        CompositionLocalProvider(
            LocalBrandHighContrast provides highContrast,
            LocalBrandBorder provides resolveBorder(darkTheme, highContrast),
            LocalBrandFocusRing provides focusRing,
            LocalRippleConfiguration provides RippleConfiguration(focusRing),
            LocalRippleThemeConfiguration provides focusRingPlace,
            content = content,
        )
    }
}

/**
 * Picks the color scheme for the requested variant combination.
 */
internal fun resolveColorScheme(darkTheme: Boolean, highContrast: Boolean): ColorScheme =
    when {
        highContrast && darkTheme -> highContrastDarkColorScheme
        highContrast -> highContrastLightColorScheme
        darkTheme -> normalDarkColorScheme
        else -> normalLightColorScheme
    }

/**
 * Picks the border for the requested variant combination.
 */
internal fun resolveBorder(darkTheme: Boolean, highContrast: Boolean): BorderStroke? =
    when {
        highContrast && darkTheme -> highContrastDarkColors.border
        highContrast -> highContrastLightColors.border
        darkTheme -> normalDarkColors.border
        else -> normalLightColors.border
    }
