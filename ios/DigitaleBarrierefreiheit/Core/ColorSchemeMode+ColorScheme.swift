import SwiftUI

/// What the choice between light and dark means for the screens (FR-02,
/// FR-07, D-23).
public extension ColorSchemeMode {
    /// The color scheme that the app forces onto its window.
    ///
    /// It is nil without a choice, so that the window follows the device.
    var forcedColorScheme: ColorScheme? {
        switch self {
        case .light:
            return .light
        case .dark:
            return .dark
        case .systemDefault:
            return nil
        }
    }

    /// The color scheme that the person sees.
    ///
    /// - Parameter deviceColorScheme: The color scheme that is set on the
    ///   device. It counts without a choice in the app.
    func colorScheme(onDeviceWith deviceColorScheme: ColorScheme) -> ColorScheme {
        forcedColorScheme ?? deviceColorScheme
    }
}
