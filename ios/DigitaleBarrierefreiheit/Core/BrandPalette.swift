import SwiftUI

/// A Corporate Identity color token (AGENTS.md §4.1).
///
/// Carries the 0–255 channel values so contrast ratios can be computed
/// without platform dependencies, and exposes a SwiftUI `Color` for use
/// in views.
public struct BrandColorToken: Equatable, Sendable {
    /// The 0–255 red channel value.
    public let red: Double
    /// The 0–255 green channel value.
    public let green: Double
    /// The 0–255 blue channel value.
    public let blue: Double

    /// Creates a token from 0–255 channel values.
    ///
    /// - Parameters:
    ///   - red: 0–255 red channel value.
    ///   - green: 0–255 green channel value.
    ///   - blue: 0–255 blue channel value.
    public init(red: Double, green: Double, blue: Double) {
        self.red = red
        self.green = green
        self.blue = blue
    }

    /// The SwiftUI representation of this token.
    public var asColor: Color {
        Color(red: red / 255.0, green: green / 255.0, blue: blue / 255.0)
    }
}

/// The complete Corporate Identity palette (AGENTS.md §4.1).
///
/// Every value traces back to the association logo; where contrast
/// requirements demand it, shades are derived from the logo colors and
/// the derivation is documented per property. This palette is the single
/// source of truth for colors (AGENTS.md §2.2).
public enum BrandColorPalette {
    /// Logo primary magenta; 4.1:1 on white — large text, components, dark surfaces.
    public static let brandMagenta = BrandColorToken(red: 0xE6, green: 0x00, blue: 0x7E)

    /// Logo dark magenta; 7.4:1 on white — body text (light), buttons.
    public static let brandMagentaDeep = BrandColorToken(red: 0xA3, green: 0x19, blue: 0x5B)

    /// Logo blue; 5.1:1 on white — secondary text (light).
    public static let brandBlue = BrandColorToken(red: 0x1D, green: 0x71, blue: 0xB8)

    /// Derived from brandBlue, lightened for dark surfaces; 6.2:1 on surfaceDark.
    public static let brandBlueBright = BrandColorToken(red: 0x4E, green: 0x9B, blue: 0xD4)

    /// Derived from brandBlue, darkened for high-contrast light; 8.1:1 on white.
    public static let brandBlueDeep = BrandColorToken(red: 0x14, green: 0x52, blue: 0x8A)

    /// Derived from brandMagenta, lightened for words and symbols on dark
    /// surfaces; 7.3:1 on black, 6.5:1 on `surfaceDark` (D-49).
    public static let brandMagentaBright = BrandColorToken(red: 0xFF, green: 0x5C, blue: 0xA8)

    /// Logo yellow; decorative only, highlights on dark surfaces.
    public static let brandYellow = BrandColorToken(red: 0xFF, green: 0xE4, blue: 0x00)

    /// Logo near-black; dark-mode surface and primary text on light.
    public static let surfaceDark = BrandColorToken(red: 0x15, green: 0x12, blue: 0x10)

    /// Pure black; the surface of the high-contrast dark variant
    /// (AGENTS.md §4.2, decision D-27).
    public static let surfaceBlack = BrandColorToken(red: 0x00, green: 0x00, blue: 0x00)

    /// Light-mode surface.
    public static let surfaceLight = BrandColorToken(red: 0xFF, green: 0xFF, blue: 0xFF)

    /// Derived tint for subtle cards and lists on light surfaces.
    public static let surfaceVariantLight = BrandColorToken(red: 0xF7, green: 0xF3, blue: 0xF6)

    /// Primary text on light surfaces (equals surfaceDark); 17:1.
    public static let onLightPrimary = BrandColorToken(red: 0x15, green: 0x12, blue: 0x10)

    /// Secondary text on light surfaces (logo grey); 8.9:1 on white.
    public static let onLightSecondary = BrandColorToken(red: 0x4A, green: 0x4A, blue: 0x49)

    /// Primary text on dark surfaces (derived off-white); 17.5:1.
    public static let onDarkPrimary = BrandColorToken(red: 0xFA, green: 0xF7, blue: 0xF9)

    /// Secondary text on dark surfaces (derived grey); 7.9:1.
    public static let onDarkSecondary = BrandColorToken(red: 0xB0, green: 0xA6, blue: 0xAB)
}
