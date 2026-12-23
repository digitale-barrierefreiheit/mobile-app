import XCTest

/// UI tests with very large text (FR-07, AC-02b, D-48).
///
/// People with low vision set the text of their device to several times
/// its usual size. Nothing may be cut off or out of reach then.
final class LargeTextUITests: XCTestCase {
    /// The network load of the feed needs a generous window.
    private let feedLoadTimeout: TimeInterval = 30

    /// The default tap target height of this app in points (FR-07.4).
    private let defaultTapTargetHeight: CGFloat = 56

    /// Stops at the first failure, because every step builds on the one
    /// before.
    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    /// Every step of the onboarding can be read and left with the largest
    /// text of the device (AC-02b).
    func testOnboardingIsUsableWithTheLargestText() {
        let application = UITestSupport.makeApplicationWithCleanState(
            deviceSettings: UITestSupport.largestText
        )
        application.launch()
        let titles = ["Farbschema", "Textgröße", "Gestaltung", "Benachrichtigungen"]
        for (position, title) in titles.enumerated() {
            let stepTitle = UITestSupport.stepTitle(title, number: position + 1, in: application)
            XCTAssertTrue(
                stepTitle.waitForExistence(timeout: .patience),
                "the step „\(title)“ must be reachable"
            )
            let isLastStep = position == titles.count - 1
            let forwardButton = application.buttons[isLastStep ? "Fertig" : "Weiter"]
            UITestSupport.scroll(to: forwardButton, in: application)
            forwardButton.tap()
        }
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience),
            "the main screen must be reachable with the largest text"
        )
    }

    /// The chosen text size stays on the screen, although everything above
    /// it grows with the text (D-48).
    func testChosenTextSizeStaysInViewInTheSettings() {
        let application = UITestSupport.launchIntoMainScreen(
            deviceSettings: UITestSupport.veryLargeText
        )
        application.buttons[UITestSupport.settingsTabLabel].tap()
        let largestOption = application.buttons["Extra groß"]
        UITestSupport.scroll(to: largestOption, in: application)
        largestOption.tap()
        XCTAssertTrue(
            UITestSupport.waitUntilHittable(largestOption),
            "the person must not lose the option that they have just chosen"
        )
        XCTAssertTrue(largestOption.isSelected)
    }

    /// The button „Aktualisieren“ grows with the text, because it then
    /// stands above the news instead of in the bar (D-47).
    func testRefreshButtonGrowsWithTheText() {
        let application = UITestSupport.launchIntoMainScreen(
            deviceSettings: UITestSupport.largestText
        )
        let refreshButton = application.buttons["Aktualisieren"]
        XCTAssertTrue(
            refreshButton.waitForExistence(timeout: feedLoadTimeout),
            "the button must appear together with the news"
        )
        XCTAssertGreaterThan(refreshButton.frame.height, defaultTapTargetHeight)
        keepPicture(of: "Nachrichten, größte Schrift")
    }
}
