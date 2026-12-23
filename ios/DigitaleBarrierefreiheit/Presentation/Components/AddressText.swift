import SwiftUI

/// A text that contains a web or mail address, whose words stay whole also
/// in very large text (AGENTS.md §7.2, D-48).
///
/// VoiceOver receives the text exactly as it is, without the invisible
/// characters that allow the line breaks.
struct AddressText: View {
    /// The text with the address.
    private let text: String

    /// Creates the text.
    ///
    /// - Parameter text: The text with the address, already localized.
    init(_ text: String) {
        self.text = text
    }

    var body: some View {
        Text(AddressLineBreaks.allow(in: text))
            .accessibilityLabel(text)
    }
}
