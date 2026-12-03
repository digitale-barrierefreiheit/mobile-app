package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlue
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandBlueDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagenta
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaDeep
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.brandMagentaBright
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onDarkSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightPrimary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.onLightSecondary
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceBlack
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceDark
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceLight
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandColorPalette.surfaceVariantLight

/**
 * Material color scheme for the normal light variant (AGENTS.md §4.2).
 */
private val normalLightColorScheme = lightColorScheme(
    primary = brandMagentaDeep,
    onPrimary = surfaceLight,
    primaryContainer = surfaceVariantLight,
    onPrimaryContainer = brandMagentaDeep,
    secondary = brandBlue,
    onSecondary = surfaceLight,
    background = surfaceLight,
    onBackground = onLightPrimary,
    surface = surfaceLight,
    onSurface = onLightPrimary,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onLightSecondary,
)

/**
 * Material color scheme for the normal dark variant (AGENTS.md §4.2).
 *
 * The primary is [brandMagentaDeep] (D-28): its contrast to the white
 * button content is 7.4:1, while white on [brandMagenta] sits on the
 * 4.5:1 knife edge and cannot carry large button text.
 */
private val normalDarkColorScheme = darkColorScheme(
    primary = brandMagentaDeep,
    onPrimary = surfaceLight,
    secondary = brandBlueBright,
    onSecondary = surfaceDark,
    background = surfaceDark,
    onBackground = onDarkPrimary,
    surface = surfaceDark,
    onSurface = onDarkPrimary,
    surfaceVariant = surfaceDark,
    onSurfaceVariant = onDarkSecondary,
)

/**
 * Material color scheme for the high-contrast light variant (AGENTS.md §4.2):
 * pure white/black, [brandMagentaDeep] primary, [brandBlueDeep] secondary.
 */
private val highContrastLightColorScheme = lightColorScheme(
    primary = brandMagentaDeep,
    onPrimary = surfaceLight,
    primaryContainer = surfaceLight,
    onPrimaryContainer = brandMagentaDeep,
    secondary = brandBlueDeep,
    onSecondary = surfaceLight,
    background = surfaceLight,
    onBackground = surfaceDark,
    surface = surfaceLight,
    onSurface = surfaceDark,
    surfaceVariant = surfaceLight,
    onSurfaceVariant = surfaceDark,
)

/**
 * Material color scheme for the high-contrast dark variant (AGENTS.md
 * §4.2): pure black surface ([surfaceBlack], D-27), white primary text,
 * [brandMagentaBright] primary, [brandBlueBright] secondary.
 */
private val highContrastDarkColorScheme = darkColorScheme(
    primary = brandMagentaBright,
    onPrimary = surfaceBlack,
    secondary = brandBlueBright,
    onSecondary = surfaceBlack,
    background = surfaceBlack,
    onBackground = surfaceLight,
    surface = surfaceBlack,
    onSurface = surfaceLight,
    surfaceVariant = surfaceBlack,
    onSurfaceVariant = surfaceLight,
)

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
 * The app theme for all four appearance variants (AGENTS.md §4.2).
 *
 * [darkTheme] selects light or dark, [highContrast] selects the flat
 * high-contrast variant on top of that.
 */
@Composable
fun BrandTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = resolveColorScheme(darkTheme = darkTheme, highContrast = highContrast)
    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(
            LocalBrandHighContrast provides highContrast,
            content = content,
        )
    }
}

/**
 * Picks the color scheme for the requested variant combination.
 */
internal fun resolveColorScheme(darkTheme: Boolean, highContrast: Boolean) =
    when {
        highContrast && darkTheme -> highContrastDarkColorScheme
        highContrast -> highContrastLightColorScheme
        darkTheme -> normalDarkColorScheme
        else -> normalLightColorScheme
    }
