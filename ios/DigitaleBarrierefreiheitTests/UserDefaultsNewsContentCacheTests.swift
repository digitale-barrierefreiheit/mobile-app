import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the UserDefaults feed content cache (FR-04, D-24).
///
/// Runs against a throwaway user defaults suite, so the standard suite
/// of the test runner stays untouched.
@Suite
struct UserDefaultsNewsContentCacheTests {
    /// The cache under test and its throwaway defaults.
    private var cache: (cache: UserDefaultsNewsContentCache, defaults: UserDefaults) {
        let suiteName = "UserDefaultsNewsContentCacheTests.\(UUID().uuidString)"
        return (
            cache: UserDefaultsNewsContentCache(userDefaults: UserDefaults(suiteName: suiteName)!),
            defaults: UserDefaults(suiteName: suiteName)!
        )
    }

    /// The first read returns nil (D-24).
    @Test
    func shouldReturnNilWithoutCachedContent() {
        let cache = self.cache
        #expect(cache.cache.loadCachedFeedContent() == nil)
    }

    /// Cached feed content survives a reload (FR-04, D-24).
    @Test
    func shouldReturnTheCachedFeedContentAfterASave() {
        let cache = self.cache
        cache.cache.saveCachedFeedContent("<rss>cached</rss>")
        #expect(cache.cache.loadCachedFeedContent() == "<rss>cached</rss>")
    }

    /// A later save replaces the previous cache entry (FR-04, D-24).
    @Test
    func shouldReplaceThePreviousCacheEntry() {
        let cache = self.cache
        cache.cache.saveCachedFeedContent("<rss>old</rss>")
        cache.cache.saveCachedFeedContent("<rss>new</rss>")
        #expect(cache.cache.loadCachedFeedContent() == "<rss>new</rss>")
    }
}
