import SwiftUI

/// The visible border around the rows of the high-contrast variant, so
/// that nobody needs shadows or colors to tell them apart (AGENTS.md §4.2,
/// §7.5).
private struct HighContrastBorder: ViewModifier {
    /// The width of the border (AGENTS.md §4.2).
    private static let width: CGFloat = 2

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The content with the border, or without it in the normal variants.
    func body(content: Content) -> some View {
        content.overlay {
            if brandTheme.isHighContrast {
                Rectangle()
                    .strokeBorder(brandTheme.onSurface.asColor, lineWidth: Self.width)
            }
        }
    }
}

/// The border of the high-contrast variant (AGENTS.md §4.2).
extension View {
    /// Draws the border of the high-contrast variant inside the edges of
    /// this view.
    func highContrastBorder() -> some View {
        modifier(HighContrastBorder())
    }
}
