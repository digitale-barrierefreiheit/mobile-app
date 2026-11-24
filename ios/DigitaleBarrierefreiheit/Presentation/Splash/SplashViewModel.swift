import Observation

/// Drives the splash screen (FR-01).
///
/// On start it reads whether onboarding was completed, keeps the splash
/// visible for a short minimum time (so the logo is perceivable without
/// flicker), then reports readiness. The screen then calls
/// `AppNavigationState.finishSplash`, which guarantees the fallback:
/// onboarding or main screen, never a dead end (AC-02).
@MainActor
@Observable
public final class SplashViewModel {
    /// The minimum splash display time, mirroring Google's splash
    /// guidelines (FR-01, D-07).
    private let minimumSplashDurationSeconds = 0.5

    /// Whether the splash content may be replaced by the next screen.
    public private(set) var isReady = false

    /// Whether onboarding finished in an earlier start (FR-02).
    public private(set) var onboardingCompleted = false

    /// The settings persistence used to read the onboarding flag (FR-06).
    private let appearanceSettingsRepository: AppearanceSettingsRepository

    /// Creates the model and reads the persisted state.
    ///
    /// - Parameter appearanceSettingsRepository: Persistence of the appearance settings.
    public init(appearanceSettingsRepository: AppearanceSettingsRepository) {
        self.appearanceSettingsRepository = appearanceSettingsRepository
        onboardingCompleted = appearanceSettingsRepository.loadOnboardingCompleted()
    }

    /// Waits until the splash may be replaced and flags readiness.
    public func prepare() async {
        try? await Task.sleep(for: .seconds(minimumSplashDurationSeconds))
        isReady = true
    }
}