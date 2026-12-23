import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the options that the onboarding and the settings offer
/// (FR-02, FR-05).
@Suite
struct AppearanceOptionCatalogTests {
    /// Every value is offered exactly once, in the order of the
    /// requirement.
    @Test
    func shouldOfferEveryValueInOrder() {
        #expect(AppearanceOptionCatalog.colorSchemes.map(\.value) == ColorSchemeMode.allCases)
        #expect(AppearanceOptionCatalog.textSizes.map(\.value) == TextSizeLevel.allCases)
        #expect(AppearanceOptionCatalog.visualStyles.map(\.value) == VisualStyle.allCases)
    }

    /// Every option has German words instead of the key of a missing text.
    @Test
    func shouldNameEveryOptionInGerman() {
        #expect(titles(of: AppearanceOptionCatalog.colorSchemes) == ["Systemstandard", "Hell", "Dunkel"])
        #expect(
            titles(of: AppearanceOptionCatalog.textSizes)
                == ["Systemstandard", "Klein", "Normal", "Groß", "Sehr groß", "Extra groß"]
        )
        #expect(titles(of: AppearanceOptionCatalog.visualStyles) == ["Normal", "Hoher Kontrast"])
    }

    /// The localized titles of the options.
    private func titles<Value: Hashable>(of options: [AppearanceOption<Value>]) -> [String] {
        options.map { String(localized: String.LocalizationValue($0.titleKey)) }
    }
}
