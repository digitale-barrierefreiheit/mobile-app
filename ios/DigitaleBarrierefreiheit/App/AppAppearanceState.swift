import Observation

/// The observable appearance settings of the app (FR-05, FR-06).
///
/// Exactly one instance exists, owned by the composition root
/// (AGENTS.md §5.1). It loads the persisted settings once, applies every
/// change through ``update`` and writes it back, so all screens share one
/// current value and changes persist immediately. The onboarding screen
/// commits its draft through the same method (FR-02, FR-03).
@MainActor
@Observable
public final class AppAppearanceState {
    /// The currently effective appearance settings.
    public private(set) var appearanceSettings: AppearanceSettings

    /// The persistence behind the state (FR-06).
    private let appearanceSettingsRepository: AppearanceSettingsRepository

    /// Loads the persisted appearance settings (FR-06).
    ///
    /// - Parameter appearanceSettingsRepository: Repository to read from and write to.
    public init(appearanceSettingsRepository: AppearanceSettingsRepository) {
        self.appearanceSettingsRepository = appearanceSettingsRepository
        appearanceSettings = appearanceSettingsRepository.loadAppearanceSettings()
    }

    /// Replaces the settings and persists the new value (FR-05, AC-05).
    ///
    /// - Parameter newAppearanceSettings: The settings to apply.
    public func update(_ newAppearanceSettings: AppearanceSettings) {
        appearanceSettings = newAppearanceSettings
        appearanceSettingsRepository.saveAppearanceSettings(newAppearanceSettings)
    }
}