import Foundation

/// Content seam for the news section (FR-04, AGENTS.md §5.1).
///
/// The presentation layer receives this interface and never learns which
/// implementation is active; Release 1 is backed by the association's RSS
/// feed (D-21).
public protocol NewsRepository: Sendable {
    /// Loads all available news items, newest first, and says whether they
    /// are only the last known state (D-24).
    ///
    /// - Throws: ``NewsLoadError`` when the content cannot be loaded.
    func loadNewsContent() async throws -> NewsContent
}
