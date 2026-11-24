import Testing
import DigitaleBarrierefreiheit

/// Specification for the text size level to Dynamic Type mapping
/// (FR-02, AGENTS.md §4.3).
@Suite("TextSizeConfiguration")
struct TextSizeConfigurationTests {
    /// The Dynamic Type size mapping respects the documented levels.
    @Test
    func dynamicTypeSizeMapping() {
        #expect(TextSizeConfiguration.dynamicTypeSize(for: .systemDefault) == nil)
        #expect(TextSizeConfiguration.dynamicTypeSize(for: .small) == .small)
        #expect(TextSizeConfiguration.dynamicTypeSize(for: .normal) == .medium)
        #expect(TextSizeConfiguration.dynamicTypeSize(for: .extraLarge) == .xLarge)
        #expect(TextSizeConfiguration.dynamicTypeSize(for: .extraExtraLarge) == .xxLarge)
    }
}