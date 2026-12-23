import XCTest

/// UI specification of the onboarding color-scheme live theme (FR-02, D-22).
///
/// Pins the window-scheme behavior: an explicit „Hell“/„Dunkel“ choice
/// forces the whole UI, and the „Systemstandard“ choice hands the UI
/// back to the device setting — the system default mode must never
/// keep showing a previously forced scheme (FR-02, FR-07).
final class OnboardingColorSchemeUITests: XCTestCase {
    /// The application instance under test.
    private var application: XCUIApplication!

    /// Resets the persisted state before each test (FR-02, AC-02a).
    override func setUpWithError() throws {
        continueAfterFailure = false
        application = UITestSupport.makeApplicationWithCleanState()
    }

    /// Selecting an explicit scheme and then the system default again
    /// returns the UI to the device setting (FR-02, FR-07).
    func testSystemDefaultReturnsTheUiToTheDeviceSetting() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        XCTAssertTrue(
            UITestSupport.stepTitle("Farbschema", number: 1, in: application)
                .waitForExistence(timeout: .patience)
        )

        let deviceIsDark =
            UIScreen.main.traitCollection.userInterfaceStyle == .dark
        let explicitChoice = deviceIsDark ? "Hell" : "Dunkel"
        tapColorSchemeOption(explicitChoice)
        keepPicture(of: "Einrichtung, \(explicitChoice)")
        let forcedBrightness = screenAverageBrightness()

        tapColorSchemeOption("Systemstandard")
        let deviceBrightness = screenAverageBrightness()

        if deviceIsDark {
            XCTAssertLessThan(
                deviceBrightness,
                forcedBrightness - brightnessDifference,
                "the UI still shows the forced light scheme instead of the dark device setting"
            )
        } else {
            XCTAssertGreaterThan(
                deviceBrightness,
                forcedBrightness + brightnessDifference,
                "the UI still shows the forced dark scheme instead of the light device setting"
            )
        }
    }

    /// The step navigation keeps a normal elliptic „Weiter“/„Fertig“
    /// button: with two buttons in one row the primary action must not
    /// stretch over the whole screen, but it must not shrink to a
    /// narrow circle either (AGENTS.md §4.4, user feedback 24.11.2026).
    func testStepNavigationButtonStaysCompact() {
        application.launch()
        XCTAssertTrue(
            application.staticTexts[UITestSupport.onboardingTitle].waitForExistence(timeout: .patience)
        )
        let nextButton = application.buttons["Weiter"]
        XCTAssertTrue(nextButton.waitForExistence(timeout: .patience))
        let screenWidth = UIScreen.main.bounds.width
        XCTAssertLessThan(
            nextButton.frame.width,
            screenWidth / 2,
            "the next button stretches over the whole row instead of sizing to its content"
        )
        XCTAssertGreaterThan(
            nextButton.frame.width,
            minimumButtonWidth,
            "the next button is too narrow and reads as a circle instead of a normal button"
        )
    }

    /// The width below which the step navigation button reads as a
    /// circle instead of a normal elliptic button (screen-relative
    /// margin included).
    private var minimumButtonWidth: CGFloat {
        100
    }

    /// Taps the color-scheme option row whose title starts with
    /// [optionTitle] (FR-02).
    private func tapColorSchemeOption(_ optionTitle: String) {
        let predicate = NSPredicate(format: "label BEGINSWITH %@", optionTitle)
        let option = application.buttons.matching(predicate).firstMatch
        XCTAssertTrue(option.waitForExistence(timeout: .patience))
        option.tap()
        Thread.sleep(forTimeInterval: 0.3)
    }

    /// The average brightness (0…255) of the current screen; the
    /// dominant surface of the onboarding is the themed surface, so
    /// the value follows the effective color scheme. The screenshot
    /// request can time out under CI load, so the capture is retried
    /// a bounded number of times before giving up (FR-02).
    private func screenAverageBrightness() -> CGFloat {
        var remainingAttempts = screenshotAttempts
        while remainingAttempts > 0 {
            remainingAttempts -= 1
            if let cgImage = XCUIScreen.main.screenshot().image.cgImage {
                return averageBrightness(of: cgImage)
            }
            Thread.sleep(forTimeInterval: 1)
        }
        return -1
    }

    /// The number of screenshot captures attempted before the
    /// brightness measurement gives up (FR-02).
    private var screenshotAttempts: Int {
        3
    }

    /// The average brightness (0…255) of a captured screen image; the
    /// image is scaled to a single pixel, whose color is the average
    /// of the whole screen.
    private func averageBrightness(of cgImage: CGImage) -> CGFloat {
        guard
            let colorSpace = CGColorSpace(name: CGColorSpace.sRGB),
            let context = CGContext(
                data: nil,
                width: 1,
                height: 1,
                bitsPerComponent: 8,
                bytesPerRow: 4,
                space: colorSpace,
                bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
            )
        else {
            return -1
        }
        context.draw(cgImage, in: CGRect(x: 0, y: 0, width: 1, height: 1))
        guard let pixel = context.data?.assumingMemoryBound(to: UInt8.self) else {
            return -1
        }
        return (CGFloat(pixel[0]) + CGFloat(pixel[1]) + CGFloat(pixel[2])) / 3
    }

    /// The brightness difference (0…255 scale) a theme switch must
    /// produce between the explicit choice and the device setting.
    private var brightnessDifference: CGFloat {
        40
    }
}
