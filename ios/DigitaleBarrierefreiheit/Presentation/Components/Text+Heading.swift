import DbfUI
import SwiftUI

/// Texts that name what stands below them.
extension Text {
    /// Shows this text as a heading, which VoiceOver also offers as one
    /// (AGENTS.md §7.1).
    ///
    /// Large text alone only shows a heading to people who see it. This way,
    /// people who use VoiceOver can jump from one heading to the next.
    ///
    /// - Parameter style: The text style, which shows how important the
    ///   heading is.
    @MainActor
    func heading(_ style: DbfTextStyle) -> some View {
        dbfTextStyle(style)
            .foregroundStyle(.dbf(.heading))
            .accessibilityAddTraits(.isHeader)
    }
}
