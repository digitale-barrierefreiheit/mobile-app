package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.graphics.Color

/**
 * The complete Corporate Identity palette (AGENTS.md §4.1).
 *
 * Every value traces back to the association logo; where contrast
 * requirements demand it, shades are derived from the logo colors and the
 * derivation is documented per property. This object is the single source
 * of truth for colors; no other color may be introduced (AGENTS.md §2.2).
 */
object BrandColorPalette {

    /** Logo primary magenta; 4.1:1 on white — large text, components, dark surfaces. */
    val brandMagenta: Color = Color(0xFFE6007E)

    /** Logo dark magenta; 7.4:1 on white — body text (light), buttons. */
    val brandMagentaDeep: Color = Color(0xFFA3195B)

    /** Logo blue; 5.1:1 on white — secondary text (light). */
    val brandBlue: Color = Color(0xFF1D71B8)

    /** Derived from [brandBlue], lightened for dark surfaces; 6.2:1 on [surfaceDark]. */
    val brandBlueBright: Color = Color(0xFF4E9BD4)

    /** Derived from [brandBlue], darkened for high-contrast light; 8.1:1 on white. */
    val brandBlueDeep: Color = Color(0xFF14528A)

    /**
     * Derived from [brandMagenta], lightened for words and symbols on dark
     * surfaces; 7.3:1 on black, 6.5:1 on [surfaceDark] (D-49).
     */
    val brandMagentaBright: Color = Color(0xFFFF5CA8)

    /**
     * Logo yellow; highlights on dark surfaces and one of the two lines of
     * the focus ring (D-54), never text on light surfaces.
     */
    val brandYellow: Color = Color(0xFFFFE400)

    /** Logo near-black; dark-mode surface and primary text on light. */
    val surfaceDark: Color = Color(0xFF151210)

    /** Pure black; surface of the high-contrast dark variant (D-27). */
    val surfaceBlack: Color = Color(0xFF000000)

    /** Light-mode surface. */
    val surfaceLight: Color = Color(0xFFFFFFFF)

    /** Derived tint for subtle cards and lists on light surfaces. */
    val surfaceVariantLight: Color = Color(0xFFF7F3F6)

    /** Primary text on light surfaces (equals [surfaceDark]); 17:1. */
    val onLightPrimary: Color = Color(0xFF151210)

    /** Secondary text on light surfaces (logo grey); 8.9:1 on white. */
    val onLightSecondary: Color = Color(0xFF4A4A49)

    /** Primary text on dark surfaces (derived off-white); 17.5:1. */
    val onDarkPrimary: Color = Color(0xFFFAF7F9)

    /** Secondary text on dark surfaces (derived grey); 7.9:1. */
    val onDarkSecondary: Color = Color(0xFFB0A6AB)
}

/**
 * Exposes the RGB channel values (0–255) of this color for pure contrast
 * calculations without platform dependencies.
 *
 * Compose [Color.red], [Color.green] and [Color.blue] are in the 0..1
 * range, so the channels are scaled up to the 0–255 range expected by
 * [ContrastRatioCalculator].
 */
fun Color.rgbChannels(): Triple<Float, Float, Float> =
    Triple(red * 255f, green * 255f, blue * 255f)
