import Foundation
import Observation


/// The top-level navigation state of the app (AGENTS.md §5.1).
///
/// The app moves through ``AppPhase/splash`` and then either to
/// ``AppPhase/onboarding`` (first start or incomplete onboarding, FR-02)
/// or to ``AppPhase/main``. Inside the main phase the user switches
/// between ``MainSection/news`` and ``MainSection/settings``
/// (FR-04, FR-05). Screens render this state; they never navigate
/// themselves.
public enum AppPhase: Equatable, Sendable {
    /// The splash screen (FR-01).
    case splash
    /// The onboarding workflow (FR-02, FR-03).
    case onboarding
    /// The main screen with the two sections.
    case main
}

/// The two sections of the main phase (FR-04, FR-05).
public enum MainSection: Equatable, Sendable {
    /// The news list and detail.
    case news
    /// The settings.
    case settings
}

/// The observable navigation state machine (AGENTS.md §5.1).
///
/// Exactly one instance exists, owned by the composition root
/// (AGENTS.md §5.1). Screens mutate it only through the explicit
/// transition methods, which makes every state change testable and
/// keeps the data flow unidirectional: user intent in, new state out.
@MainActor
@Observable
public final class AppNavigationState {
    /// The currently shown phase.
    public private(set) var phase: AppPhase

    /// The section of the main phase the user is looking at.
    public private(set) var mainSection: MainSection

    /// The news article the detail screen shows, or nil for the list.
    public private(set) var selectedNewsArticle: NewsArticle?

    /// Creates the state machine in its initial state.
    public init() {
        phase = .splash
        mainSection = .news
        selectedNewsArticle = nil
    }

    /// Leaves the splash screen (FR-01).
    ///
    /// Onboarding is shown while it is not completed (FR-02); the
    /// main screen is the direct fallback, so a broken splash path can
    /// never trap the user (AC-02).
    ///
    /// - Parameter onboardingCompleted: Whether onboarding finished before.
    public func finishSplash(onboardingCompleted: Bool) {
        phase = onboardingCompleted ? .main : .onboarding
    }

    /// Leaves the onboarding workflow, reached after skip or finish
    /// (FR-02, FR-03, D-08).
    public func finishOnboarding() {
        phase = .main
    }

    /// Switches the main section and closes any open news detail.
    ///
    /// - Parameter section: The section to show.
    public func selectMainSection(_ section: MainSection) {
        mainSection = section
        selectedNewsArticle = nil
    }

    /// Opens the detail of a news article (FR-04).
    ///
    /// - Parameter article: The article to show.
    public func openNewsArticle(_ article: NewsArticle) {
        selectedNewsArticle = article
    }

    /// Closes the news detail and returns to the list (FR-04).
    public func closeNewsArticle() {
        selectedNewsArticle = nil
    }
}