import Testing

/// A one-shot gate that holds something asynchronous in flight until the
/// test opens it, so in-flight states can be observed deterministically
/// (FR-03, FR-04).
///
/// Opening the gate before anybody waits at it is safe: everybody is then
/// let through immediately. A gate that nobody opens in time reports this
/// and opens by itself, so a mistake makes one test fail instead of
/// keeping the whole test run waiting.
final class LoadGate: Sendable {
    /// The longest time for which somebody waits at the gate.
    ///
    /// It is longer than the time that the tests give a state to appear,
    /// so their more precise message comes first.
    private static let longestWaitingTime = Duration.seconds(10)

    /// Ends when the gate opens.
    private let closedTime: AsyncStream<Void>

    /// Ends the time in which the gate is closed.
    private let opening: AsyncStream<Void>.Continuation

    /// Creates a closed gate.
    init() {
        (closedTime, opening) = AsyncStream.makeStream()
    }

    /// Keeps the caller waiting until the gate is open.
    func waitForOpening() async {
        let timeLimit = Task {
            try await Task.sleep(for: Self.longestWaitingTime)
            Issue.record("Nobody has opened the gate.")
            open()
        }
        for await _ in closedTime {}
        timeLimit.cancel()
    }

    /// Lets everybody through; calling it twice is harmless.
    func open() {
        opening.finish()
    }
}
