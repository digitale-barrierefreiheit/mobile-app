/// Waits for states that appear after some asynchronous steps.
///
/// It counts how often it has looked instead of watching the clock. On a
/// busy computer the code under test needs longer, but every look takes
/// longer as well, because both share the main actor. So a test only fails
/// when the state really does not appear, and it never waits forever.
@MainActor
enum StateWaiting {
    /// How often a test looks before it gives up. On an idle computer this
    /// takes about five seconds.
    static let usualNumberOfLooks = 1_000

    /// The pause between two looks, in which the code under test goes on.
    private static let pauseBetweenLooks = Duration.milliseconds(5)

    /// Looks again and again until a state has appeared.
    ///
    /// - Parameters:
    ///   - numberOfLooks: How often it looks before it gives up.
    ///   - hasAppeared: Whether the state has appeared.
    /// - Returns: False when the state has not appeared in all these looks.
    static func waitUntil(
        numberOfLooks: Int = usualNumberOfLooks,
        _ hasAppeared: () -> Bool
    ) async -> Bool {
        for _ in 0..<numberOfLooks {
            guard !hasAppeared() else {
                return true
            }
            try? await Task.sleep(for: pauseBetweenLooks)
        }
        return hasAppeared()
    }
}
