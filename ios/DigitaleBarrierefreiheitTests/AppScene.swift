import Testing
import UIKit

/// The part of the screen in which the system shows the app while the tests
/// run.
@MainActor
enum AppScene {
    /// Finds the scene as soon as the system has opened it.
    ///
    /// - Throws: An error if the system does not open any.
    static func find() async throws -> UIWindowScene {
        _ = await StateWaiting.waitUntil { current != nil }
        return try #require(current)
    }

    /// The scene; nil before the system has opened it.
    private static var current: UIWindowScene? {
        UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
    }
}
