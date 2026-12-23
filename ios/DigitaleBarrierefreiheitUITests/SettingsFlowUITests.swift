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
            application.buttons[UITestSupport.newsTabLabel].waitForExistence(timeout: .patience)
        )
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
        application.buttons[UITestSupport.newsTabLabel].tap()
        let newsRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(
            newsRow.waitForExistence(timeout: .patience),
            "the news list must show feed rows after the tab switch"
        )
    }

    /// Changing the color scheme applies immediately, and VoiceOver
    /// learns which option is selected (FR-05, AC-05, AGENTS.md §7.5).
    func testChangingTheColorSchemeConveysTheSelectionState() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
        let darkOption = application.buttons["Dunkel"]
        XCTAssertTrue(darkOption.waitForExistence(timeout: .patience))
        XCTAssertFalse(darkOption.isSelected)

        darkOption.tap()
        XCTAssertTrue(darkOption.isSelected)
        XCTAssertFalse(application.buttons["Hell"].isSelected)
        keepPicture(of: "Einstellungen, dunkel")
    }

    /// „Hoher Kontrast“ takes effect at once: every row gets a border, so
    /// that nobody needs spaces or colors to tell the rows apart (FR-05,
    /// AC-05, AGENTS.md §4.2).
    func testHighContrastShowsBordersAroundTheRows() {
        let option = showTheHighContrastOption()
        XCTAssertFalse(RowBorder.isVisible(around: option))

        option.tap()
        XCTAssertTrue(option.isSelected)
        XCTAssertTrue(
            RowBorder.waitUntilVisible(around: option),
            "the person must see at once that the app shows more contrast"
        )
        keepPicture(of: "Einstellungen, Hoher Kontrast")
    }

    /// An app that starts with „Hoher Kontrast“ shows the borders without
    /// another tap (FR-05, AC-05).
    func testHighContrastShowsBordersAfterARestart() {
        showTheHighContrastOption().tap()

        application.terminate()
        application.launchArguments = []
        application.launch()
        let option = showTheHighContrastOption()
        XCTAssertTrue(option.isSelected)
        XCTAssertTrue(
            RowBorder.waitUntilVisible(around: option),
            "the person must not have to choose more contrast again"
        )
    }

    /// Opens the settings and scrolls down until the whole option „Hoher
    /// Kontrast“ can be seen.
    ///
    /// - Returns: The option.
    private func showTheHighContrastOption() -> XCUIElement {
        let settingsTab = application.buttons[UITestSupport.settingsTabLabel]
        XCTAssertTrue(settingsTab.waitForExistence(timeout: .patience))
        settingsTab.tap()
        let option = UITestSupport.buttons(containing: "Hoher Kontrast", in: application).firstMatch
        UITestSupport.scroll(toSeeAllOf: option, in: application)
        return option
    }

    /// Selecting a color scheme persists it: after a restart the
    /// selection is restored (FR-05, AC-05).
    func testChangingTheColorSchemePersistsAcrossRestart() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
        application.buttons["Dunkel"].tap()

        application.terminate()
        application.launchArguments = []
        application.launch()
        application.buttons[UITestSupport.settingsTabLabel].tap()
        let darkOption = application.buttons["Dunkel"]
        XCTAssertTrue(darkOption.waitForExistence(timeout: .patience))
        XCTAssertTrue(darkOption.isSelected)
    }

    /// The app-info block shows the association contact (FR-05).
    func testAppInfoShowsTheAssociationContact() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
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
        XCTAssertTrue(application.staticTexts["Farbschema"].waitForExistence(timeout: .patience))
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
