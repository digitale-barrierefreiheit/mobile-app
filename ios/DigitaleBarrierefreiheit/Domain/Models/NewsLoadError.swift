import Foundation

/// A failure while loading the news content from the feed (FR-04, D-21).
///
/// The error is explicit and typed (AGENTS.md §8); the presentation maps
/// both outcomes onto the same user-visible state (error text plus
/// retry action), because the user's action is the same in both cases.
public enum NewsLoadError: Error, Equatable, Sendable {
    /// The feed could not be reached (network failure, timeout or
    /// unexpected HTTP status).
    case feedUnreachable

    /// The feed was reached, but its content could not be evaluated
    /// (unreadable bytes, invalid document or no usable items).
    case invalidFeedContent
}