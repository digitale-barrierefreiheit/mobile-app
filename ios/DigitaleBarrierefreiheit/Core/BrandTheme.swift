import SwiftUI

/// The resolved Corporate Identity tokens of one theme variant
/// (AGENTS.md §4.2).
///
/// Every variant carries only token pairs that meet the contrast gate
/// (AGENTS.md §4.1). The high-contrast variants are flat: views disable
/// shadows, gradients and translucency whenever ``isHighContrast`` is
/// true, so the flat rendering is a single theme-level decision instead
/// of per-view conditionals.
public struct BrandTheme: Equatable, Sendable {
    /// The surface (background) color of the variant.
    public let surface: BrandColorToken

    /// The subtle card/list surface of the variant.
    public let surfaceVariant: BrandColorToken

    /// The primary text color on the surface.
    public let onSurface: BrandColorToken

    /// The secondary text color on the surface.
    public let onSurfaceVariant: BrandColorToken

    /// The primary action color, which fills the main buttons.
    public let primary: BrandColorToken

    /// The text color on primary actions.
    public let onPrimary: BrandColorToken

    /// The color of buttons without a background, links and the selected
    /// tab (D-49).
    ///
    /// These words and symbols stand directly on the surface, where the
    /// primary action color is too dark in dark mode.
    public let accent: BrandColorToken

    /// The secondary text color for metadata lines.
    public let secondary: BrandColorToken

    /// Whether this is one of the flat high-contrast variants.
    public let isHighContrast: Bool

    /// The normal light variant (AGENTS.md §4.2).
    public static let normalLight = BrandTheme(
        surface: BrandColorPalette.surfaceLight,
        surfaceVariant: BrandColorPalette.surfaceVariantLight,
        onSurface: BrandColorPalette.onLightPrimary,
        onSurfaceVariant: BrandColorPalette.onLightSecondary,
        primary: BrandColorPalette.brandMagentaDeep,
        onPrimary: BrandColorPalette.surfaceLight,
        accent: BrandColorPalette.brandMagentaDeep,
        secondary: BrandColorPalette.brandBlue,
        isHighContrast: false
    )

    /// The normal dark variant (AGENTS.md §4.2).
    ///
    /// The primary is the deep magenta instead of the bright magenta
    /// (decision D-28): white on `brandMagenta` reaches exactly 4.5:1,
    /// the bare minimum, while white on `brandMagentaDeep` reaches
    /// 7.4:1, so the button content keeps its contrast margin on the
    /// dark surface. The accent is the bright magenta instead (decision
    /// D-49): the deep magenta itself would only reach 2.5:1 on the dark
    /// surface.
    public static let normalDark = BrandTheme(
        surface: BrandColorPalette.surfaceDark,
        surfaceVariant: BrandColorPalette.surfaceDark,
        onSurface: BrandColorPalette.onDarkPrimary,
        onSurfaceVariant: BrandColorPalette.onDarkSecondary,
        primary: BrandColorPalette.brandMagentaDeep,
        onPrimary: BrandColorPalette.surfaceLight,
        accent: BrandColorPalette.brandMagentaBright,
        secondary: BrandColorPalette.onDarkSecondary,
        isHighContrast: false
    )

    /// The high-contrast light variant: pure white/black, strongest
    /// token pairs, flat (AGENTS.md §4.2).
    public static let highContrastLight = BrandTheme(
        surface: BrandColorPalette.surfaceLight,
        surfaceVariant: BrandColorPalette.surfaceLight,
        onSurface: BrandColorPalette.surfaceDark,
        onSurfaceVariant: BrandColorPalette.surfaceDark,
        primary: BrandColorPalette.brandMagentaDeep,
        onPrimary: BrandColorPalette.surfaceLight,
        accent: BrandColorPalette.brandMagentaDeep,
        secondary: BrandColorPalette.brandBlueDeep,
        isHighContrast: true
    )

    /// The high-contrast dark variant: pure black background, white
    /// primary text, brightened accents, flat (AGENTS.md §4.2).
    ///
    /// The surface is pure black instead of the near-black logo
    /// `surfaceDark` (decision D-27): the high-contrast dark variant is
    /// specified as a pure black/white token pair.
    public static let highContrastDark = BrandTheme(
        surface: BrandColorPalette.surfaceBlack,
        surfaceVariant: BrandColorPalette.surfaceBlack,
        onSurface: BrandColorPalette.surfaceLight,
        onSurfaceVariant: BrandColorPalette.surfaceLight,
        primary: BrandColorPalette.brandMagentaBright,
        onPrimary: BrandColorPalette.surfaceBlack,
        accent: BrandColorPalette.brandMagentaBright,
        secondary: BrandColorPalette.brandBlueBright,
        isHighContrast: true
    )

    /// Picks the variant for the requested combination (AGENTS.md §4.2).
    public static func resolve(dark: Bool, highContrast: Bool) -> BrandTheme {
        switch (highContrast, dark) {
        case (true, true):
            return highContrastDark
        case (true, false):
            return highContrastLight
        case (false, true):
            return normalDark
        case (false, false):
            return normalLight
        }
    }

    /// The window color scheme matching [colorSchemeMode] (FR-02, FR-07, D-23).
    ///
    /// The window background, status bar and system chrome must follow the
    /// theme; the system default mode mirrors the system setting.
    ///
    /// - Parameters:
    ///   - colorSchemeMode: The app's color scheme mode.
    ///   - systemColorScheme: The system setting, used by the system default mode.
    /// - Returns: The color scheme to apply to the window.
    public static func windowColorScheme(
        for colorSchemeMode: ColorSchemeMode,
        systemColorScheme: ColorScheme
    ) -> ColorScheme {
        switch colorSchemeMode {
        case .light:
            return .light
        case .dark:
            return .dark
        case .systemDefault:
            return systemColorScheme
        }
    }

    /// The explicit window override for [colorSchemeMode] (FR-02, D-23).
    ///
    /// `nil` means "no override": the window follows the system setting,
    /// so the system default mode stays honest even after a previous
    /// forced scheme has been applied (a forced window scheme would
    /// otherwise be reported back as the system scheme by the SwiftUI
    /// environment and mask the real setting).
    ///
    /// - Parameter colorSchemeMode: The app's color scheme mode.
    /// - Returns: The color scheme to force onto the window, or `nil`.
    public static func forcedWindowColorScheme(
        for colorSchemeMode: ColorSchemeMode
    ) -> ColorScheme? {
        switch colorSchemeMode {
        case .light:
            return .light
        case .dark:
            return .dark
        case .systemDefault:
            return nil
        }
    }
}
