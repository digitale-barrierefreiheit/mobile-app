import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Stub holding the result of the faked permission request.
private final class PermissionRequestStub: @unchecked Sendable {
    /// Whether the faked system dialog grants the permission.
    var result = false

    /// Keeps the faked dialog open until it opens; nil answers at once.
    var answerGate: LoadGate?
}

/// Specification of the onboarding workflow model (FR-02, FR-03).
///
/// The model starts on the color scheme step with the persisted draft
/// or the system defaults preselected, walks the steps in order, keeps
/// the appearance draft in memory and persists it atomically only on
/// skip or finish (AC-02a). The notification consent starts with the
/// persisted outcome, follows the system as soon as it has answered and
/// persists terminal outcomes (FR-03, FR-06).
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
                await permissionRequestStub.answerGate?.waitForOpening()
                return permissionRequestStub.result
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

    /// A request without a decision, for example because of an error,
    /// leaves the action „Erlauben“ in place (FR-03).
    @Test
    func shouldOfferTheRequestAgainWithoutADecision() async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .notDetermined
        await viewModel.requestNotificationPermission()
        #expect(viewModel.notificationConsentState == .notRequested)
        #expect(consentStateRepository.storedConsentState == nil)
    }

    /// The step starts with the persisted outcome until the system has
    /// answered (FR-03, FR-06).
    @Test
    func shouldStartWithThePersistedConsentOutcome() {
        consentStateRepository.storedConsentState = .permanentlyDenied
        #expect(makeViewModel().notificationConsentState == .permanentlyDenied)
    }

    /// The step shows what the system allows (FR-03).
    @Test(
        arguments: [
            (NotificationPermissionState.notDetermined, NotificationConsentState.notRequested),
            (.granted, .granted),
            (.denied, .denied),
            (.permanentlyDenied, .permanentlyDenied)
        ]
    )
    func shouldFollowThePermissionOfTheSystem(
        systemState: NotificationPermissionState,
        consentState: NotificationConsentState
    ) async {
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = systemState
        await viewModel.refreshNotificationConsentState()
        #expect(viewModel.notificationConsentState == consentState)
    }

    /// The system has the last word: a permission that was given or taken
    /// back in the system settings counts, whatever is persisted (FR-03,
    /// FR-06).
    @Test
    func shouldNoticeAChangeInTheSystemSettings() async {
        consentStateRepository.storedConsentState = .permanentlyDenied
        let viewModel = makeViewModel()
        notificationPermissionRepository.currentState = .granted
        await viewModel.refreshNotificationConsentState()
        #expect(viewModel.notificationConsentState == .granted)
        notificationPermissionRepository.currentState = .permanentlyDenied
        await viewModel.refreshNotificationConsentState()
        #expect(viewModel.notificationConsentState == .permanentlyDenied)
    }

    /// While the system dialog is open, only its own result counts. The
    /// system is not even asked, because its answer would be outdated as
    /// soon as the user has decided (FR-03).
    @Test
    func shouldLeaveAnOpenSystemDialogAlone() async {
        let dialog = LoadGate()
        permissionRequestStub.answerGate = dialog
        permissionRequestStub.result = true
        notificationPermissionRepository.currentState = .notDetermined
        let viewModel = makeViewModel()
        let request = Task { await viewModel.requestNotificationPermission() }
        await waitUntil { viewModel.notificationConsentState == .requestPending }
        await viewModel.refreshNotificationConsentState()
        #expect(viewModel.notificationConsentState == .requestPending)
        #expect(notificationPermissionRepository.readCount == 0)
        dialog.open()
        await request.value
        #expect(viewModel.notificationConsentState == .granted)
    }

    /// A slow answer of the system does not close a dialog that the user
    /// has opened in the meantime (FR-03).
    @Test
    func shouldIgnoreAnAnswerThatArrivesDuringTheSystemDialog() async {
        let slowAnswer = LoadGate()
        let dialog = LoadGate()
        notificationPermissionRepository.answerGate = slowAnswer
        notificationPermissionRepository.currentState = .notDetermined
        permissionRequestStub.answerGate = dialog
        permissionRequestStub.result = true
        let viewModel = makeViewModel()
        let refresh = Task { await viewModel.refreshNotificationConsentState() }
        await waitUntil { notificationPermissionRepository.readCount == 1 }
        let request = Task { await viewModel.requestNotificationPermission() }
        await waitUntil { viewModel.notificationConsentState == .requestPending }
        slowAnswer.open()
        await refresh.value
        #expect(viewModel.notificationConsentState == .requestPending)
        dialog.open()
        await request.value
        #expect(viewModel.notificationConsentState == .granted)
    }

    /// Waits until a condition holds or the deadline is over.
    ///
    /// - Parameter condition: What the test waits for.
    private func waitUntil(_ condition: () -> Bool) async {
        let deadline = ContinuousClock.now + .seconds(5)
        while !condition() {
            guard ContinuousClock.now < deadline else {
                Issue.record("The expected state was not reached in time.")
                return
            }
            try? await Task.sleep(for: .milliseconds(5))
        }
    }
}
