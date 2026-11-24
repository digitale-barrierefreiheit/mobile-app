import XCTest

/// Shared helpers for the UI flow tests.
///
/// The helper starts every test from a clean persisted state, so the
/// onboarding (FR-02) is shown on the first launch of each test
/// (AC-02a). The state reset is triggered by a launch argument that
/// only the test runner can set.
enum UITestSupport {
    /// The title shown on the onboarding screen (FR-02).
    static let onboardingTitle = "Einrichtung"

    /// The label of the always-visible skip action (D-08).
    static let skipLabel = "Überspringen"

    /// The label of the news tab (FR-04).
    static let newsTabLabel = "Nachrichten"

    /// The stable identifier of a news list row (FR-04).
    ///
    /// The rows carry the live feed content, so the tests address them
    /// by this stable identifier instead of by a concrete title
    /// (D-21).
    static let newsRowIdentifier = "news_list_row"

    /// The label of the settings tab (FR-05).
    static let settingsTabLabel = "Einstellungen"

    /// The application name shown in the app-info block (FR-05).
    static let applicationNameLabel = "Digitale Barrierefreiheit"

    /// The launch argument that wipes the app's persisted state
    /// (FR-02, AC-02a).
    static let persistedStateResetLaunchArgument = "--reset-persisted-state"

    /// The application instance under test with a clean persisted
    /// state, so the next launch is a first launch (FR-02, AC-02a).
    static func makeApplicationWithCleanState() -> XCUIApplication {
        let application = XCUIApplication()
        application.launchArguments = [persistedStateResetLaunchArgument]
        return application
    }

    /// The button query whose accessibility label contains [text].
    ///
    /// Combined rows (FR-07) expose one label per row, so a contained
    /// match addresses the row regardless of its other texts.
    static func buttons(
        containing text: String,
        in application: XCUIApplication
    ) -> XCUIElementQuery {
        application.buttons.matching(
            NSPredicate(format: "label CONTAINS %@", text)
        )
    }

    /// The query of the news list rows (FR-04).
    ///
    /// The rows carry a stable identifier, so the query stays
    /// independent of the live feed content (D-21).
    static func newsRows(in application: XCUIApplication) -> XCUIElementQuery {
        application.buttons.matching(
            NSPredicate(format: "identifier == %@", newsRowIdentifier)
        )
    }

    /// The query of all descendants whose label or value contains
    /// [text], independent of the element type.
    ///
    /// Combined rows and label/value pairs (FR-07) expose one
    /// accessibility element per row, so the query must not depend on
    /// the element type.
    static func descendants(
        containing text: String,
        in application: XCUIApplication
    ) -> XCUIElementQuery {
        application.descendants(matching: .any).matching(
            NSPredicate(format: "label CONTAINS %@ OR value CONTAINS %@", text, text)
        )
    }

    /// The query of the app-name row of the app-info block (FR-05).
    ///
    /// The row combines the row caption "App" and the application name
    /// into one accessibility label, so the query matches both parts.
    static func applicationNameRow(in application: XCUIApplication) -> XCUIElementQuery {
        application.descendants(matching: .any).matching(
            NSPredicate(
                format: "label CONTAINS %@ AND label CONTAINS %@",
                "App",
                applicationNameLabel
            )
        )
    }

    /// Launches the app from a clean state and, if the onboarding is
    /// shown, skips it and waits until the main screen is reachable, so
    /// every test starts from the same deterministic state.
    ///
    /// - Returns: the launched application instance.
    static func launchIntoMainScreen() -> XCUIApplication {
        let application = makeApplicationWithCleanState()
        application.launch()
        guard application.staticTexts[onboardingTitle].waitForExistence(timeout: 10) else {
            return application
        }
        application.buttons[skipLabel].tap()
        guard application.buttons[newsTabLabel].waitForExistence(timeout: 10) else {
            XCTFail("the main screen was not reached after skipping the onboarding")
            return application
        }
        return application
    }
}