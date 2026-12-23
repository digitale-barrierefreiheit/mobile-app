import Foundation
import Testing

/// Specification of the wording that all texts of the app share (D-60).
@Suite("AppTexts")
struct AppTextsTests {
    /// The app addresses people with „du“, as the association does
    /// everywhere.
    @Test
    func shouldAddressPeopleWithDuInEveryText() throws {
        let texts = try germanTexts()
        #expect(texts["app_name"] != nil, "The texts were not found.")
        let formalAddress = /\b(Sie|Ihnen|Ihre?[mnrs]?)\b/
        #expect(texts.filter { $0.value.contains(formalAddress) }.isEmpty)
    }

    /// Every text of the app by its key, as Xcode has put it into the app.
    private func germanTexts() throws -> [String: String] {
        let file = try #require(
            Bundle.main.url(
                forResource: "Localizable",
                withExtension: "strings",
                subdirectory: nil,
                localization: "de"
            )
        )
        let content = try PropertyListSerialization.propertyList(from: Data(contentsOf: file), format: nil)
        return try #require(content as? [String: String])
    }
}
