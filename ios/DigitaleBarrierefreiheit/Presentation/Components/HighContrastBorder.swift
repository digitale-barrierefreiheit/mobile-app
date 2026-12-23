import DbfUI
import SwiftUI

/// The border around rows for people who want more contrast, so that nobody
/// needs spaces or colors to tell the rows apart (AGENTS.md §4.2, §7.5).
private struct HighContrastBorder: ViewModifier {
    /// Whether the person has asked for more contrast.
    @Environment(\.hasMoreContrast) private var hasMoreContrast

    /// The content with the border, or without it in the usual look.
    func body(content: Content) -> some View {
        content.overlay {
            if hasMoreContrast {
                Rectangle()
                    .strokeBorder(.dbf(.borderControl), lineWidth: DbfTokens.Sizes.borderControl)
            }
        }
    }
}

/// The border for people who want more contrast (AGENTS.md §4.2).
extension View {
    /// Draws a border inside the edges of this view for people who have
    /// asked for more contrast.
    func highContrastBorder() -> some View {
        modifier(HighContrastBorder())
    }
}
