import SwiftUI

/// What every view knows about the contrast of the screen.
extension EnvironmentValues {
    /// Whether the screens show the stronger colors, because the person has
    /// asked the app or the device for more contrast (AGENTS.md §4.2, D-58).
    var hasMoreContrast: Bool {
        colorSchemeContrast == .increased
    }
}
