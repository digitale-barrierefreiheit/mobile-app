import SwiftUI

/// The words of a link to a website, followed by the arrow that stands for
/// leaving the app (FR-04, FR-05).
///
/// The words name the destination, so the arrow is only an addition: with
/// very large text it gives way to them.
struct OutboundLinkLabel: View {
    /// Where the link leads, already localized.
    private let title: String

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The text size of the app.
    @Environment(\.dynamicTypeSize) private var textSize

    /// Creates the label.
    ///
    /// - Parameter title: Where the link leads, already localized.
    init(_ title: String) {
        self.title = title
    }

    var body: some View {
        HStack(spacing: 12) {
            AddressText(title)
            Spacer(minLength: 0)
            if !textSize.isAccessibilitySize {
                Image(systemName: "arrow.up.right")
                    .accessibilityHidden(true)
            }
        }
        .foregroundStyle(brandTheme.accent.asColor)
    }
}
