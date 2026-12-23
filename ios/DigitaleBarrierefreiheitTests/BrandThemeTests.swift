import Foundation
import SwiftUI
import Testing
import DigitaleBarrierefreiheit

/// Specification for the theme variants (AGENTS.md §4.2, FR-07).
///
/// The high-contrast variants must be flat and use only the strongest
/// token pairs; the normal variants keep the standard token sets.
@Suite
struct BrandThemeTests {
    /// The high-contrast light variant uses pure white backgrounds.
    @Test
    func shouldUsePureWhiteBackgroundsForHighContrastLight() {
        let theme = BrandTheme.resolve(dark: false, highContrast: true)
        #expect(theme.surface == BrandColorPalette.surfaceLight)
        #expect(theme.surfaceVariant == BrandColorPalette.surfaceLight)
    }

    /// The high-contrast dark variant uses pure black backgrounds
    /// (AGENTS.md §4.2, D-27).
    @Test
    func shouldUsePureBlackBackgroundsForHighContrastDark() {
        let theme = BrandTheme.resolve(dark: true, highContrast: true)
        #expect(theme.surface == BrandColorPalette.surfaceBlack)
        #expect(theme.surfaceVariant == BrandColorPalette.surfaceBlack)
    }

    /// High-contrast light uses the strongest token pairs.
    @Test
    func shouldUseTheStrongestTokenPairsInHighContrastLight() {
        let theme = BrandTheme.resolve(dark: false, highContrast: true)
        #expect(theme.onSurface == BrandColorPalette.surfaceDark)
        #expect(theme.primary == BrandColorPalette.brandMagentaDeep)
        #expect(theme.secondary == BrandColorPalette.brandBlueDeep)
    }

    /// High-contrast dark uses the brightened tokens with black
    /// button content (AGENTS.md §4.2, D-27).
    @Test
    func shouldUseTheBrightenedTokensInHighContrastDark() {
        let theme = BrandTheme.resolve(dark: true, highContrast: true)
        #expect(theme.onSurface == BrandColorPalette.surfaceLight)
        #expect(theme.onSurfaceVariant == BrandColorPalette.surfaceLight)
        #expect(theme.primary == BrandColorPalette.brandMagentaBright)
        #expect(theme.secondary == BrandColorPalette.brandBlueBright)
        #expect(theme.onPrimary == BrandColorPalette.surfaceBlack)
    }

    /// The normal variants keep their standard token sets, and the
    /// normal dark variant uses the deep magenta primary with white
    /// button content (AGENTS.md §4.2, D-28).
    @Test
    func shouldKeepTheNormalVariantsUnchanged() {
        let normalLight = BrandTheme.resolve(dark: false, highContrast: false)
        #expect(normalLight.surface == BrandColorPalette.surfaceLight)
        #expect(normalLight.primary == BrandColorPalette.brandMagentaDeep)
        #expect(normalLight.onPrimary == BrandColorPalette.surfaceLight)

        let normalDark = BrandTheme.resolve(dark: true, highContrast: false)
        #expect(normalDark.surface == BrandColorPalette.surfaceDark)
        #expect(normalDark.primary == BrandColorPalette.brandMagentaDeep)
        #expect(normalDark.onPrimary == BrandColorPalette.surfaceLight)
    }

    /// Links and buttons without a background use the bright magenta on
    /// dark surfaces and the deep one on light surfaces (D-49).
    @Test
    func shouldUseAnAccentThatStandsOutFromTheSurface() {
        for highContrast in [false, true] {
            let light = BrandTheme.resolve(dark: false, highContrast: highContrast)
            #expect(light.accent == BrandColorPalette.brandMagentaDeep)
            let dark = BrandTheme.resolve(dark: true, highContrast: highContrast)
            #expect(dark.accent == BrandColorPalette.brandMagentaBright)
        }
    }

    /// Only the high-contrast variants are flagged flat (FR-07).
    @Test
    func shouldFlagOnlyTheHighContrastVariantsAsFlat() {
        #expect(BrandTheme.resolve(dark: false, highContrast: true).isHighContrast)
        #expect(BrandTheme.resolve(dark: true, highContrast: true).isHighContrast)
        #expect(!BrandTheme.resolve(dark: false, highContrast: false).isHighContrast)
        #expect(!BrandTheme.resolve(dark: true, highContrast: false).isHighContrast)
    }

    /// The window color scheme follows the app's explicit color scheme
    /// mode regardless of the system setting (FR-02, D-23).
    @Test
    func shouldForceTheWindowColorSchemeForExplicitModes() {
        #expect(BrandTheme.windowColorScheme(for: .light, systemColorScheme: .dark) == .light)
        #expect(BrandTheme.windowColorScheme(for: .dark, systemColorScheme: .light) == .dark)
    }

    /// The window color scheme mirrors the system setting in the system
    /// default mode (FR-02, D-23).
    @Test
    func shouldMirrorTheSystemColorSchemeForSystemDefault() {
        #expect(BrandTheme.windowColorScheme(for: .systemDefault, systemColorScheme: .light) == .light)
        #expect(BrandTheme.windowColorScheme(for: .systemDefault, systemColorScheme: .dark) == .dark)
    }

    /// Only explicit modes force the window; the system default mode
    /// keeps the real device setting (FR-02, D-23).
    @Test
    func shouldOnlyOverrideTheWindowForExplicitModes() {
        #expect(BrandTheme.forcedWindowColorScheme(for: .light) == .light)
        #expect(BrandTheme.forcedWindowColorScheme(for: .dark) == .dark)
        #expect(BrandTheme.forcedWindowColorScheme(for: .systemDefault) == nil)
    }
}
