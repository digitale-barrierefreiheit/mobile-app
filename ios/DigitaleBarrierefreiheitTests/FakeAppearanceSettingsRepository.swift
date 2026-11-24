import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `AppearanceSettingsRepository` for unit tests.
///
/// Records every write so tests can verify persistence behavior
/// (FR-02, FR-05, FR-06) without touching the device.
final class FakeAppearanceSettingsRepository: AppearanceSettingsRepository, @unchecked Sendable {
    /// The currently stored appearance settings.
    var storedAppearanceSettings = AppearanceSettings.defaultValue

    /// Whether the fake reports onboarding as completed.
    var onboardingCompleted = false

    /// The number of `saveAppearanceSettings` calls.
    private(set) var saveCount = 0

    /// The number of `markOnboardingAsCompleted` calls.
    private(set) var markCompletedCount = 0

    /// The number of `completeOnboardingWithSettings` calls.
    private(set) var completeOnboardingCount = 0

    /// The current appearance preferences.
    func loadAppearanceSettings() -> AppearanceSettings {
        storedAppearanceSettings
    }

    /// Persists [appearanceSettings] as the new user preference.
    func saveAppearanceSettings(_ appearanceSettings: AppearanceSettings) {
        storedAppearanceSettings = appearanceSettings
        saveCount += 1
    }

    /// Whether the onboarding workflow has been completed (FR-02).
    func loadOnboardingCompleted() -> Bool {
        onboardingCompleted
    }

    /// Marks the onboarding workflow as completed (FR-02).
    func markOnboardingAsCompleted() {
        onboardingCompleted = true
        markCompletedCount += 1
    }

    /// Persists [appearanceSettings] and marks the onboarding workflow
    /// as completed as one operation (FR-02, AC-02a).
    func completeOnboardingWithSettings(_ appearanceSettings: AppearanceSettings) {
        completeOnboardingCount += 1
        storedAppearanceSettings = appearanceSettings
        onboardingCompleted = true
    }
}