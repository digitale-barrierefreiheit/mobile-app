import Foundation

/// UserDefaults-backed implementation of `AppearanceSettingsRepository`
/// (FR-02, FR-05, FR-06).
///
/// Stores the three appearance preferences and the onboarding flag in
/// the app's user defaults; nothing leaves the device (AGENTS.md §10).
public final class UserDefaultsAppearanceSettingsRepository:
    AppearanceSettingsRepository, @unchecked Sendable {
    /// The user defaults instance the repository reads and writes.
    private let userDefaults: UserDefaults

    /// Color scheme mode storage key.
    private let colorSchemeModeKey = "color_scheme_mode"

    /// Text size level storage key.
    private let textSizeLevelKey = "text_size_level"

    /// Visual style storage key.
    private let visualStyleKey = "visual_style"

    /// Onboarding completion storage key.
    private let onboardingCompletedKey = "onboarding_completed"

    /// The launch argument that requests a persisted state reset.
    private let persistedStateResetLaunchArgument = "--reset-persisted-state"

    /// Creates the repository on top of [userDefaults].
    ///
    /// - Parameter userDefaults: The user defaults to read and write;
    ///   defaults to the standard app suite.
    public init(userDefaults: UserDefaults = .standard) {
        self.userDefaults = userDefaults
    }

    /// Removes every persisted value when the launch argument is set.
    ///
    /// The argument is only settable by the UI test runner through
    /// `launchArguments`, so no user interaction can trigger the reset;
    /// it exists so the UI flow tests start from a deterministic
    /// first-launch state (FR-02, AC-02a).
    public func resetPersistedStateIfRequested() {
        guard CommandLine.arguments.contains(persistedStateResetLaunchArgument) else {
            return
        }
        userDefaults.removeObject(forKey: colorSchemeModeKey)
        userDefaults.removeObject(forKey: textSizeLevelKey)
        userDefaults.removeObject(forKey: visualStyleKey)
        userDefaults.removeObject(forKey: onboardingCompletedKey)
    }

    /// The current appearance preferences.
    public func loadAppearanceSettings() -> AppearanceSettings {
        AppearanceSettings(
            colorSchemeMode: storedColorSchemeMode(),
            textSizeLevel: storedTextSizeLevel(),
            visualStyle: storedVisualStyle()
        )
    }

    /// Persists [appearanceSettings] as the new user preference.
    public func saveAppearanceSettings(_ appearanceSettings: AppearanceSettings) {
        userDefaults.set(appearanceSettings.colorSchemeMode.rawValue, forKey: colorSchemeModeKey)
        userDefaults.set(appearanceSettings.textSizeLevel.rawValue, forKey: textSizeLevelKey)
        userDefaults.set(appearanceSettings.visualStyle.rawValue, forKey: visualStyleKey)
    }

    /// Whether the onboarding workflow has been completed (FR-02).
    public func loadOnboardingCompleted() -> Bool {
        userDefaults.bool(forKey: onboardingCompletedKey)
    }

    /// Marks the onboarding workflow as completed (FR-02).
    public func markOnboardingAsCompleted() {
        userDefaults.set(true, forKey: onboardingCompletedKey)
    }

    /// Persists [appearanceSettings] and marks the onboarding workflow
    /// as completed as one operation (FR-02, AC-02a).
    public func completeOnboardingWithSettings(_ appearanceSettings: AppearanceSettings) {
        saveAppearanceSettings(appearanceSettings)
        markOnboardingAsCompleted()
    }

    /// The persisted color scheme mode, falling back to the default.
    private func storedColorSchemeMode() -> ColorSchemeMode {
        rawValue(for: colorSchemeModeKey)
            .flatMap(ColorSchemeMode.init(rawValue:))
            ?? AppearanceSettings.defaultValue.colorSchemeMode
    }

    /// The persisted text size level, falling back to the default.
    private func storedTextSizeLevel() -> TextSizeLevel {
        rawValue(for: textSizeLevelKey)
            .flatMap(TextSizeLevel.init(rawValue:))
            ?? AppearanceSettings.defaultValue.textSizeLevel
    }

    /// The persisted visual style, falling back to the default.
    private func storedVisualStyle() -> VisualStyle {
        rawValue(for: visualStyleKey)
            .flatMap(VisualStyle.init(rawValue:))
            ?? AppearanceSettings.defaultValue.visualStyle
    }

    /// The raw stored value for [key], if any.
    private func rawValue(for key: String) -> String? {
        userDefaults.string(forKey: key)
    }
}
