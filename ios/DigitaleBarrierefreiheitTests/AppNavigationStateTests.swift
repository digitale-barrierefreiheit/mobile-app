import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the navigation state machine (AGENTS.md §5.1).
///
/// The app moves through splash to either onboarding or main; inside
/// the main phase the user switches between news and settings and
/// opens news details.
@MainActor
@Suite
struct AppNavigationStateTests {
    /// The state machine under test.
    private let navigationState = AppNavigationState()

    /// The state machine starts on the splash phase.
    @Test
    func shouldStartOnSplashPhase() {
        #expect(navigationState.phase == .splash)
    }

    /// The splash leaves to onboarding while onboarding is not
    /// completed (FR-02).
    @Test
    func shouldLeaveSplashToOnboardingWhenOnboardingIsNotCompleted() {
        navigationState.finishSplash(onboardingCompleted: false)
        #expect(navigationState.phase == .onboarding)
    }

    /// The splash leaves to the main screen when onboarding was
    /// completed (FR-01, AC-02).
    @Test
    func shouldLeaveSplashToMainWhenOnboardingIsCompleted() {
        navigationState.finishSplash(onboardingCompleted: true)
        #expect(navigationState.phase == .main)
    }

    /// The onboarding leaves to the main screen after skip or finish
    /// (FR-02, D-08).
    @Test
    func shouldLeaveOnboardingToMain() {
        navigationState.finishSplash(onboardingCompleted: false)
        navigationState.finishOnboarding()
        #expect(navigationState.phase == .main)
    }

    /// The main screen starts on the news section (FR-04).
    @Test
    func shouldStartMainOnNewsSection() {
        navigationState.finishSplash(onboardingCompleted: true)
        #expect(navigationState.mainSection == .news)
    }

    /// Switching the section closes an open news detail (FR-04, FR-05).
    @Test
    func shouldSwitchSectionAndCloseNewsDetail() {
        navigationState.finishSplash(onboardingCompleted: true)
        navigationState.openNewsArticle(SampleNewsArticle.linked)
        navigationState.selectMainSection(.settings)
        #expect(navigationState.mainSection == .settings)
        #expect(navigationState.selectedNewsArticle == nil)
    }

    /// Opening a news article sets the detail selection (FR-04).
    @Test
    func shouldOpenNewsArticle() {
        navigationState.openNewsArticle(SampleNewsArticle.linked)
        #expect(navigationState.selectedNewsArticle == SampleNewsArticle.linked)
    }

    /// Closing the news detail clears the selection (FR-04).
    @Test
    func shouldCloseNewsArticle() {
        navigationState.openNewsArticle(SampleNewsArticle.linked)
        navigationState.closeNewsArticle()
        #expect(navigationState.selectedNewsArticle == nil)
    }
}