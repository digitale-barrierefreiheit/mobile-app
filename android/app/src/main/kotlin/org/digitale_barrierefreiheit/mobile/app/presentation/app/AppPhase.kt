package org.digitale_barrierefreiheit.mobile.app.presentation.app

/**
 * The top-level phases of the app (AGENTS.md §5.1).
 *
 * The app moves through [Splash] and then either to [Onboarding]
 * (first start or incomplete onboarding, FR-02) or to [Main].
 */
enum class AppPhase {

    /** The splash screen (FR-01). */
    Splash,

    /** The onboarding workflow (FR-02, FR-03). */
    Onboarding,

    /** The main screen with news and settings (FR-04, FR-05). */
    Main,
}