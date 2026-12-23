import Foundation

/// How long the UI tests wait for something that has to appear (AGENTS.md
/// §9.3).
extension TimeInterval {
    /// Long enough for a busy computer.
    ///
    /// A test goes on as soon as it sees what it waits for, so it only
    /// takes longer when it fails.
    static let patience: TimeInterval = 30
}
