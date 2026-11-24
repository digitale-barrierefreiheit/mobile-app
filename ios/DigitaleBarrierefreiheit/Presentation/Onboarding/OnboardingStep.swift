/// The steps of the onboarding workflow, one decision per step
/// (FR-02, FR-03).
///
/// The three appearance steps carry a single decision each; the final
/// step asks for the push-notification consent (FR-03).
public enum OnboardingStep: Int, CaseIterable, Comparable, Sendable {
    /// Farbschema (FR-02).
    case colorScheme
    /// Textgröße (FR-02).
    case textSize
    /// Gestaltung (FR-02).
    case visualStyle
    /// Benachrichtigungen (FR-03).
    case notificationConsent

    /// Compares steps in workflow order.
    public static func < (lhs: OnboardingStep, rhs: OnboardingStep) -> Bool {
        lhs.rawValue < rhs.rawValue
    }
}