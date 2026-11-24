import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the splash screen model (FR-01).
///
/// The model reads the onboarding flag from persistence, keeps the
/// splash visible for a short minimum time, then reports readiness.
@MainActor
@Suite
struct SplashViewModelTests {
    /// The in-memory persistence used by the model.
    private var appearanceSettingsRepository = FakeAppearanceSettingsRepository()

    /// Creates the model under test.
    private func makeViewModel() -> SplashViewModel {
        SplashViewModel(
            appearanceSettingsRepository: appearanceSettingsRepository
        )
    }

    /// The model reports the onboarding state from persistence (FR-02).
    @Test
    func shouldReportOnboardingStateFromPersistence() {
        appearanceSettingsRepository.onboardingCompleted = true
        #expect(makeViewModel().onboardingCompleted)

        appearanceSettingsRepository.onboardingCompleted = false
        #expect(!makeViewModel().onboardingCompleted)
    }

    /// The model is not ready before prepare is called (FR-01).
    @Test
    func shouldNotBeReadyBeforePrepare() {
        #expect(!makeViewModel().isReady)
    }

    /// The model becomes ready after prepare completes (FR-01, AC-01).
    @Test
    func shouldBecomeReadyAfterPrepare() async {
        let viewModel = makeViewModel()
        await viewModel.prepare()
        #expect(viewModel.isReady)
    }
}