import Foundation

/// UserDefaults-backed implementation of `NewsContentCache`
/// (FR-04, D-24).
///
/// Stores the raw XML of the last usable feed document locally; the
/// news list falls back to it when the feed cannot be reached.
/// Nothing leaves the device (AGENTS.md §10).
public final class UserDefaultsNewsContentCache:
    NewsContentCache, @unchecked Sendable {
    /// The user defaults instance the cache reads and writes.
    private let userDefaults: UserDefaults

    /// Cached feed content storage key.
    private let feedContentKey = "news_feed_content"

    /// The launch argument that requests a persisted state reset.
    private let persistedStateResetLaunchArgument = "--reset-persisted-state"

    /// Creates the cache on top of [userDefaults].
    ///
    /// - Parameter userDefaults: The user defaults to read and write;
    ///   defaults to the standard app suite.
    public init(userDefaults: UserDefaults = .standard) {
        self.userDefaults = userDefaults
    }

    /// Removes the cached feed content when the launch argument is set
    /// (FR-02, AC-02a).
    ///
    /// The argument is only settable by the UI test runner through
    /// `launchArguments`, so no user interaction can trigger the
    /// reset; it exists so the UI flow tests start from a
    /// deterministic first-launch state.
    public func resetPersistedStateIfRequested() {
        guard CommandLine.arguments.contains(persistedStateResetLaunchArgument) else {
            return
        }
        userDefaults.removeObject(forKey: feedContentKey)
    }

    /// The cached feed content, or nil when nothing was cached.
    public func loadCachedFeedContent() -> String? {
        userDefaults.string(forKey: feedContentKey)
    }

    /// Stores [feedContent] as the new cached feed content.
    public func saveCachedFeedContent(_ feedContent: String) {
        userDefaults.set(feedContent, forKey: feedContentKey)
    }
}
