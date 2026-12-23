import DbfUI
import SwiftUI

/// The rows of a list on the surface of the design system that lies a step
/// above the screen (AGENTS.md §4.2).
private struct RaisedRows: ViewModifier {
    /// Everything that decides which color a role of the design system has.
    @Environment(\.self) private var surroundings

    /// The rows with their surface and with the lines between them.
    func body(content: Content) -> some View {
        content
            .listRowBackground(Rectangle().fill(.dbf(.surfaceRaised)))
            .listRowSeparatorTint(DbfColorRole.border.resolve(in: surroundings))
    }
}

/// The surfaces of a screen, which iOS would otherwise paint in its own
/// colors.
extension View {
    /// Puts a whole screen on the background of the design system.
    ///
    /// Every screen in a navigation stack needs this, because the stack
    /// covers the background behind it.
    func screenSurface() -> some View {
        scrollContentBackground(.hidden).dbfSurface(.page)
    }

    /// Lets the rows in a section of a list stand out from the screen.
    func raisedRows() -> some View {
        modifier(RaisedRows())
    }
}
