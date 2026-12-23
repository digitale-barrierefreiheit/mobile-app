import Observation

/// Drives the onboarding workflow (FR-02, FR-03).
///
/// Holds the in-memory draft of the appearance settings, advances the
/// step navigation (one decision per step) and maps the system
/// permission outcome onto the consent state. The draft is persisted
/// only when the workflow ends via skip or finish (AC-02a); the commit
/// goes through ``AppAppearanceState`` so the main screen picks up the
/// result immediately. The consent step starts with the last outcome
/// that the app knows of; as soon as the system has answered, only its
/// current state counts, because the user can change the permission in
/// the system settings at any time (FR-03, FR-06).
@MainActor
@Observable
public final class OnboardingViewModel {
    /// The step currently on screen.
    public private(set) var currentStep: OnboardingStep

    /// The color scheme selected in the draft (FR-02).
    public private(set) var colorSchemeMode: ColorSchemeMode

    /// The text size selected in the draft (FR-02).
    public private(set) var textSizeLevel: TextSizeLevel

    /// The visual style selected in the draft (FR-02).
    public private(set) var visualStyle: VisualStyle

    /// The consent outcome of the notification step (FR-03).
    public private(set) var notificationConsentState: NotificationConsentState

    /// The shared appearance state the draft is committed to (FR-05).
    private let appearanceState: AppAppearanceState

    /// The persistence of the onboarding flag and settings (FR-02, FR-06).
    private let appearanceSettingsRepository: AppearanceSettingsRepository

    /// The persistence of the notification consent state (FR-03, FR-06).
    private let notificationConsentStateRepository: NotificationConsentStateRepository

    /// The system notification permission (FR-03).
    private let notificationPermissionRepository: NotificationPermissionRepository

    /// Asks the system for the notification permission, returning true
    /// when it was granted. Injectable so tests can fake the dialog.
    private let requestNotificationPermission: () async -> Bool

    /// Creates the model preselected with the persisted draft or the
    /// system defaults (FR-02, first step).
    ///
    /// The appearance draft resumes from the persisted settings, so an
    /// interrupted onboarding (AC-02a) shows the user their previous
    /// choices; a first start shows the system defaults. The consent
    /// state starts with the persisted outcome and is corrected by
    /// ``refreshNotificationConsentState()`` once the system has answered.
    ///
    /// - Parameters:
    ///   - appearanceState: Shared appearance state for the draft commit.
    ///   - appearanceSettingsRepository: Persistence of settings and the
    ///     onboarding flag.
    ///   - notificationConsentStateRepository: Persistence of the
    ///     consent state.
    ///   - notificationPermissionRepository: System notification
    ///     permission.
    ///   - requestNotificationPermission: Request closure (injectable).
    public init(
        appearanceState: AppAppearanceState,
        appearanceSettingsRepository: AppearanceSettingsRepository,
        notificationConsentStateRepository: NotificationConsentStateRepository,
        notificationPermissionRepository: NotificationPermissionRepository,
        requestNotificationPermission: @escaping () async -> Bool
    ) {
        let persistedSettings = appearanceSettingsRepository.loadAppearanceSettings()
        self.appearanceState = appearanceState
        self.appearanceSettingsRepository = appearanceSettingsRepository
        self.notificationConsentStateRepository = notificationConsentStateRepository
        self.notificationPermissionRepository = notificationPermissionRepository
        self.requestNotificationPermission = requestNotificationPermission
        self.currentStep = .colorScheme
        self.colorSchemeMode = persistedSettings.colorSchemeMode
        self.textSizeLevel = persistedSettings.textSizeLevel
        self.visualStyle = persistedSettings.visualStyle
        self.notificationConsentState =
            notificationConsentStateRepository.loadPersistedConsentState() ?? .notRequested
    }

    /// Reads the notification permission from the system (FR-03).
    ///
    /// The user can change it in the system settings while the app waits
    /// in the background; without this, the step would keep saying that
    /// notifications are not allowed. An open system dialog is left alone,
    /// because it reports its result itself. The user may also open it
    /// while the system is still answering.
    public func refreshNotificationConsentState() async {
        guard notificationConsentState != .requestPending else {
            return
        }
        let systemState = await notificationPermissionRepository.readCurrentState()
        guard notificationConsentState != .requestPending else {
            return
        }
        notificationConsentState = consentState(for: systemState)
    }

    /// The appearance settings represented by the current draft
    /// (FR-02, D-22).
    ///
    /// The root view themes the whole app with this draft while the
    /// onboarding is on screen, so every selection is reflected
    /// immediately across the entire UI, not only in a preview area.
    public var draftAppearanceSettings: AppearanceSettings {
        AppearanceSettings(
            colorSchemeMode: colorSchemeMode,
            textSizeLevel: textSizeLevel,
            visualStyle: visualStyle
        )
    }

    /// Selects the color scheme in the draft (FR-02).
    ///
    /// - Parameter mode: The color scheme to select.
    public func selectColorScheme(_ mode: ColorSchemeMode) {
        colorSchemeMode = mode
    }

    /// Selects the text size level in the draft (FR-02).
    ///
    /// - Parameter level: The text size to select.
    public func selectTextSize(_ level: TextSizeLevel) {
        textSizeLevel = level
    }

    /// Selects the visual style in the draft (FR-02).
    ///
    /// - Parameter style: The visual style to select.
    public func selectVisualStyle(_ style: VisualStyle) {
        visualStyle = style
    }

    /// Whether the user can move back to the previous step.
    public var canGoBack: Bool {
        currentStep > .colorScheme
    }

    /// Whether the user can move on to the next step.
    public var canGoForward: Bool {
        currentStep < .notificationConsent
    }

    /// Moves one step forward; stays on the last step (FR-02).
    public func advance() {
        guard let next = OnboardingStep(rawValue: currentStep.rawValue + 1) else { return }
        currentStep = next
    }

    /// Moves one step back; stays on the first step (FR-02).
    public func goBack() {
        guard let previous = OnboardingStep(rawValue: currentStep.rawValue - 1) else { return }
        currentStep = previous
    }

    /// Asks the system for the notification permission (FR-03).
    ///
    /// Marks the request as pending, triggers the system dialog, maps
    /// the outcome onto the consent state and persists the terminal
    /// outcome (FR-06).
    public func requestNotificationPermission() async {
        notificationConsentState = .requestPending
        let isGranted = await requestNotificationPermission()
        notificationConsentState =
            isGranted
                ? .granted
                : consentState(for: await notificationPermissionRepository.readCurrentState())
        persistConsentStateIfTerminal()
    }

    /// The consent state that fits what the system allows right now
    /// (FR-03).
    private func consentState(
        for systemState: NotificationPermissionState
    ) -> NotificationConsentState {
        switch systemState {
        case .notDetermined:
            return .notRequested
        case .granted:
            return .granted
        case .denied:
            return .denied
        case .permanentlyDenied:
            return .permanentlyDenied
        }
    }

    /// Stores the consent state once it is a terminal outcome (FR-06).
    private func persistConsentStateIfTerminal() {
        let consentState = notificationConsentState
        guard consentState.isPersistent else {
            return
        }
        notificationConsentStateRepository.savePersistedConsentState(consentState)
    }

    /// Ends the workflow without further questions (D-08): persists the
    /// current draft and marks onboarding completed (AC-02a).
    public func skip() {
        persistDraftAndMarkCompleted()
    }

    /// Finishes the workflow after the consent step: persists the draft
    /// and marks onboarding completed (FR-02, AC-02a).
    public func finish() {
        persistDraftAndMarkCompleted()
    }

    /// Persists the draft and marks onboarding as completed (AC-02a).
    private func persistDraftAndMarkCompleted() {
        appearanceState.update(draftAppearanceSettings)
        appearanceSettingsRepository.completeOnboardingWithSettings(draftAppearanceSettings)
    }
}
