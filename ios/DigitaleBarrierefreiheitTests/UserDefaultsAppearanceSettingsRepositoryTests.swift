import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the UserDefaults appearance persistence
/// (FR-02, FR-05, FR-06).
///
/// Runs against a throwaway user defaults suite, so the standard suite
/// of the test runner stays untouched.
@Suite
struct UserDefaultsAppearanceSettingsRepositoryTests {
    /// The repository under test and its throwaway defaults.
    private var repository: (
        repository: UserDefaultsAppearanceSettingsRepository,
        defaults: UserDefaults
    ) {
        let suiteName = "UserDefaultsAppearanceSettingsRepositoryTests.\(UUID().uuidString)"
        return (
            repository: UserDefaultsAppearanceSettingsRepository(
                userDefaults: UserDefaults(suiteName: suiteName)!
            ),
            defaults: UserDefaults(suiteName: suiteName)!
        )
    }

    /// The first read returns the default settings (FR-02).
    @Test
    func shouldReturnTheDefaultSettingsWithoutStoredValues() {
        let repository = self.repository
        #expect(repository.repository.loadAppearanceSettings() == AppearanceSettings.defaultValue)
        #expect(!repository.repository.loadOnboardingCompleted())
    }

    /// Stored settings survive a reload (FR-05, FR-06).
    @Test
    func shouldReturnTheStoredSettingsAfterASave() {
        let repository = self.repository
        repository.repository.saveAppearanceSettings(
            AppearanceSettings(
                colorSchemeMode: .dark,
                textSizeLevel: .extraLarge,
                visualStyle: .highContrast
            )
        )
        #expect(
            repository.repository.loadAppearanceSettings()
                == AppearanceSettings(
                    colorSchemeMode: .dark,
                    textSizeLevel: .extraLarge,
                    visualStyle: .highContrast
                )
        )
    }

    /// A corrupted stored value falls back to the default settings, so
    /// the app never fails on a broken store (FR-06, AGENTS.md §8).
    @Test
    func shouldFallBackToTheDefaultsForACorruptedStore() {
        let repository = self.repository
        repository.defaults.set("nonsense", forKey: "color_scheme_mode")
        repository.defaults.set("nonsense", forKey: "text_size_level")
        repository.defaults.set("nonsense", forKey: "visual_style")
        #expect(repository.repository.loadAppearanceSettings() == AppearanceSettings.defaultValue)
    }

    /// The onboarding flag survives a reload (FR-02, FR-06).
    @Test
    func shouldReturnTrueForTheStoredOnboardingFlag() {
        let repository = self.repository
        repository.repository.markOnboardingAsCompleted()
        #expect(repository.repository.loadOnboardingCompleted())
    }

    /// The atomic completion persists settings and flag together
    /// (FR-02, AC-02a).
    @Test
    func shouldPersistSettingsAndOnboardingFlagAtomically() {
        let repository = self.repository
        repository.repository.completeOnboardingWithSettings(
            AppearanceSettings(
                colorSchemeMode: .light,
                textSizeLevel: .large,
                visualStyle: .normal
            )
        )
        #expect(
            repository.repository.loadAppearanceSettings()
                == AppearanceSettings(
                    colorSchemeMode: .light,
                    textSizeLevel: .large,
                    visualStyle: .normal
                )
        )
        #expect(repository.repository.loadOnboardingCompleted())
    }
}
