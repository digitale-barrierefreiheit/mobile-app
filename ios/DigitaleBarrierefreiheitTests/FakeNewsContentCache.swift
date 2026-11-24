import Foundation
import DigitaleBarrierefreiheit

/// In-memory fake of `NewsContentCache` for unit tests.
///
/// Stores the cached feed document and records the save calls so the
/// offline fallback of the news repository can be verified without
/// touching the device (FR-04, D-24).
final class FakeNewsContentCache: NewsContentCache, @unchecked Sendable {
    /// The cached feed content, or nil when nothing was cached.
    var storedFeedContent: String?

    /// The number of `saveCachedFeedContent` calls.
    private(set) var saveCount = 0

    /// The cached feed content, or nil when nothing was cached.
    func loadCachedFeedContent() -> String? {
        storedFeedContent
    }

    /// Stores [feedContent] as the new cached feed content.
    func saveCachedFeedContent(_ feedContent: String) {
        saveCount += 1
        storedFeedContent = feedContent
    }
}
