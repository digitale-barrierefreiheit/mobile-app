import XCTest

/// Pictures for people who judge the look of the app (AGENTS.md §9.3).
extension XCTestCase {
    /// Keeps a picture of the screen in the results of the tests, as soon as
    /// nothing moves any more.
    ///
    /// That way, everybody can see how the app looks on the oldest and on
    /// the newest iOS, also without a Mac.
    ///
    /// - Parameter name: What the picture shows.
    func keepPicture(of name: String) {
        let picture = XCTAttachment(screenshot: RestingScreen.picture())
        picture.name = name
        picture.lifetime = .keepAlways
        add(picture)
    }
}
