import XCTest

/// The accessibility checks of the system find no barriers on any screen
/// (FR-07, AGENTS.md §7).
final class AccessibilityAuditUITests: XCTestCase {
    /// What the system checks: the names, roles and sizes of the controls,
    /// and whether there is text that VoiceOver does not reach.
    ///
    /// `ScreenContrastTests` calculates the contrasts from the color
    /// values, which is more exact than measuring them on the screen.
    /// `LargeTextUITests` covers very large text, because the system looks
    /// at it while the words are still moving to their new lines.
    private let checks: XCUIAccessibilityAuditType = [
        .elementDetection, .hitRegion, .sufficientElementDescription, .trait
    ]

    /// The network load of the feed needs a generous window.
    private let feedLoadTimeout: TimeInterval = 30

    /// How often the system may try to finish the check of one screen.
    private let mostAttempts = 3

    /// The error „Audit failed to complete in time“: the system has given
    /// up and has not checked the screen.
    private let unfinishedCheck = NSError(
        domain: "com.apple.xcode.xctest.accessibilityAudit",
        code: -56
    )

    /// Shows the barriers of all screens in one run.
    override func setUpWithError() throws {
        continueAfterFailure = true
    }

    /// The four steps of the onboarding have no barriers (FR-02, FR-03).
    func testOnboardingHasNoBarriers() throws {
        let application = UITestSupport.makeApplicationWithCleanState()
        application.launch()
        let titles = ["Farbschema", "Textgröße", "Gestaltung", "Benachrichtigungen"]
        for (position, title) in titles.enumerated() {
            let stepTitle = UITestSupport.stepTitle(title, number: position + 1, in: application)
            XCTAssertTrue(stepTitle.waitForExistence(timeout: .patience))
            try checkScreen("Einrichtung, Schritt \(position + 1)", of: application)
            guard position < titles.count - 1 else {
                return
            }
            application.buttons["Weiter"].tap()
        }
    }

    /// The news list and an open article have no barriers (FR-04).
    func testNewsHaveNoBarriers() throws {
        let application = UITestSupport.launchIntoMainScreen()
        let firstRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(firstRow.waitForExistence(timeout: feedLoadTimeout))
        try checkScreen("Nachrichten", of: application)
        firstRow.tap()
        XCTAssertTrue(application.staticTexts["Nachricht"].waitForExistence(timeout: .patience))
        try checkScreen("Nachricht", of: application)
    }

    /// The settings have no barriers, neither at their beginning nor at
    /// their end (FR-05).
    func testSettingsHaveNoBarriers() throws {
        let application = UITestSupport.launchIntoMainScreen()
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
        try checkScreen("Einstellungen, Anfang", of: application)
        let lastLink = UITestSupport.descendants(
            containing: "Mitglied werden",
            in: application
        ).firstMatch
        UITestSupport.scroll(to: lastLink, in: application)
        try checkScreen("Einstellungen, Ende", of: application)
    }

    /// Keeps a picture of the open screen and lets the system check it, and
    /// asks again if it did not finish.
    ///
    /// The system gives up after about 25 seconds, for example on a
    /// simulator that has just started and is still busy. That says
    /// nothing about the screen. A barrier that the system finds is a
    /// failure at the first attempt.
    ///
    /// - Parameters:
    ///   - name: What people see on the screen, for the picture.
    ///   - application: The application instance under test.
    private func checkScreen(_ name: String, of application: XCUIApplication) throws {
        keepPicture(of: name)
        for _ in 1 ..< mostAttempts {
            do {
                return try application.performAccessibilityAudit(for: checks)
            } catch where isUnfinishedCheck(error) {
                continue
            }
        }
        try application.performAccessibilityAudit(for: checks)
    }

    /// Whether [error] only says that the check of the screen did not
    /// finish.
    private func isUnfinishedCheck(_ error: Error) -> Bool {
        let reason = error as NSError
        return reason.domain == unfinishedCheck.domain && reason.code == unfinishedCheck.code
    }
}
