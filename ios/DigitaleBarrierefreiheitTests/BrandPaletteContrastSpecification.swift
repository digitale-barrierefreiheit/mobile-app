import Testing
import DigitaleBarrierefreiheit

/// BDD contrast specification for the brand palette (AGENTS.md §4.1
/// contrast gate).
///
/// Every token pair used by the theme variants must meet the WCAG 2.2 AA
/// minimums: 4.5 for normal text, 3.0 for large text and components.
@Suite("BrandPaletteContrast")
struct BrandPaletteContrastSpecification {
    /// Light mode text pairs meet the normal text minimum.
    @Test
    func lightModeTextPairsMeetMinimum() {
        #expect(contrast(BrandColorPalette.onLightPrimary, BrandColorPalette.surfaceLight) >= 4.5, "primary on light")
        #expect(contrast(BrandColorPalette.onLightSecondary, BrandColorPalette.surfaceLight) >= 4.5, "secondary on light")
        #expect(contrast(BrandColorPalette.brandMagentaDeep, BrandColorPalette.surfaceLight) >= 4.5, "magenta deep on light")
        #expect(contrast(BrandColorPalette.brandBlue, BrandColorPalette.surfaceLight) >= 4.5, "blue on light")
    }

    /// Dark mode text pairs meet the normal text minimum; the bright
    /// magenta accent is a large-text and component token, so it meets
    /// the 3.0 gate on the dark surface (AGENTS.md §4.1).
    @Test
    func darkModeTextPairsMeetMinimum() {
        #expect(contrast(BrandColorPalette.onDarkPrimary, BrandColorPalette.surfaceDark) >= 4.5, "primary on dark")
        #expect(contrast(BrandColorPalette.onDarkSecondary, BrandColorPalette.surfaceDark) >= 4.5, "secondary on dark")
        #expect(contrast(BrandColorPalette.brandMagenta, BrandColorPalette.surfaceDark) >= 3.0, "magenta accent on dark (large text and components)")
        #expect(contrast(BrandColorPalette.brandBlueBright, BrandColorPalette.surfaceDark) >= 4.5, "blue bright on dark")
    }

    /// The button content pairs of the normal variants meet the
    /// normal text minimum (D-28): white on the deep magenta primary
    /// in both light and dark mode.
    @Test
    func normalVariantButtonContentPairsMeetMinimum() {
        #expect(contrast(BrandColorPalette.surfaceLight, BrandColorPalette.brandMagentaDeep) >= 4.5, "button content on primary (light)")
        #expect(contrast(BrandColorPalette.surfaceLight, BrandColorPalette.brandMagentaDeep) >= 4.5, "button content on primary (dark)")
    }

    /// Every variant keeps its words legible: texts and the accent on the
    /// surface, and the label on the main button (D-28, D-49).
    @Test
    func everyVariantMeetsTheNormalTextMinimum() {
        for (isDark, isHighContrast) in [(false, false), (false, true), (true, false), (true, true)] {
            let theme = BrandTheme.resolve(dark: isDark, highContrast: isHighContrast)
            for textColor in [theme.onSurface, theme.onSurfaceVariant, theme.secondary, theme.accent] {
                #expect(contrast(textColor, theme.surface) >= 4.5)
                #expect(contrast(textColor, theme.surfaceVariant) >= 4.5)
            }
            #expect(contrast(theme.onPrimary, theme.primary) >= 4.5)
        }
    }

    /// The accent also stands on the rows that iOS draws in dark lists,
    /// whose two greys are lighter than the surface (D-49).
    @Test
    func accentMeetsTheNormalTextMinimumOnTheDarkRowsOfTheSystem() {
        let accent = BrandTheme.normalDark.accent
        let row = BrandColorToken(red: 0x1C, green: 0x1C, blue: 0x1E)
        let raisedRow = BrandColorToken(red: 0x2C, green: 0x2C, blue: 0x2E)
        #expect(contrast(accent, row) >= 4.5)
        #expect(contrast(accent, raisedRow) >= 4.5)
    }

    /// High contrast light pairs meet the enhanced minimum.
    @Test
    func highContrastLightPairsMeetEnhancedMinimum() {
        #expect(contrast(BrandColorPalette.brandMagentaDeep, BrandColorPalette.surfaceLight) >= 7.0)
        #expect(contrast(BrandColorPalette.brandBlueDeep, BrandColorPalette.surfaceLight) >= 4.5)
    }

    /// High contrast dark pairs on the pure black surface meet the
    /// enhanced minimum (D-27).
    @Test
    func highContrastDarkPairsMeetEnhancedMinimum() {
        #expect(contrast(BrandColorPalette.surfaceLight, BrandColorPalette.surfaceBlack) >= 4.5, "primary text on pure black")
        #expect(contrast(BrandColorPalette.brandMagentaBright, BrandColorPalette.surfaceBlack) >= 4.5, "bright magenta on pure black")
        #expect(contrast(BrandColorPalette.brandBlueBright, BrandColorPalette.surfaceBlack) >= 4.5, "bright blue on pure black")
    }

    /// The contrast ratio of a color with itself is one.
    @Test
    func contrastOfIdenticalColorsIsOne() {
        let ratio = ContrastRatioCalculator.contrastRatio(
            foreground: BrandColorPalette.brandMagenta,
            background: BrandColorPalette.brandMagenta
        )
        #expect(abs(ratio - 1.0) < 0.001)
    }

    /// Black on white has the maximal contrast of twenty one.
    @Test
    func blackOnWhiteHasMaximalContrast() {
        let ratio = ContrastRatioCalculator.contrastRatio(
            foreground: BrandColorPalette.surfaceBlack,
            background: BrandColorPalette.surfaceLight
        )
        #expect(abs(ratio - 21.0) < 0.1)
    }

    /// The contrast ratio between two tokens.
    private func contrast(
        _ foreground: BrandColorToken,
        _ background: BrandColorToken
    ) -> Double {
        ContrastRatioCalculator.contrastRatio(
            foreground: foreground,
            background: background
        )
    }
}
