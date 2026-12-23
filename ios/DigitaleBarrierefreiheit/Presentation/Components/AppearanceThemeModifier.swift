import DbfUI
import SwiftUI

/// Shows the app in the look of the design system, as the person has set it
/// (AGENTS.md §4.1–§4.3, D-58).
///
/// The colors and the typeface come from the InCL library. It also gives
/// stronger colors to everybody who has asked the device for more contrast,
/// whatever is set in the app.
///
/// This is the single place where appearance settings become a look. The
/// root view applies it with the persisted settings (FR-05) and, during the
/// onboarding, with the draft (FR-02), so every choice shows at once on the
/// whole screen (D-22).
private struct AppearanceThemeModifier: ViewModifier {
    /// What the person has chosen.
    let appearanceSettings: AppearanceSettings

    /// Whether the window is light or dark.
    ///
    /// Without a choice in the app, the window follows the device. The look
    /// is then decided anew as soon as the person changes that setting.
    @Environment(\.colorScheme) private var windowColorScheme

    /// The text size of the window, which grows and shrinks with the one of
    /// the device.
    @Environment(\.dynamicTypeSize) private var windowTextSize

    /// The app in its look.
    ///
    /// The screens take their text size in the same moment in which the
    /// person chooses it, so that they can scroll the choice back into view
    /// (D-48). The library then hands it over to the window, for the bars,
    /// menus and dialogs of the system.
    func body(content: Content) -> some View {
        let device = DeviceAppearance(
            windowColorScheme: windowColorScheme,
            windowTextSize: windowTextSize
        )
        let colorSchemeMode = appearanceSettings.colorSchemeMode
        let textSizeLevel = appearanceSettings.textSizeLevel
        return content
            .dbfTextStyle(.body)
            .dbfSurface(.page)
            .dynamicTypeSize(
                TextSizeConfiguration.dynamicTypeSize(for: textSizeLevel, deviceSize: device.textSize)
            )
            .environment(\.colorScheme, colorSchemeMode.colorScheme(onDeviceWith: device.colorScheme))
            .preferredColorScheme(colorSchemeMode.forcedColorScheme)
            .dbfMoreContrast(appearanceSettings.visualStyle == .highContrast)
            .dbfLargerText(by: TextSizeConfiguration.steps(for: textSizeLevel))
    }
}

/// The look of the app at its root (AGENTS.md §4.2).
extension View {
    /// Shows this view and everything in it in the look that the person has
    /// chosen.
    ///
    /// - Parameter appearanceSettings: What the person has chosen.
    func appearanceTheme(_ appearanceSettings: AppearanceSettings) -> some View {
        modifier(AppearanceThemeModifier(appearanceSettings: appearanceSettings))
    }
}
