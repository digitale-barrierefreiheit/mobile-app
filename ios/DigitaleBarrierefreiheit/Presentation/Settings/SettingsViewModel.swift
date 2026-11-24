import Observation

/// View model of the settings screen (FR-05).
///
/// The appearance settings are read from and written through the shared
/// ``AppAppearanceState``; every selection applies immediately and
/// persists (AC-05). The screen observes the shared state, so the
/// change is perceivable without leaving the screen (live preview).
@MainActor
@Observable
public final class SettingsViewModel {
    /// The shared appearance state (FR-05, FR-06).
    public let appearanceState: AppAppearanceState

    /// Creates the model.
    ///
    /// - Parameter appearanceState: The shared appearance state.
    public init(appearanceState: AppAppearanceState) {
        self.appearanceState = appearanceState
    }

    /// The currently effective appearance settings.
    public var appearanceSettings: AppearanceSettings {
        appearanceState.appearanceSettings
    }

    /// Selects the color scheme; applies and persists immediately
    /// (FR-05, AC-05).
    ///
    /// - Parameter mode: The color scheme to select.
    public func selectColorScheme(_ mode: ColorSchemeMode) {
        update { settings in
            settings.colorSchemeMode = mode
        }
    }

    /// Selects the text size level; applies and persists immediately
    /// (FR-05, AC-05).
    ///
    /// - Parameter level: The text size to select.
    public func selectTextSize(_ level: TextSizeLevel) {
        update { settings in
            settings.textSizeLevel = level
        }
    }

    /// Selects the visual style; applies and persists immediately
    /// (FR-05, AC-05).
    ///
    /// - Parameter style: The visual style to select.
    public func selectVisualStyle(_ style: VisualStyle) {
        update { settings in
            settings.visualStyle = style
        }
    }

    /// Applies a single change to the current settings (FR-05).
    private func update(_ change: (inout AppearanceSettings) -> Void) {
        var settings = appearanceState.appearanceSettings
        change(&settings)
        appearanceState.update(settings)
    }
}