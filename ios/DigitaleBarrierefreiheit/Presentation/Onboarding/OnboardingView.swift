import SwiftUI
import UIKit

/// The onboarding workflow (FR-02, FR-03).
///
/// Three appearance steps, followed by the notification consent step.
/// The whole UI reacts directly to every selection, because the root
/// view themes the app with the in-memory draft while this screen is
/// visible (FR-02, D-22). „Überspringen“ is always visible (D-08);
/// skipping or finishing persists the current values (AC-02a). Every
/// selection and step change is announced to VoiceOver (FR-07).
public struct OnboardingView: View {
    /// The onboarding logic of this screen.
    public let onboardingViewModel: OnboardingViewModel

    /// Ends the workflow and leaves for the main screen.
    public let onCompleted: () -> Void

    /// The system Reduce Motion setting (AGENTS.md §4.5, §7.8).
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// Opens external URLs, used for the system settings (FR-03).
    @Environment(\.openURL) private var openUrl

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
            topBar
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    OnboardingStepTitleView(step: onboardingViewModel.currentStep)
                    stepContent
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            bottomBar
        }
        .onChange(of: onboardingViewModel.currentStep) { _, step in
            announceStep(step)
        }
        .task {
            await onboardingViewModel.seedInitialStates()
        }
    }

    /// The top row with the title and the always-visible skip action (D-08).
    private var topBar: some View {
        HStack {
            Text("onboarding_title")
                .font(.title2)
                .fontWeight(.bold)
                .accessibilityAddTraits(.isHeader)
            Spacer()
            Button {
                onboardingViewModel.skip()
                onCompleted()
            } label: {
                Text("onboarding_skip")
                    .frame(minHeight: defaultTapTargetHeight)
            }
            .accessibilityHint(Text("onboarding_skip_hint"))
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
    }

    /// The bottom navigation row: „Zurück“ and „Weiter“ / „Fertig“.
    ///
    /// The primary button keeps the default touch target through the
    /// label height (AGENTS.md §4.4) but sizes to its content instead
    /// of filling the whole row: with two buttons in one row the iOS
    /// idiom is a compact prominent action, not a full-width bar.
    private var bottomBar: some View {
        HStack {
            Button {
                transition { onboardingViewModel.goBack() }
            } label: {
                Text("onboarding_back")
                    .frame(minHeight: defaultTapTargetHeight)
            }
            .disabled(!onboardingViewModel.canGoBack)
            Spacer()
            if onboardingViewModel.canGoForward {
                Button {
                    transition { onboardingViewModel.advance() }
                } label: {
                    Text("onboarding_next")
                        .frame(
                            minWidth: stepNavigationButtonMinimumWidth,
                            minHeight: defaultTapTargetHeight
                        )
                }
                .buttonStyle(.borderedProminent)
            } else {
                Button {
                    onboardingViewModel.finish()
                    onCompleted()
                } label: {
                    Text("onboarding_finish")
                        .frame(
                            minWidth: stepNavigationButtonMinimumWidth,
                            minHeight: defaultTapTargetHeight
                        )
                }
                .buttonStyle(.borderedProminent)
            }
        }
        .padding(.horizontal, 16)
        .padding(.bottom, 8)
    }

    /// The default tap target height of this app (AGENTS.md §4.4).
    private var defaultTapTargetHeight: CGFloat {
        56
    }

    /// The minimum width of the step navigation button (AGENTS.md §4.4).
    ///
    /// Without a minimum width the short „Weiter“/„Fertig“ label leaves
    /// the prominent button narrow and tall, which reads as a circle
    /// instead of a normal elliptic button.
    private var stepNavigationButtonMinimumWidth: CGFloat {
        120
    }

    /// The content of the current step (FR-02, FR-03).
    @ViewBuilder
    private var stepContent: some View {
        switch onboardingViewModel.currentStep {
        case .colorScheme:
            colorSchemeStep
        case .textSize:
            textSizeStep
        case .visualStyle:
            visualStyleStep
        case .notificationConsent:
            notificationConsentStep
        }
    }

    /// Step 1: color scheme options; the whole UI reacts directly
    /// (FR-02, D-22).
    private var colorSchemeStep: some View {
        AppearanceOptionList(
            options: colorSchemeOptions,
            selection: onboardingViewModel.colorSchemeMode
        ) { mode in
            onboardingViewModel.selectColorScheme(mode)
            announceSelection(optionTitleKey: optionTitleKey(for: mode))
        }
    }

    /// Step 2: text size options; the whole UI reacts directly
    /// (FR-02, D-22).
    private var textSizeStep: some View {
        AppearanceOptionList(
            options: TextSizeLevel.allCases.map { level in
                AppearanceOption(
                    identifier: level.rawValue,
                    titleKey: optionTitleKey(for: level),
                    descriptionKey: nil,
                    value: level
                )
            },
            selection: onboardingViewModel.textSizeLevel
        ) { level in
            onboardingViewModel.selectTextSize(level)
            announceSelection(optionTitleKey: optionTitleKey(for: level))
        }
    }

    /// Step 3: visual style options; the whole UI reacts directly
    /// (FR-02, D-22).
    private var visualStyleStep: some View {
        AppearanceOptionList(
            options: visualStyleOptions,
            selection: onboardingViewModel.visualStyle
        ) { style in
            onboardingViewModel.selectVisualStyle(style)
            announceSelection(optionTitleKey: optionTitleKey(for: style))
        }
    }

    /// Step 4: honest notification consent (FR-03).
    private var notificationConsentStep: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("onboarding_notifications_explanation")
            consentContent
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .onChange(of: onboardingViewModel.notificationConsentState) { _, state in
            announceConsentResult(state)
        }
    }

    /// The consent-specific content per state (FR-03).
    @ViewBuilder
    private var consentContent: some View {
        switch onboardingViewModel.notificationConsentState {
        case .notRequested, .requestPending:
            Button {
                Task {
                    await onboardingViewModel.requestNotificationPermission()
                }
            } label: {
                Text("onboarding_notifications_allow")
                    .frame(maxWidth: .infinity, minHeight: 56)
            }
            .buttonStyle(.borderedProminent)
            .accessibilityHint(Text("onboarding_notifications_allow_hint"))
        case .granted:
            consentResultText("onboarding_notifications_granted")
        case .denied:
            consentResultText("onboarding_notifications_denied")
            Button {
                Task {
                    await onboardingViewModel.requestNotificationPermission()
                }
            } label: {
                Text("onboarding_notifications_ask_again")
                    .frame(maxWidth: .infinity, minHeight: 56)
            }
            .buttonStyle(.borderedProminent)
            .accessibilityHint(Text("onboarding_notifications_ask_again_hint"))
        case .permanentlyDenied:
            consentResultText("onboarding_notifications_permanently_denied")
            Button {
                openSystemSettings()
            } label: {
                Text("onboarding_notifications_open_settings")
                    .frame(maxWidth: .infinity, minHeight: 56)
            }
            .buttonStyle(.borderedProminent)
        }
    }

    /// The result text of a consent outcome (FR-03).
    private func consentResultText(_ messageKey: LocalizedStringKey) -> some View {
        Text(messageKey)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    /// The color scheme options (FR-02).
    private var colorSchemeOptions: [AppearanceOption<ColorSchemeMode>] {
        [
            AppearanceOption(
                identifier: ColorSchemeMode.systemDefault.rawValue,
                titleKey: optionTitleKey(for: ColorSchemeMode.systemDefault),
                descriptionKey: "color_scheme_system_default_description",
                value: .systemDefault
            ),
            AppearanceOption(
                identifier: ColorSchemeMode.light.rawValue,
                titleKey: optionTitleKey(for: .light),
                descriptionKey: nil,
                value: .light
            ),
            AppearanceOption(
                identifier: ColorSchemeMode.dark.rawValue,
                titleKey: optionTitleKey(for: .dark),
                descriptionKey: nil,
                value: .dark
            ),
        ]
    }

    /// The visual style options (FR-02).
    private var visualStyleOptions: [AppearanceOption<VisualStyle>] {
        [
            AppearanceOption(
                identifier: VisualStyle.normal.rawValue,
                titleKey: optionTitleKey(for: VisualStyle.normal),
                descriptionKey: "visual_style_normal_description",
                value: .normal
            ),
            AppearanceOption(
                identifier: VisualStyle.highContrast.rawValue,
                titleKey: optionTitleKey(for: .highContrast),
                descriptionKey: "visual_style_high_contrast_description",
                value: .highContrast
            ),
        ]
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

    /// Opens the app's page in the system settings (FR-03).
    private func openSystemSettings() {
        guard let systemSettingsUrl = URL(string: UIApplication.openSettingsURLString) else {
            return
        }
        openUrl(systemSettingsUrl)
    }

    /// The localized title key of a color scheme mode.
    private func optionTitleKey(for mode: ColorSchemeMode) -> String {
        switch mode {
        case .systemDefault:
            return "color_scheme_system_default"
        case .light:
            return "color_scheme_light"
        case .dark:
            return "color_scheme_dark"
        }
    }

    /// The localized title key of a text size level.
    private func optionTitleKey(for level: TextSizeLevel) -> String {
        switch level {
        case .systemDefault:
            return "text_size_system_default"
        case .small:
            return "text_size_small"
        case .normal:
            return "text_size_normal"
        case .large:
            return "text_size_large"
        case .extraLarge:
            return "text_size_extra_large"
        case .extraExtraLarge:
            return "text_size_extra_extra_large"
        }
    }

    /// The localized title key of a visual style.
    private func optionTitleKey(for style: VisualStyle) -> String {
        switch style {
        case .normal:
            return "visual_style_normal"
        case .highContrast:
            return "visual_style_high_contrast"
        }
    }

    /// Announces a step change to VoiceOver (FR-07).
    private func announceStep(_ step: OnboardingStep) {
        let stepAnnouncement: String = switch step {
        case .colorScheme:
            String(localized: "onboarding_color_scheme_title")
        case .textSize:
            String(localized: "onboarding_text_size_title")
        case .visualStyle:
            String(localized: "onboarding_visual_style_title")
        case .notificationConsent:
            String(localized: "onboarding_notifications_title")
        }
        AccessibilityNotification.Announcement(stepAnnouncement).post()
    }

    /// Announces an option selection to VoiceOver (FR-07).
    private func announceSelection(optionTitleKey: String) {
        AccessibilityNotification.Announcement(
            String(localized: String.LocalizationValue(optionTitleKey))
        ).post()
    }

    /// Announces a consent outcome to VoiceOver (FR-03, FR-07).
    private func announceConsentResult(_ state: NotificationConsentState) {
        switch state {
        case .granted:
            AccessibilityNotification.Announcement(
                String(localized: "onboarding_notifications_granted")
            ).post()
        case .denied:
            AccessibilityNotification.Announcement(
                String(localized: "onboarding_notifications_denied")
            ).post()
        case .permanentlyDenied:
            AccessibilityNotification.Announcement(
                String(localized: "onboarding_notifications_permanently_denied")
            ).post()
        case .notRequested, .requestPending:
            break
        }
    }
}

/// The localized step title with the step counter (FR-02).
private struct OnboardingStepTitleView: View {
    /// The step currently on screen.
    let step: OnboardingStep

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The body of the title block.
    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(String(format: String(localized: "onboarding_step_indicator"), stepIndex, OnboardingStep.allCases.count))
                .font(.subheadline)
                .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
            Text(stepTitleKey)
                .font(.title)
                .accessibilityAddTraits(.isHeader)
        }
    }

    /// The one-based position of the step in the workflow.
    private var stepIndex: Int {
        step.rawValue + 1
    }

    /// The localized heading of the step.
    private var stepTitleKey: LocalizedStringKey {
        switch step {
        case .colorScheme:
            return "onboarding_color_scheme_title"
        case .textSize:
            return "onboarding_text_size_title"
        case .visualStyle:
            return "onboarding_visual_style_title"
        case .notificationConsent:
            return "onboarding_notifications_title"
        }
    }
}