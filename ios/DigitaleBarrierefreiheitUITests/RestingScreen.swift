import XCTest

/// The screen as soon as nothing on it moves any more.
///
/// The system shows a row paler for a moment after a tap. A picture of this
/// moment would look like a flaw of the app.
enum RestingScreen {
    /// How often a test compares two pictures before it gives up.
    private static let mostComparisons = 10

    /// The pause between two pictures, in which the app goes on.
    private static let pauseBetweenPictures: TimeInterval = 0.5

    /// Takes pictures of the screen until two in a row are the same.
    ///
    /// - Returns: The last picture, even if something still moves.
    static func picture() -> XCUIScreenshot {
        var lastPicture = XCUIScreen.main.screenshot()
        for _ in 0..<mostComparisons {
            Thread.sleep(forTimeInterval: pauseBetweenPictures)
            let picture = XCUIScreen.main.screenshot()
            guard picture.pngRepresentation != lastPicture.pngRepresentation else {
                return picture
            }
            lastPicture = picture
        }
        return lastPicture
    }
}
