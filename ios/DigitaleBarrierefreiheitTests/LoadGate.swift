import Testing

/// A one-shot gate that holds something asynchronous in flight until the
/// test opens it, so in-flight states can be observed deterministically
/// (FR-03, FR-04).
///
/// Opening the gate before anybody waits at it is safe: everybody is then
/// let through immediately. Whoever waits at a gate that nobody opens
/// reports this and goes on, so a mistake makes one test fail instead of
/// keeping the whole test run waiting.
@MainActor
final class LoadGate {
    /// How often somebody at the gate looks before giving up.
    ///
    /// It is more often than the tests look for a state, so their more
    /// precise message comes first.
    private static let numberOfLooks = 2 * StateWaiting.usualNumberOfLooks

    /// Whether the gate lets everybody through.
    private var isOpen = false

    /// Keeps the caller waiting until the gate is open.
    func waitForOpening() async {
        let hasOpened = await StateWaiting.waitUntil(numberOfLooks: Self.numberOfLooks) { isOpen }
        #expect(hasOpened, "Nobody has opened the gate.")
    }

    /// Lets everybody through; calling it twice is harmless.
    func open() {
        isOpen = true
    }
}
