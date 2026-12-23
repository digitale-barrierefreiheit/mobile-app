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

    /// The launch arguments of a device whose text is as large as
    /// possible (FR-07).
    static let largestText = [
        "-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityXXXL"
    ]

    /// The launch arguments of a device whose text is very large, but can
    /// still grow (FR-07, D-44).
    static let veryLargeText = [
        "-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityM"
    ]

    /// The environment variable that decides what the system logs about a
    /// program.
    private static let logSetting = "OS_ACTIVITY_MODE"

    /// The application instance under test with a clean persisted
    /// state, so the next launch is a first launch (FR-02, AC-02a).
    ///
    /// The system logs as much about the app as about the tests. On
    /// GitHub, that is nothing (AGENTS.md §9.3).
    ///
    /// - Parameter deviceSettings: The launch arguments that stand for
    ///   settings of the device, for example ``largestText``.
    static func makeApplicationWithCleanState(deviceSettings: [String] = []) -> XCUIApplication {
        let application = XCUIApplication()
        application.launchArguments = [persistedStateResetLaunchArgument] + deviceSettings
        application.launchEnvironment[logSetting] = ProcessInfo.processInfo.environment[logSetting]
        return application
    }

    /// The heading of an onboarding step (FR-02, FR-03).
    ///
    /// The position and the title are one heading for VoiceOver, so the
    /// query matches both parts.
    ///
    /// - Parameters:
    ///   - title: The title of the step, for example „Farbschema“.
    ///   - number: The position of the step, counted from one.
    ///   - application: The application instance under test.
    static func stepTitle(
        _ title: String,
        number: Int,
        in application: XCUIApplication
    ) -> XCUIElement {
        application.descendants(matching: .any).matching(
            NSPredicate(
                format: "label CONTAINS %@ AND label CONTAINS %@",
                "Schritt \(number) von 4",
                title
            )
        ).firstMatch
    }

    /// Scrolls down until [element] can be tapped, at most to the end of
    /// a very long screen.
    static func scroll(to element: XCUIElement, in application: XCUIApplication) {
        var remainingAttempts = 20
        while !(element.exists && element.isHittable) && remainingAttempts > 0 {
            scrollOn(in: application)
            remainingAttempts -= 1
        }
    }

    /// Scrolls down until nothing of [element] lies behind the tab bar any
    /// more, so that a picture shows all of it.
    ///
    /// An element can be tapped as soon as a small part of it is visible.
    static func scroll(toSeeAllOf element: XCUIElement, in application: XCUIApplication) {
        scroll(to: element, in: application)
        if element.frame.maxY > application.buttons[settingsTabLabel].frame.minY {
            scrollOn(in: application)
        }
    }

    /// Moves the content up by half of the screen and stops there.
    ///
    /// The finger moves slowly and rests at the end. A swipe with momentum
    /// could carry the content past the element that a test looks for.
    private static func scrollOn(in application: XCUIApplication) {
        let lowerPoint = application.coordinate(
            withNormalizedOffset: CGVector(dx: 0.5, dy: 0.75)
        )
        let upperPoint = application.coordinate(
            withNormalizedOffset: CGVector(dx: 0.5, dy: 0.25)
        )
        lowerPoint.press(
            forDuration: 0.1,
            thenDragTo: upperPoint,
            withVelocity: .slow,
            thenHoldForDuration: 0.2
        )
    }

    /// Waits until [element] is on the screen and can be tapped.
    ///
    /// - Returns: Whether that happened in time.
    static func waitUntilHittable(_ element: XCUIElement, timeout: TimeInterval = .patience) -> Bool {
        let isHittable = XCTNSPredicateExpectation(
            predicate: NSPredicate(format: "exists == true AND isHittable == true"),
            object: element
        )
        return XCTWaiter().wait(for: [isHittable], timeout: timeout) == .completed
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
    /// - Parameter deviceSettings: The launch arguments that stand for
    ///   settings of the device, for example ``largestText``.
    /// - Returns: the launched application instance.
    static func launchIntoMainScreen(deviceSettings: [String] = []) -> XCUIApplication {
        let application = makeApplicationWithCleanState(deviceSettings: deviceSettings)
        application.launch()
        guard application.staticTexts[onboardingTitle].waitForExistence(timeout: .patience) else {
            return application
        }
        application.buttons[skipLabel].tap()
        guard application.buttons[newsTabLabel].waitForExistence(timeout: .patience) else {
            XCTFail("the main screen was not reached after skipping the onboarding")
            return application
        }
        return application
    }
}
