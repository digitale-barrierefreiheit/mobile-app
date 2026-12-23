import SwiftUI

import UIKit

/// Applies the Corporate Identity theme for the given appearance
/// settings (FR-02, FR-05, AGENTS.md §4.2, §7.7).
///
/// The modifier is applied exactly once at the root. It resolves the
/// variant from the app settings and the system settings (light/dark,
/// increased contrast), publishes the resolved ``BrandTheme`` via the
/// environment, adds the text size level to the text size of the device,
/// and tints all controls with the accent color. For explicit light/dark
/// choices the window scheme is forced, so no screen paints its own
/// background and the window chrome follows the theme (FR-02, FR-07,
/// D-22, D-23); for the system default mode the window override stays
/// `nil`, so the window — and with it every read of the system scheme
/// — keeps following the real device setting.
public struct BrandThemeModifier: ViewModifier {
    /// The appearance settings to apply.
    private let appearanceSettings: AppearanceSettings

    /// The color scheme the root presents (FR-02, FR-07).
    ///
    /// Used as the fallback when no window scene is available yet and,
    /// because the modifier depends on it, as the trigger to re-resolve
    /// the theme when the system appearance changes at runtime in the
    /// system default mode (the window follows the system then, so the
    /// root scheme changes with it).
    @Environment(\.colorScheme) private var rootColorScheme

    /// The system increased-contrast setting (AGENTS.md §7.7).
    @Environment(\.colorSchemeContrast) private var systemContrast

    /// The text size that the device asks for (FR-07, D-44).
    @Environment(\.dynamicTypeSize) private var deviceTextSize

    /// Creates the modifier.
    ///
    /// - Parameter appearanceSettings: The settings to apply.
    public init(appearanceSettings: AppearanceSettings) {
        self.appearanceSettings = appearanceSettings
    }

    /// Whether dark surfaces are effective for the current settings.
    private var darkModeActive: Bool {
        effectiveWindowColorScheme == .dark
    }

    /// The real device light/dark setting (FR-02, FR-07).
    ///
    /// Read from the window scene's trait collection: the scene level
    /// sits above the per-window override, so it always holds the
    /// device setting even after the app forced a window scheme for an
    /// explicit light/dark choice (the window-level and environment
    /// values would report the forced value instead, and the system
    /// default mode would keep showing the previously forced scheme).
    private var systemColorScheme: ColorScheme {
        let windowScenes =
            UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
        guard let userInterfaceStyle =
            windowScenes.first?.traitCollection.userInterfaceStyle
        else {
            return rootColorScheme
        }
        return userInterfaceStyle == .dark ? .dark : .light
    }

    /// The color scheme the window uses for the current settings
    /// (FR-02, FR-07, D-23).
    private var effectiveWindowColorScheme: ColorScheme {
        BrandTheme.windowColorScheme(
            for: appearanceSettings.colorSchemeMode,
            systemColorScheme: systemColorScheme
        )
    }

    /// The explicit window override for the current settings
    /// (FR-02, FR-07, D-23); `nil` keeps the system default mode on
    /// the real device setting.
    private var windowColorSchemeOverride: ColorScheme? {
        BrandTheme.forcedWindowColorScheme(
            for: appearanceSettings.colorSchemeMode
        )
    }

    /// Whether the flat high-contrast variant is effective: the app's
    /// own setting or the system increased-contrast setting (AGENTS.md §4.2).
    private var highContrastActive: Bool {
        appearanceSettings.visualStyle == .highContrast || systemContrast != .standard
    }

    /// The text size of the whole app: the one of the device plus the
    /// steps that the person has chosen in the app (FR-02, D-44).
    private var textSize: DynamicTypeSize {
        TextSizeConfiguration.dynamicTypeSize(
            for: appearanceSettings.textSizeLevel,
            deviceSize: deviceTextSize
        )
    }

    /// The content with the resolved theme, window color scheme,
    /// Dynamic Type size and accent color applied (FR-02, FR-05).
    ///
    /// The text size always applies, also when it is the one of the
    /// device. The screens thus stay the same views when the person tries
    /// out another size, and VoiceOver keeps its place.
    public func body(content: Content) -> some View {
        let theme = BrandTheme.resolve(dark: darkModeActive, highContrast: highContrastActive)
        return content
            .dynamicTypeSize(textSize)
            .environment(\.brandTheme, theme)
            .environment(\.colorScheme, effectiveWindowColorScheme)
            .preferredColorScheme(windowColorSchemeOverride)
            .tint(theme.accent.asColor)
    }
}

/// Theme application at the root (AGENTS.md §4.2).
public extension View {
    /// Applies the Corporate Identity theme for [appearanceSettings].
    ///
    /// - Parameter appearanceSettings: The settings to apply.
    func brandTheme(_ appearanceSettings: AppearanceSettings) -> some View {
        modifier(BrandThemeModifier(appearanceSettings: appearanceSettings))
    }
}
