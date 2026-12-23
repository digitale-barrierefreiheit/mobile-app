import SwiftUI

/// The localized step title with the step counter, which VoiceOver reads as
/// one heading (FR-02, AGENTS.md §7.1).
struct OnboardingStepTitle: View {
    /// The step currently on screen.
    let step: OnboardingStep

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(stepIndicator)
                .font(.subheadline)
                .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
            Text(step.titleKey)
                .font(.title)
        }
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isHeader)
    }

    /// The position of the step in the workflow, for example „Schritt 1
    /// von 4“.
    private var stepIndicator: String {
        String(
            format: String(localized: "onboarding_step_indicator"),
            step.rawValue + 1,
            OnboardingStep.allCases.count
        )
    }
}

/// The question that a step asks (FR-02, FR-03).
extension OnboardingStep {
    /// The localized heading of the step.
    var titleKey: LocalizedStringKey {
        switch self {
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
