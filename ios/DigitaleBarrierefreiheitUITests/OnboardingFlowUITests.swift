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
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        assertStepIsShown("Farbschema", number: 1)
        application.buttons["Weiter"].tap()
        assertStepIsShown("Textgröße", number: 2)
        application.buttons["Weiter"].tap()
        assertStepIsShown("Gestaltung", number: 3)
        application.buttons["Weiter"].tap()
        assertStepIsShown("Benachrichtigungen", number: 4)
    }

    /// „Zurück“ leads to the previous step. The first step has no such
    /// button, because it would do nothing there (FR-02).
    func testBackButtonLeadsToThePreviousStep() {
        application.launch()
        assertStepIsShown("Farbschema", number: 1)
        XCTAssertFalse(application.buttons["Zurück"].exists)
        application.buttons["Weiter"].tap()
        assertStepIsShown("Textgröße", number: 2)
        application.buttons["Zurück"].tap()
        assertStepIsShown("Farbschema", number: 1)
    }

    /// Skipping the onboarding finishes it with the current values and
    /// reaches the main screen (D-08, AC-02a).
    func testSkipReachesTheMainScreen() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        application.buttons[UITestSupport.skipLabel].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience)
        )
    }

    /// Finishing the onboarding persists the completion: the next
    /// launch goes straight to the main screen (AC-02a).
    func testFinishPersistsTheOnboardingCompletion() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        advanceToConsentStep()
        application.buttons["Fertig"].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience)
        )

        application.terminate()
        application.launchArguments = []
        application.launch()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience)
        )
        XCTAssertFalse(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 2)
        )
    }

    /// The notification consent step shows the honest purpose text and
    /// either the permission trigger or the resumed outcome of the
    /// system state (FR-03, FR-06): a first launch offers „Erlauben",
    /// and an earlier decision shows its result.
    func testConsentStepShowsHonestPurposeAndTrigger() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        advanceToConsentStep()
        XCTAssertTrue(
            UITestSupport.descendants(
                containing: "per Benachrichtigung",
                in: application
            ).firstMatch.waitForExistence(timeout: .patience)
        )
        let allowTrigger = application.buttons["Erlauben"]
        let grantedResult = UITestSupport.descendants(
            containing: "sind erlaubt",
            in: application
        )
        let deniedResult = UITestSupport.descendants(
            containing: "sind nicht erlaubt",
            in: application
        )
        XCTAssertTrue(
            allowTrigger.waitForExistence(timeout: 5)
                || grantedResult.firstMatch.waitForExistence(timeout: 2)
                || deniedResult.firstMatch.waitForExistence(timeout: 2),
            "the consent step must offer the trigger or show the resumed outcome"
        )
    }

    /// Waits for the heading of a step (FR-02, FR-03).
    ///
    /// - Parameters:
    ///   - title: The title of the step.
    ///   - number: The position of the step, counted from one.
    private func assertStepIsShown(_ title: String, number: Int) {
        XCTAssertTrue(
            UITestSupport.stepTitle(title, number: number, in: application)
                .waitForExistence(timeout: .patience),
            "step \(number) of the onboarding must be shown"
        )
    }

    /// Moves from the first step to the notification consent step.
    private func advanceToConsentStep() {
        for _ in 0 ..< 3 {
            application.buttons["Weiter"].tap()
        }
    }
}
