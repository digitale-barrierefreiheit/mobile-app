import SwiftUI
import UIKit

/// How the person has set up the device, whatever the app itself shows
/// (FR-02, FR-07, D-22, D-23, D-44).
///
/// The app gives its window a color scheme and a text size of its own. The
/// window and all views in it then no longer know the settings of the
/// device, but the window scene around them still does.
@MainActor
struct DeviceAppearance {
    /// Whether the device is set to light or dark.
    let colorScheme: ColorScheme

    /// The text size that is set on the device.
    let textSize: DynamicTypeSize

    /// Reads the settings of the device.
    ///
    /// - Parameters:
    ///   - windowColorScheme: What the window shows. It counts as long as
    ///     the app has no window scene.
    ///   - windowTextSize: The text size of the window. It counts as long
    ///     as the app has no window scene.
    init(windowColorScheme: ColorScheme, windowTextSize: DynamicTypeSize) {
        let settings = Self.windowScene?.traitCollection
        colorScheme = settings.flatMap { ColorScheme($0.userInterfaceStyle) } ?? windowColorScheme
        textSize = settings.flatMap { DynamicTypeSize($0.preferredContentSizeCategory) } ?? windowTextSize
    }

    /// The part of the screen in which the system shows the app.
    private static var windowScene: UIWindowScene? {
        UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
    }
}
