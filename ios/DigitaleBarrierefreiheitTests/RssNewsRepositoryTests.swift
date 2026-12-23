import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the RSS repository (FR-04, D-21).
///
/// The network call is injected, so the tests stay hermetic (no network
/// access in CI). The feed address and the failure mapping are
/// verified.
@Suite
struct RssNewsRepositoryTests {
    /// The feed document with one valid item.
    private let rssDocument = """
    <?xml version="1.0" encoding="UTF-8"?>
    <rss version="2.0"><channel>
    <item>
      <title>Testnachricht</title>
      <guid isPermaLink="false">01TEST</guid>
      <description>Text.</description>
      <pubDate>Mon, 23 Nov 2026 00:00:00 GMT</pubDate>
    </item>
    </channel></rss>
    """

    /// The default feed address is the association feed (D-21).
    @Test
    func shouldUseTheAssociationFeedAddressByDefault() {
        #expect(
            RssNewsRepository.associationFeedAddress
                == "https://news.api.digitale-barrierefreiheit.org/rss"
        )
    }

    /// A successful download delivers the parsed articles (FR-04).
    @Test
    func shouldDeliverParsedArticlesForASuccessfulDownload() async throws {
        let feedDocument = self.rssDocument
        let repository = RssNewsRepository(feedAddress: "https://beispiel.org/rss") { _ in
            feedDocument.data(using: .utf8)!
        }
        let newsContent = try await repository.loadNewsContent()
        #expect(newsContent.articles.map(\.identifier) == ["01TEST"])
        #expect(newsContent.isLastKnownState == false)
    }

    /// An unreachable feed throws the typed network error (FR-04, §8).
    @Test
    func shouldThrowFeedUnreachableWhenTheFeedCannotBeReached() async {
        let repository = RssNewsRepository(feedAddress: "https://beispiel.org/rss") { _ in
            throw NewsLoadError.feedUnreachable
        }
        do {
            _ = try await repository.loadNewsContent()
            Issue.record("The repository must throw for an unreachable feed.")
        } catch let error as NewsLoadError {
            #expect(error == .feedUnreachable)
        } catch {
            Issue.record("Only the typed NewsLoadError may escape: \(error)")
        }
    }

    /// An empty feed throws the typed content error, so the screen
    /// offers a retry instead of a silently empty list (FR-04).
    @Test
    func shouldThrowInvalidFeedContentForAnEmptyFeed() async {
        let emptyFeed = """
        <?xml version="1.0" encoding="UTF-8"?>
        <rss version="2.0"><channel><title>Leer</title></channel></rss>
        """
        let repository = RssNewsRepository(feedAddress: "https://beispiel.org/rss") { _ in
            emptyFeed.data(using: .utf8)!
        }
        do {
            _ = try await repository.loadNewsContent()
            Issue.record("The repository must throw for an empty feed.")
        } catch let error as NewsLoadError {
            #expect(error == .invalidFeedContent)
        } catch {
            Issue.record("Only the typed NewsLoadError may escape: \(error)")
        }
    }

    /// Unreadable bytes throw the typed content error (FR-04, §8).
    @Test
    func shouldThrowInvalidFeedContentForUnreadableBytes() async {
        let repository = RssNewsRepository(feedAddress: "https://beispiel.org/rss") { _ in
            Data([0xFF, 0xFE, 0x00, 0x01])
        }
        do {
            _ = try await repository.loadNewsContent()
            Issue.record("The repository must throw for unreadable bytes.")
        } catch let error as NewsLoadError {
            #expect(error == .invalidFeedContent)
        } catch {
            Issue.record("Only the typed NewsLoadError may escape: \(error)")
        }
    }

    /// A healthy feed document is stored in the cache, so the next
    /// offline start has content to show (FR-04, D-24).
    @Test
    func shouldStoreTheUsableFeedDocumentInTheCache() async throws {
        let feedDocument = self.rssDocument
        let contentCache = FakeNewsContentCache()
        let repository = RssNewsRepository(
            feedAddress: "https://beispiel.org/rss",
            newsContentCache: contentCache
        ) { _ in
            feedDocument.data(using: .utf8)!
        }
        _ = try await repository.loadNewsContent()
        #expect(contentCache.storedFeedContent == feedDocument)
        #expect(contentCache.saveCount == 1)
    }

    /// An unreachable feed falls back to the cached document and says so,
    /// so the list keeps working offline (FR-04, D-24).
    @Test
    func shouldFallBackToTheCacheWhenTheFeedCannotBeReached() async throws {
        let contentCache = FakeNewsContentCache()
        contentCache.storedFeedContent = rssDocument
        let repository = RssNewsRepository(
            feedAddress: "https://beispiel.org/rss",
            newsContentCache: contentCache
        ) { _ in
            throw NewsLoadError.feedUnreachable
        }
        let newsContent = try await repository.loadNewsContent()
        #expect(newsContent.articles.map(\.identifier) == ["01TEST"])
        #expect(newsContent.isLastKnownState)
    }

    /// An empty fresh feed falls back to the cached document and says so,
    /// so a broken feed update never blanks the list (FR-04, D-24).
    @Test
    func shouldFallBackToTheCacheForAnEmptyFreshFeed() async throws {
        let emptyFeed = """
        <?xml version="1.0" encoding="UTF-8"?>
        <rss version="2.0"><channel><title>Leer</title></channel></rss>
        """
        let contentCache = FakeNewsContentCache()
        contentCache.storedFeedContent = rssDocument
        let repository = RssNewsRepository(
            feedAddress: "https://beispiel.org/rss",
            newsContentCache: contentCache
        ) { _ in
            emptyFeed.data(using: .utf8)!
        }
        let newsContent = try await repository.loadNewsContent()
        #expect(newsContent.articles.map(\.identifier) == ["01TEST"])
        #expect(newsContent.isLastKnownState)
        #expect(contentCache.saveCount == 0)
    }

    /// An unreachable feed without cache still throws the typed
    /// network error (FR-04, D-24).
    @Test
    func shouldThrowFeedUnreachableWithoutCache() async {
        let contentCache = FakeNewsContentCache()
        let repository = RssNewsRepository(
            feedAddress: "https://beispiel.org/rss",
            newsContentCache: contentCache
        ) { _ in
            throw NewsLoadError.feedUnreachable
        }
        do {
            _ = try await repository.loadNewsContent()
            Issue.record("The repository must throw for an unreachable feed.")
        } catch let error as NewsLoadError {
            #expect(error == .feedUnreachable)
        } catch {
            Issue.record("Only the typed NewsLoadError may escape: \(error)")
        }
    }

    /// A cached document without usable items is no news either, so the
    /// failure of the download counts (FR-04, D-24).
    @Test
    func shouldThrowTheDownloadErrorWhenTheCacheIsUnusable() async {
        let contentCache = FakeNewsContentCache()
        contentCache.storedFeedContent = "Kein Feed"
        let repository = RssNewsRepository(
            feedAddress: "https://beispiel.org/rss",
            newsContentCache: contentCache
        ) { _ in
            throw URLError(.notConnectedToInternet)
        }
        await #expect(throws: NewsLoadError.feedUnreachable) {
            try await repository.loadNewsContent()
        }
    }

    /// The feed download uses a bounded timeout, so a broken
    /// connection never leaves the user on the loading state
    /// indefinitely (FR-04, AGENTS.md §7.8).
    @Test
    func shouldBoundTheFeedDownloadWithATimeout() {
        #expect(RssNewsRepository.feedRequestTimeout == 15)
    }
}
