import Foundation

/// Persistence seam for the appearance preferences and the onboarding
/// flag (FR-02, FR-05, FR-06).
///
/// Implementations store the values locally only; nothing leaves the
/// device (AGENTS.md §10).
public protocol AppearanceSettingsRepository: Sendable {
    /// The current appearance preferences.
    func loadAppearanceSettings() -> AppearanceSettings

    /// Persists [appearanceSettings] as the new user preference.
    func saveAppearanceSettings(_ appearanceSettings: AppearanceSettings)

    /// Whether the onboarding workflow has been completed (FR-02).
    func loadOnboardingCompleted() -> Bool

    /// Marks the onboarding workflow as completed (FR-02).
    func markOnboardingAsCompleted()

    /// Persists [appearanceSettings] and marks the onboarding workflow
    /// as completed as one operation (FR-02, AC-02a).
    ///
    /// A force-quit between a separate settings save and the flag write
    /// could leave inconsistent state; the atomic write keeps skip,
    /// finish and an interrupted onboarding consistent (AC-02a).
    func completeOnboardingWithSettings(_ appearanceSettings: AppearanceSettings)
}
