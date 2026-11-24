import SwiftUI

/// Environment key carrying the resolved ``BrandTheme`` (AGENTS.md §4.2).
///
/// The theme is resolved once at the root (see `BrandThemeModifier`) and
/// read by the screens through the environment, so every view uses the
/// same token pairs and the flat high-contrast variant is a single
/// theme-level decision (AGENTS.md §6.1).
public struct LocalBrandThemeKey: EnvironmentKey {
    /// The default theme before the root resolves one: normal light.
    public static let defaultValue = BrandTheme.normalLight
}

/// The resolved theme environment value.
public extension EnvironmentValues {
    /// The theme tokens of the current variant.
    var brandTheme: BrandTheme {
        get { self[LocalBrandThemeKey.self] }
        set { self[LocalBrandThemeKey.self] = newValue }
    }
}