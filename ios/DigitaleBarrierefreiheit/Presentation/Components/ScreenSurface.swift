import DbfUI
import SwiftUI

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

    /// Lets the rows of a list stand out from the screen, on the surface of
    /// the design system that lies a step above it (AGENTS.md §4.1).
    func raisedRows() -> some View {
        listRowBackground(Rectangle().fill(.dbf(.surfaceRaised)))
            .listRowSeparatorTint(.lineBetweenRows)
    }
}
