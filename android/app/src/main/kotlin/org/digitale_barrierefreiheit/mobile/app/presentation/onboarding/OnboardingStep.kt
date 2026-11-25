package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

/**
 * The steps of the onboarding workflow, one decision per step (FR-02, FR-03).
 *
 * The three appearance steps carry a single decision each; the final
 * step asks for the push-notification consent (FR-03).
 */
enum class OnboardingStep {

    /** Farbschema (FR-02). */
    ColorScheme,

    /** Textgröße (FR-02). */
    TextSize,

    /** Gestaltung (FR-02). */
    VisualStyle,

    /** Benachrichtigungen (FR-03). */
    NotificationConsent,
}