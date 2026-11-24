import Foundation
import Testing

/// Specification of the localization helpers used across the app.
///
/// The presentation layer resolves dynamic keys (category labels,
/// announcement texts) through `String.LocalizationValue`; this suite
/// pins the runtime lookup semantics against the compiled string
/// catalog (FR-02, FR-04, FR-07).
@Suite
struct LocalizationTests {
    /// A dynamic key resolves to the compiled catalog value, not to
    /// the key itself (FR-07).
    @Test
    func shouldResolveDynamicKeysFromTheCompiledCatalog() {
        let dynamicKey = "app_name"
        let localized = String(localized: String.LocalizationValue(dynamicKey))
        #expect(localized == "Digitale Barrierefreiheit")
    }

    /// A dynamic format key resolves and the positional arguments are
    /// substituted (FR-02).
    @Test
    func shouldSubstitutePositionalArgumentsOfAFormatKey() {
        let formatKey = "onboarding_step_indicator"
        let localized = String(format: String(localized: String.LocalizationValue(formatKey)), 1, 4)
        #expect(localized == "Schritt 1 von 4")
    }
}