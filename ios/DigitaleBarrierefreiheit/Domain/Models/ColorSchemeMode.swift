import Foundation

/// Determines which color scheme the app applies.
///
/// ``systemDefault`` follows the device setting (light or dark).
/// ``light`` and ``dark`` force the respective app theme regardless of the
/// device.
public enum ColorSchemeMode: String, CaseIterable, Codable, Sendable {
    /// Follow the device light/dark setting.
    case systemDefault
    /// Force the light theme.
    case light
    /// Force the dark theme.
    case dark
}
