import Testing
import UIKit

/// Specifications for the logo that the system shows while the app starts
/// (FR-01).
@MainActor
@Suite("StartPicture")
struct StartPictureTests {
    /// The width of the narrowest iPhone with iOS 18 in points.
    private let narrowestPhone: CGFloat = 375

    /// The system shows the picture in its own size and cuts off what does
    /// not fit on the screen.
    @Test
    func shouldFitOnEveryPhone() throws {
        let picture = try #require(UIImage(named: "LaunchLogo"))
        #expect(picture.size.width <= narrowestPhone)
        #expect(picture.size.height <= narrowestPhone)
    }
}
