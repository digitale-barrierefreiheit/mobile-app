import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Stub holding the result of the faked permission request.
private final class PermissionRequestStub: @unchecked Sendable {
    /// Whether the faked system dialog grants the permission.
    var result = false
}

/// Specification of the onboarding workflow model (FR-02, FR-03).
///
/// The model starts on the color scheme step with the persisted draft
/// or the system defaults preselected, walks the steps in order, keeps
/// the appearance draft in memory and persists it atomically only on
/// skip or finish (AC-02a). The notification consent maps the system
/// outcome onto the consent state, seeds from the system plus the
/// persisted outcome and persists terminal outcomes (FR-03, FR-06).
@MainActor
@Suite
struct OnboardingViewModelTests {
    /// The shared appearance state backed by the fake persistence.
    private var appearanceState = AppAppearanceState(
        appearanceSettingsRepository: FakeAppearanceSettingsRepository()
    )

    /// The in-memory persistence used by the model.
    private let appearanceSettingsRepository = FakeAppearanceSettingsRepository()

    /// The in-memory consent persistence used by the model.
    private let consentStateRepository = FakeNotificationConsentStateRepository()

    /// The fake system notification permission.
    private let notificationPermissionRepository = FakeNotificationPermissionRepository()

    /// The stub holding the faked permission request result.
    private let permissionRequestStub = PermissionRequestStub()

    /// Creates the model under test with a faked permission request.
    private func makeViewModel() -> OnboardingViewModel {
        OnboardingViewModel(
            appearanceState: appearanceState,
            appearanceSettingsRepository: appearanceSettingsRepository,
            notificationConsentStateRepository: consentStateRepository,
            notificationPermissionRepository: notificationPermissionRepository,
            requestNotificationPermission: { [permissionRequestStub] in
                permissionRequestStub.result
            }
        )
    }

    /// The workflow starts on the color scheme step with the system
    /// defaults preselected (FR-02).
    @Test
    func shouldStartOnColorSchemeStepWithSystemDefaults() {
        let viewModel = makeViewModel()
        #expect(viewModel.currentStep == .colorScheme)
        #expect(viewModel.colorSchemeMode == .systemDefault)
        #expect(viewModel.textSizeLevel == .systemDefault)
        #expect(viewModel.visualStyle == .normal)
        #expect(viewModel.notificationConsentState == .notRequested)
    }

    /// The draft resumes from the persisted settings, so an
    /// interrupted onboarding shows the previous choices (FR-02,
    /// AC-02a).
    @Test
    func shouldResumeDraftFromPersistedSettings() {
        appearanceSettingsRepository.storedAppearanceSettings = AppearanceSettings(
            colorSchemeMode: .dark,
            textSizeLevel: .large,
            visualStyle: .highContrast
        )
        let viewModel = makeViewModel()
        #expect(viewModel.colorSchemeMode == .dark)
        #expect(viewModel.textSizeLevel == .large)
        #expect(viewModel.visualStyle == .highContrast)
    }

    /// The steps advance in workflow order and stop at the last step
    /// (FR-02).
    @Test
    func shouldAdvanceStepsInWorkflowOrder() {
        let viewModel = makeViewModel()
        viewModel.advance()
        #expect(viewModel.currentStep == .textSize)
        viewModel.advance()
        #expect(viewModel.currentStep == .visualStyle)
        viewModel.advance()
        #expect(viewModel.currentStep == .notificationConsent)
        viewModel.advance()
        #expect(viewModel.currentStep == .notificationConsent)
    }

    /// The steps go back in reverse order and stop at the first step
    /// (FR-02).
    @Test
    func shouldGoBackToPreviousStep() {
        let viewModel = makeViewModel()
        viewModel.advance()
        viewModel.advance()
        viewModel.goBack()
        #expect(viewModel.currentStep == .textSize)
        viewModel.goBack()
        #expect(viewModel.currentStep == .colorScheme)
        viewModel.goBack()
        #expect(viewModel.currentStep == .colorScheme)
    }

    /// The draft selections update the draft values (FR-02).
    @Test
    func shouldUpdateDraftSelections() {
        let viewModel = makeViewModel()
        viewModel.selectColorScheme(.dark)
        viewModel.selectTextSize(.extraLarge)
        viewModel.selectVisualStyle(.highContrast)
        #expect(viewModel.colorSchemeMode == .dark)
        #expect(viewModel.textSizeLevel == .extraLarge)
        #expect(viewModel.visualStyle == .highContrast)
    }

    /// Skipping persists the current draft and marks onboarding
    /// completed as one atomic operation (D-08, AC-02a).
    @Test
    func shouldPersistDraftAndMarkCompletedOnSkip() {
        let viewModel = makeViewModel()
        viewModel.selectColorScheme(.dark)
        viewModel.skip()
        #expect(appearanceState.appearanceSettings.colorSchemeMode == .dark)
        #expect(appearanceState.appearanceSettings.textSizeLevel == .systemDefault)
        #expect(appearanceSettingsRepository.completeOnboardingCount == 1)
        #expect(appearanceSettingsRepository.markCompletedCount == 0)
    }

    /// Finishing persists the current draft and marks onboarding
    /// completed as one atomic operation (FR-02, AC-02a).
    @Test
    func shouldPersistDraftAndMarkCompletedOnFinish() {
        let viewModel = makeViewModel()
        viewModel.selectTextSize(.small)
        viewModel.finish()
        #expect(appearanceState.appearanceSettings.textSizeLevel == .small)
        #expect(appearanceSettingsRepository.completeOnboardingCount == 1)
    }

    /// A granted request maps onto the granted consent state
    /// (FR-03).
    @Test
    func shouldMapGrantedPermissionOntoGrantedConsent() async {
        let viewModel = makeViewModel()
        permissionRequestStub.result = true
        await viewModel.requestNotificationPermission()
        #expect(viewModel.notificationConsentState == .granted)
    }

    /// A re-askable denial maps onto the denied consent state (FR-03).
    @Test
    func shouldMapDeniedPermissionOntoDeniedConsent() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .denied
        await viewModel.requestNotificationPermission()
        #expect(viewModel.notificationConsentState == .denied)
    }

    /// A permanent denial maps onto the permanent consent state,
    /// which offers the system settings path (FR-03).
    @Test
    func shouldMapPermanentDenialOntoPermanentlyDeniedConsent() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .permanentlyDenied
        await viewModel.requestNotificationPermission()
        #expect(viewModel.notificationConsentState == .permanentlyDenied)
    }

    /// The granted consent outcome is persisted (FR-06).
    @Test
    func shouldPersistGrantedConsentOutcome() async {
        let viewModel = makeViewModel()
        permissionRequestStub.result = true
        await viewModel.requestNotificationPermission()
        #expect(consentStateRepository.storedConsentState == .granted)
    }

    /// The denied consent outcome is persisted, so the „Erneut
    /// fragen" path survives a restart (FR-03, FR-06).
    @Test
    func shouldPersistDeniedConsentOutcome() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .denied
        await viewModel.requestNotificationPermission()
        #expect(consentStateRepository.storedConsentState == .denied)
    }

    /// The seeding reports granted when the system already allows
    /// notifications (FR-03).
    @Test
    func shouldSeedGrantedConsentFromSystemState() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .granted
        await viewModel.seedInitialStates()
        #expect(viewModel.notificationConsentState == .granted)
    }

    /// The seeding reports not requested when the system never asked
    /// and nothing was persisted (FR-03, FR-06).
    @Test
    func shouldSeedNotRequestedWithoutSystemDecision() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .notDetermined
        await viewModel.seedInitialStates()
        #expect(viewModel.notificationConsentState == .notRequested)
    }

    /// The seeding resumes the persisted outcome when the system
    /// never asked (FR-03, FR-06).
    @Test
    func shouldSeedPersistedOutcomeWithoutSystemDecision() async {
        let viewModel = makeViewModel()
        consentStateRepository.storedConsentState = .granted
        notificationPermissionRepository.currentState = .notDetermined
        await viewModel.seedInitialStates()
        #expect(viewModel.notificationConsentState == .granted)
    }

    /// The seeding falls back to denied when the system denies and
    /// nothing was persisted (FR-03).
    @Test
    func shouldSeedDeniedWithoutPersistedOutcome() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .denied
        await viewModel.seedInitialStates()
        #expect(viewModel.notificationConsentState == .denied)
    }

    /// The seeding resumes the persisted outcome when the system
    /// denies (FR-03, FR-06).
    @Test
    func shouldSeedPersistedOutcomeForSystemDenial() async {
        let viewModel = makeViewModel()
        consentStateRepository.storedConsentState = .permanentlyDenied
        notificationPermissionRepository.currentState = .denied
        await viewModel.seedInitialStates()
        #expect(viewModel.notificationConsentState == .permanentlyDenied)
    }
}
