import XCTest

/// UI flow tests of the settings section (FR-05).
///
/// The tests cover the tab navigation and the live effect of the
/// appearance settings (AC-05). Every test starts on the main screen.
final class SettingsFlowUITests: XCTestCase {
    /// The application instance under test.
    private var application: XCUIApplication!

    /// Starts each test on the main screen (FR-02, FR-05).
    override func setUpWithError() throws {
        continueAfterFailure = false
        application = UITestSupport.launchIntoMainScreen()
    }

    /// The tab bar switches between the news and the settings section
    /// (FR-04, FR-05).
    func testTabNavigationSwitchesBetweenNewsAndSettings() {
        XCTAssertTrue(
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: 10)
        )
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        application.buttons[UITestSupport.newsTabLabel].tap()
        let newsRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(
            newsRow.waitForExistence(timeout: 30),
            "the news list must show feed rows after the tab switch"
        )
    }

    /// Changing the color scheme applies immediately, and VoiceOver
    /// learns which option is selected (FR-05, AC-05, AGENTS.md §7.5).
    func testChangingTheColorSchemeConveysTheSelectionState() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        let darkOption = application.buttons["Dunkel"]
        XCTAssertTrue(darkOption.waitForExistence(timeout: 5))
        XCTAssertFalse(darkOption.isSelected)

        darkOption.tap()
        XCTAssertTrue(darkOption.isSelected)
        XCTAssertFalse(application.buttons["Hell"].isSelected)
    }

    /// „Hoher Kontrast“ takes effect at once: every row gets a border, so
    /// that nobody needs spaces or colors to tell the rows apart (FR-05,
    /// AC-05, AGENTS.md §4.2).
    func testHighContrastShowsBordersAroundTheRows() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        let option = UITestSupport.buttons(containing: "Hoher Kontrast", in: application).firstMatch
        UITestSupport.scroll(to: option, in: application)
        XCTAssertFalse(RowBorder.isVisible(around: option))

        option.tap()
        XCTAssertTrue(option.isSelected)
        XCTAssertTrue(
            RowBorder.waitUntilVisible(around: option),
            "the person must see at once that the app shows more contrast"
        )
    }

    /// Selecting a color scheme persists it: after a restart the
    /// selection is restored (FR-05, AC-05).
    func testChangingTheColorSchemePersistsAcrossRestart() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        application.buttons["Dunkel"].tap()

        application.terminate()
        application.launchArguments = []
        application.launch()
        application.buttons[UITestSupport.settingsTabLabel].tap()
        let darkOption = application.buttons["Dunkel"]
        XCTAssertTrue(darkOption.waitForExistence(timeout: 10))
        XCTAssertTrue(darkOption.isSelected)
    }

    /// The app-info block shows the association contact (FR-05).
    func testAppInfoShowsTheAssociationContact() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        scrollUntilAssociationContactVisible()
        XCTAssertTrue(
            UITestSupport.descendants(
                containing: "verein@digitale-barrierefreiheit.org",
                in: application
            ).firstMatch.exists
        )
    }

    /// Pressing the phone number on a device without a phone app says so
    /// and names the number, instead of doing nothing (FR-05, D-51).
    ///
    /// The simulator has no phone app. Should it get one, the system
    /// takes over, and there is nothing to explain.
    func testPhoneNumberExplainsAMissingPhoneApp() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        let phoneRow = UITestSupport.descendants(
            containing: "0911 477 94 24-0",
            in: application
        ).firstMatch
        UITestSupport.scroll(to: phoneRow, in: application)
        phoneRow.tap()
        let explanation = UITestSupport.descendants(
            containing: "keine App zum Telefonieren",
            in: application
        ).firstMatch
        XCTAssertTrue(
            UITestSupport.waitUntilHittable(explanation)
                || application.state != .runningForeground,
            "the app must say on the screen that the device cannot make calls"
        )
    }

    /// Scrolls down until the association contact row is on screen.
    private func scrollUntilAssociationContactVisible() {
        let contactQuery = UITestSupport.descendants(
            containing: "verein@digitale-barrierefreiheit.org",
            in: application
        )
        var remainingAttempts = 10
        while !contactQuery.firstMatch.exists && remainingAttempts > 0 {
            application.swipeUp()
            Thread.sleep(forTimeInterval: 0.4)
            remainingAttempts -= 1
        }
    }
}
