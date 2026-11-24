import XCTest

/// UI flow test for the app launch (FR-01, AC-02).
///
/// The splash screen is only visible for a short minimum time, so the
/// test does not race against it: a clean launch must reach the main
/// screen without a dead end (AC-02), and the application name is then
/// asserted in the app-info block of the settings tab (FR-05).
final class AppLaunchTests: XCTestCase {
    /// The shared UI test application instance.
    var application: XCUIApplication!

    /// Sets up the application instance for each test.
    override func setUpWithError() throws {
        continueAfterFailure = false
        application = UITestSupport.launchIntoMainScreen()
    }

    /// The app launch reaches the main screen and shows the application
    /// name in the app-info block of the settings tab (FR-01, FR-05).
    func testAppLaunchShowsApplicationName() {
        application.buttons[UITestSupport.settingsTabLabel].tap()
        var remainingAttempts = 10
        while !UITestSupport.applicationNameRow(in: application).firstMatch.exists
            && remainingAttempts > 0 {
            application.swipeUp()
            Thread.sleep(forTimeInterval: 0.4)
            remainingAttempts -= 1
        }
        XCTAssertTrue(
            UITestSupport.applicationNameRow(in: application).firstMatch.exists,
            "the app-info block must show the application name"
        )
    }

    /// The home-screen icon carries the full spaced application name
    /// („Digitale Barrierefreiheit") in its accessibility label — the
    /// label must never degrade to the product name without the space
    /// (user feedback 24.11.2026; the iOS 26.5 simulator renders
    /// truncated home-screen labels without word spaces, which is why
    /// this test asserts on the untruncated accessibility label).
    func testHomeScreenIconUsesTheSpacedApplicationName() {
        application.terminate()
        let springBoard = XCUIApplication(bundleIdentifier: "com.apple.springboard")
        let icon = springBoard.descendants(matching: .any).matching(
            NSPredicate(format: "label == %@", "Digitale Barrierefreiheit")
        ).firstMatch
        XCTAssertTrue(
            icon.waitForExistence(timeout: 10),
            "the home-screen icon must carry the spaced application name"
        )
    }
}