import XCTest

/// UI flow tests of the onboarding (FR-02, FR-03).
///
/// Every test starts from a clean persisted state, so the onboarding
/// is shown on the first launch (FR-02).
final class OnboardingFlowUITests: XCTestCase {
    /// The application instance under test.
    private var application: XCUIApplication!

    /// Resets the persisted state before each test (FR-02, AC-02a).
    override func setUpWithError() throws {
        continueAfterFailure = false
        application = UITestSupport.makeApplicationWithCleanState()
    }

    /// The first launch shows the onboarding with all three appearance
    /// steps followed by the notification consent step (FR-02, FR-03).
    func testFirstLaunchWalksThroughAllOnboardingSteps() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        application.buttons["Weiter"].tap()
        XCTAssertTrue(application.staticTexts["Textgröße"].waitForExistence(timeout: 5))
        application.buttons["Weiter"].tap()
        XCTAssertTrue(application.staticTexts["Gestaltung"].waitForExistence(timeout: 5))
        application.buttons["Weiter"].tap()
        XCTAssertTrue(
            application.staticTexts["Benachrichtigungen"].waitForExistence(timeout: 5)
        )
    }

    /// Skipping the onboarding finishes it with the current values and
    /// reaches the main screen (D-08, AC-02a).
    func testSkipReachesTheMainScreen() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        application.buttons[UITestSupport.skipLabel].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: 10)
        )
    }

    /// Finishing the onboarding persists the completion: the next
    /// launch goes straight to the main screen (AC-02a).
    func testFinishPersistsTheOnboardingCompletion() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        advanceToConsentStep()
        application.buttons["Fertig"].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: 10)
        )

        application.terminate()
        application.launchArguments = []
        application.launch()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: 10)
        )
        XCTAssertFalse(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 2)
        )
    }

    /// The notification consent step shows the honest purpose text and
    /// either the permission trigger or the resumed outcome of the
    /// system state (FR-03, FR-06): a first launch offers „Erlauben",
    /// a re-askable denial offers „Erneut fragen", and a granted
    /// permission shows the result.
    func testConsentStepShowsHonestPurposeAndTrigger() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        advanceToConsentStep()
        XCTAssertTrue(
            UITestSupport.descendants(
                containing: "per Benachrichtigung",
                in: application
            ).firstMatch.waitForExistence(timeout: 5)
        )
        let allowTrigger = application.buttons["Erlauben"]
        let reAskTrigger = application.buttons["Erneut fragen"]
        let grantedResult = UITestSupport.descendants(
            containing: "sind erlaubt",
            in: application
        )
        let deniedResult = UITestSupport.descendants(
            containing: "abgelehnt",
            in: application
        )
        XCTAssertTrue(
            allowTrigger.waitForExistence(timeout: 5)
                || reAskTrigger.firstMatch.waitForExistence(timeout: 2)
                || grantedResult.firstMatch.waitForExistence(timeout: 2)
                || deniedResult.firstMatch.waitForExistence(timeout: 2),
            "the consent step must offer the trigger or show the resumed outcome"
        )
    }

    /// Moves from the first step to the notification consent step.
    private func advanceToConsentStep() {
        for _ in 0 ..< 3 {
            application.buttons["Weiter"].tap()
        }
    }
}