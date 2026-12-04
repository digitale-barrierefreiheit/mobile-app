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
        let row = UITestSupport.buttons(
            containing: "Digitale Barrierefreiheit geht uns alle an",
            in: application
        )
        XCTAssertTrue(
            row.firstMatch.waitForExistence(timeout: 15),
            "the news list must show its first feed row after the tab switch"
        )
        XCTAssertEqual(row.count, 1)
    }

    /// Changing the color scheme applies immediately and the selection
    /// is conveyed by its accessibility label, not by color alone
    /// (FR-05, AC-05, AGENTS.md §7.5).
    func testChangingTheColorSchemeConveysTheSelectionState() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: 5))
        let darkOption = application.buttons["Dunkel"]
        XCTAssertTrue(darkOption.waitForExistence(timeout: 5))
        XCTAssertEqual(darkOption.label, "Dunkel")

        darkOption.tap()
        let selectedDark = application.buttons.matching(
            NSPredicate(format: "label BEGINSWITH %@", "Dunkel, ausgewählt")
        )
        XCTAssertEqual(selectedDark.count, 1)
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
        let selectedDark = application.buttons.matching(
            NSPredicate(format: "label BEGINSWITH %@", "Dunkel, ausgewählt")
        )
        XCTAssertTrue(selectedDark.firstMatch.waitForExistence(timeout: 10))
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