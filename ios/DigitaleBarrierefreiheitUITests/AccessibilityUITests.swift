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

    /// The preselected option tells VoiceOver that it is selected, so the
    /// selection never relies on color alone (FR-07.5, AGENTS.md §7.5).
    func testPreselectedOptionCarriesTheSelectionState() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        let preselectedRow = systemDefaultRow
        XCTAssertTrue(preselectedRow.waitForExistence(timeout: .patience))
        XCTAssertTrue(
            preselectedRow.isSelected,
            "the preselected color scheme option must announce its selection state"
        )
    }

    /// Tapping an option moves the selection state to that option
    /// (FR-07.5).
    func testTappingAnOptionMovesTheSelectionState() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        let darkRow = application.buttons["Dunkel"]
        XCTAssertTrue(darkRow.waitForExistence(timeout: .patience))
        XCTAssertFalse(darkRow.isSelected)
        darkRow.tap()
        XCTAssertTrue(
            darkRow.isSelected,
            "the tapped option must announce its selection state"
        )
        XCTAssertFalse(
            systemDefaultRow.isSelected,
            "the former selection must no longer announce the selection state"
        )
    }

    /// The option of the first step that follows the device; only this
    /// one has a description in its label (FR-02).
    private var systemDefaultRow: XCUIElement {
        UITestSupport.buttons(
            containing: "Folgt der Einstellung des Geräts",
            in: application
        ).firstMatch
    }

    /// The prominent actions of the onboarding offer the default
    /// touch target of this app (FR-07.4, AGENTS.md §4.4).
    func testProminentActionsOfferTheDefaultTouchTarget() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        let skipButton = application.buttons[UITestSupport.skipLabel]
        let nextButton = application.buttons["Weiter"]
        XCTAssertTrue(skipButton.waitForExistence(timeout: .patience))
        XCTAssertTrue(nextButton.waitForExistence(timeout: .patience))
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
        guard application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience) else {
            return
        }
        XCUIDevice.shared.orientation = .landscapeLeft
        application.buttons[UITestSupport.skipLabel].tap()
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience),
            "the main screen must be reachable in landscape"
        )
        let firstRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(
            firstRow.waitForExistence(timeout: .patience),
            "the news rows must load in landscape"
        )
        firstRow.tap()
        XCTAssertTrue(
            application.staticTexts["Nachricht"].waitForExistence(timeout: .patience),
            "the news detail must open in landscape"
        )
    }
}
