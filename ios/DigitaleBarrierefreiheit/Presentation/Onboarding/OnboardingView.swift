import SwiftUI

/// The onboarding workflow (FR-02, FR-03).
///
/// Three appearance steps, followed by the notification consent step.
/// The whole UI reacts directly to every selection, because the root
/// view themes the app with the in-memory draft while this screen is
/// visible (FR-02, D-22). „Überspringen“ is there on every step (D-08);
/// skipping or finishing persists the current values (AC-02a).
///
/// The bars stay in place as long as the screen has room for them. With
/// very large text, or on a phone held sideways, they would leave hardly
/// any room for the options, so they scroll with them there (AC-02b,
/// D-48).
public struct OnboardingView: View {
    /// The onboarding logic of this screen.
    public let onboardingViewModel: OnboardingViewModel

    /// Ends the workflow and leaves for the main screen.
    public let onCompleted: () -> Void

    /// Whether VoiceOver reads the title of the step.
    @AccessibilityFocusState private var isStepTitleFocused: Bool

    /// The system Reduce Motion setting (AGENTS.md §4.5, §7.8).
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// The text size of the app.
    @Environment(\.dynamicTypeSize) private var textSize

    /// How much height the screen has; compact on a phone held sideways.
    @Environment(\.verticalSizeClass) private var verticalSizeClass

    /// Whether the app is on the screen or waits in the background.
    @Environment(\.scenePhase) private var scenePhase

    /// Creates the onboarding screen.
    ///
    /// - Parameters:
    ///   - onboardingViewModel: The onboarding logic.
    ///   - onCompleted: Navigation intent for skip and finish.
    public init(onboardingViewModel: OnboardingViewModel, onCompleted: @escaping () -> Void) {
        self.onboardingViewModel = onboardingViewModel
        self.onCompleted = onCompleted
    }

    public var body: some View {
        VStack(spacing: 0) {
            if hasFixedBars {
                topBar
                    .padding(.horizontal, 16)
            }
            scrollingPart
            if hasFixedBars {
                bottomBar
                    .padding(.horizontal, 16)
            }
        }
        .onChange(of: onboardingViewModel.currentStep) {
            leadToStepTitle()
        }
        .task(id: scenePhase) {
            await onboardingViewModel.refreshNotificationConsentState()
        }
    }

    /// Whether the bars stay in place while the options scroll.
    private var hasFixedBars: Bool {
        !textSize.isAccessibilitySize && verticalSizeClass != .compact
    }

    /// The current step, which always starts at its top.
    private var scrollingPart: some View {
        ScrollViewReader { scrollProxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if !hasFixedBars {
                        topBar
                    }
                    OnboardingStepTitle(step: onboardingViewModel.currentStep)
                        .accessibilityFocused($isStepTitleFocused)
                    VStack(spacing: 8) {
                        stepContent
                    }
                    if !hasFixedBars {
                        bottomBar
                    }
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .id(onboardingViewModel.currentStep)
            .onChange(of: textSize) {
                keepChosenTextSizeInView(with: scrollProxy)
            }
        }
    }

    /// The title with the skip action, which is there on every step
    /// (D-08); one below the other when they do not fit side by side.
    private var topBar: some View {
        ViewThatFits(in: .horizontal) {
            HStack {
                title
                Spacer()
                skipButton
            }
            VStack(alignment: .leading, spacing: 8) {
                title
                skipButton
            }
        }
        .padding(.vertical, 12)
    }

    /// The title of the onboarding.
    private var title: some View {
        Text("onboarding_title")
            .font(.title2)
            .fontWeight(.bold)
            .accessibilityAddTraits(.isHeader)
    }

    /// Ends the workflow with the current values (D-08).
    private var skipButton: some View {
        BrandTextButton(titleKey: "onboarding_skip") {
            onboardingViewModel.skip()
            onCompleted()
        }
        .accessibilityHint(Text("onboarding_skip_hint"))
    }

    /// The navigation between the steps: „Zurück“ and „Weiter“ or
    /// „Fertig“; one below the other when they do not fit side by side.
    ///
    /// The first step has no „Zurück“, because there is nothing to go back
    /// to.
    private var bottomBar: some View {
        ViewThatFits(in: .horizontal) {
            HStack {
                backButton
                Spacer()
                forwardButton
            }
            VStack(alignment: .leading, spacing: 8) {
                backButton
                forwardButton
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.bottom, 8)
    }

    /// Goes back to the previous step; missing on the first one.
    @ViewBuilder
    private var backButton: some View {
        if onboardingViewModel.canGoBack {
            BrandTextButton(titleKey: "onboarding_back") {
                transition { onboardingViewModel.goBack() }
            }
        }
    }

    /// Goes on to the next step or ends the workflow after the last one.
    ///
    /// The button is only as wide as its label: with two buttons in one
    /// row the iOS idiom is a compact prominent action, not a full-width
    /// bar.
    @ViewBuilder
    private var forwardButton: some View {
        if onboardingViewModel.canGoForward {
            BrandButton(titleKey: "onboarding_next") {
                transition { onboardingViewModel.advance() }
            }
        } else {
            BrandButton(titleKey: "onboarding_finish") {
                onboardingViewModel.finish()
                onCompleted()
            }
        }
    }

    /// The question of the current step with its options; the whole UI
    /// reacts directly to every choice (FR-02, FR-03, D-22).
    @ViewBuilder
    private var stepContent: some View {
        switch onboardingViewModel.currentStep {
        case .colorScheme:
            AppearanceOptionList(
                options: AppearanceOptionCatalog.colorSchemes,
                selection: onboardingViewModel.colorSchemeMode,
                onSelect: onboardingViewModel.selectColorScheme
            )
        case .textSize:
            AppearanceOptionList(
                options: AppearanceOptionCatalog.textSizes,
                selection: onboardingViewModel.textSizeLevel,
                onSelect: onboardingViewModel.selectTextSize
            )
        case .visualStyle:
            AppearanceOptionList(
                options: AppearanceOptionCatalog.visualStyles,
                selection: onboardingViewModel.visualStyle,
                onSelect: onboardingViewModel.selectVisualStyle
            )
        case .notificationConsent:
            NotificationConsentView(
                consentState: onboardingViewModel.notificationConsentState,
                onAllow: onboardingViewModel.requestNotificationPermission
            )
        }
    }

    /// Runs a step transition, honoring Reduce Motion (AGENTS.md §4.5).
    private func transition(_ action: () -> Void) {
        guard !reduceMotion else {
            action()
            return
        }
        withAnimation(.easeOut(duration: 0.2)) {
            action()
        }
    }

    /// Lets VoiceOver read the title of the new step.
    ///
    /// VoiceOver then says where the person is and reads on from there,
    /// instead of staying silent on „Weiter“ below the options (AC-02b).
    private func leadToStepTitle() {
        Task {
            try? await Task.sleep(for: VoiceOver.timeToNoticeViews)
            isStepTitleFocused = true
        }
    }

    /// Scrolls the chosen text size back into view when the text changes
    /// its size, because everything above it then moves it away (FR-07).
    ///
    /// - Parameter scrollProxy: Scrolls the options once they have their
    ///   new size.
    private func keepChosenTextSizeInView(with scrollProxy: ScrollViewProxy) {
        guard onboardingViewModel.currentStep == .textSize else {
            return
        }
        Task {
            scrollProxy.scrollTo(onboardingViewModel.textSizeLevel)
        }
    }
}
