import XCTest

/// UI tests of the accessibility guarantees (FR-07, AGENTS.md §7).
///
/// Covers the selection state exposure of the onboarding options
/// (FR-07.5), the default touch target of the prominent actions
/// (FR-07.4) and the usability in landscape, which the app supports
/// for iPad (AGENTS.md §7.6, Info.plist decision D-26).
final class AccessibilityUITests: XCTestCase {
    /// The application instance under test.
    private var application: XCUIApplication!

    /// The default tap target height of this app in points (FR-07.4).
    private let defaultTapTargetHeight: CGFloat = 56

    /// The selection state word appended to the option row labels
    /// (FR-07.5).
    private let selectionStateWord = "ausgewählt"

    /// Resets the persisted state before each test (FR-02, AC-02a).
    override func setUpWithError() throws {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .portrait
        application = UITestSupport.makeApplicationWithCleanState()
    }

    /// Returns the device to portrait, so later tests do not inherit
    /// the landscape orientation of the usability test.
    override func tearDown() {
        XCUIDevice.shared.orientation = .portrait
        super.tearDown()
    }

    /// The preselected option carries the selection state in its
    /// label, so the selection never relies on color alone
    /// (FR-07.5, AGENTS.md §7.5).
    func testPreselectedOptionCarriesTheSelectionState() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        let preselectedRow = UITestSupport.buttons(
            containing: "Folgt der Einstellung des Geräts, \(selectionStateWord)",
            in: application
        )
        XCTAssertTrue(
            preselectedRow.firstMatch.waitForExistence(timeout: 5),
            "the preselected color scheme option must announce its selection state"
        )
    }

    /// Tapping an option moves the selection state to that option
    /// (FR-07.5).
    func testTappingAnOptionMovesTheSelectionState() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        XCTAssertTrue(application.buttons["Dunkel"].waitForExistence(timeout: 5))
        application.buttons["Dunkel"].tap()
        let selectedRow = UITestSupport.buttons(
            containing: "Dunkel, \(selectionStateWord)",
            in: application
        )
        XCTAssertTrue(
            selectedRow.firstMatch.waitForExistence(timeout: 5),
            "the tapped option must announce its selection state"
        )
        let formerDefaultRow = UITestSupport.buttons(
            containing: "Folgt der Einstellung des Geräts, \(selectionStateWord)",
            in: application
        )
        XCTAssertEqual(
            formerDefaultRow.count,
            0,
            "the former selection must no longer announce the selection state"
        )
    }

    /// The prominent actions of the onboarding offer the default
    /// touch target of this app (FR-07.4, AGENTS.md §4.4).
    func testProminentActionsOfferTheDefaultTouchTarget() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10)
        )
        let skipButton = application.buttons[UITestSupport.skipLabel]
        let nextButton = application.buttons["Weiter"]
        XCTAssertTrue(skipButton.waitForExistence(timeout: 5))
        XCTAssertTrue(nextButton.waitForExistence(timeout: 5))
        XCTAssertGreaterThanOrEqual(
            skipButton.frame.height,
            defaultTapTargetHeight,
            "the skip action must offer the default touch target"
        )
        XCTAssertGreaterThanOrEqual(
            nextButton.frame.height,
            defaultTapTargetHeight,
            "the next action must offer the default touch target"
        )
    }

    /// The main screen stays usable in landscape, so the app respects
    /// the supported orientations of the device (AGENTS.md §7.6,
    /// Info.plist decision D-26).
    ///
    /// The app is launched in portrait and then rotated, so the test
    /// covers a live rotation of the running app in addition to the
    /// landscape layout.
    func testMainScreenIsUsableInLandscape() {
        application.launch()
        guard application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: 10) else {
            return
        }
        XCUIDevice.shared.orientation = .landscapeLeft
        application.buttons[UITestSupport.skipLabel].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: 10),
            "the main screen must be reachable in landscape"
        )
        let firstRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(
            firstRow.waitForExistence(timeout: 30),
            "the news rows must load in landscape"
        )
        firstRow.tap()
        XCTAssertTrue(
            application.staticTexts["Nachricht"].waitForExistence(timeout: 10),
            "the news detail must open in landscape"
        )
    }
}
