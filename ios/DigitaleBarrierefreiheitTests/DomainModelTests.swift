import Testing
import DigitaleBarrierefreiheit

/// Specification for the appearance settings model (FR-02, FR-05).
@Suite("AppearanceSettings")
struct AppearanceSettingsTests {
    /// Default settings preselect system defaults and the normal style.
    @Test
    func defaultSettingsPreselectSystemDefaults() {
        let appearanceSettings = AppearanceSettings.defaultValue
        #expect(appearanceSettings.colorSchemeMode == .systemDefault)
        #expect(appearanceSettings.textSizeLevel == .systemDefault)
        #expect(appearanceSettings.visualStyle == .normal)
    }

    /// Settings can be changed to dark mode and high contrast.
    @Test
    func settingsCanChangeToDarkModeAndHighContrast() {
        let appearanceSettings = AppearanceSettings(
            colorSchemeMode: .dark,
            textSizeLevel: .extraExtraLarge,
            visualStyle: .highContrast
        )
        #expect(appearanceSettings.colorSchemeMode == .dark)
        #expect(appearanceSettings.textSizeLevel == .extraExtraLarge)
        #expect(appearanceSettings.visualStyle == .highContrast)
    }

    /// Equal values produce equal settings instances.
    @Test
    func equalValuesProduceEqualInstances() {
        let first = AppearanceSettings(colorSchemeMode: .light)
        let second = AppearanceSettings(colorSchemeMode: .light)
        #expect(first == second)
        #expect(first != AppearanceSettings(colorSchemeMode: .dark))
    }
}

/// Specification for the text size level ordering (FR-02, AGENTS.md §4.3).
@Suite("TextSizeLevel")
struct TextSizeLevelTests {
    /// Text size levels are declared in ascending order.
    @Test
    func textSizeLevelsAreInAscendingOrder() {
        let levels = TextSizeLevel.allCases
        #expect(levels[0] == .systemDefault)
        #expect(levels[1] == .small)
        #expect(levels[2] == .normal)
        #expect(levels[3] == .large)
        #expect(levels[4] == .extraLarge)
        #expect(levels[5] == .extraExtraLarge)
    }
}

/// Specification for the news article model (FR-04).
@Suite("NewsArticle")
struct NewsArticleTests {
    /// A newer article is ordered before an older one in the news list.
    @Test
    func newerArticleIsOrderedBeforeOlderOne() {
        let olderArticle = sampleArticle(publishedAt: "2025-06-28")
        let newerArticle = sampleArticle(publishedAt: "2026-11-18")
        #expect(newerArticle.isNewerThan(olderArticle))
        #expect(!olderArticle.isNewerThan(newerArticle))
    }

    /// Articles with identical publication date are not newer than each
    /// other.
    @Test
    func identicalDatesAreNotNewer() {
        let firstArticle = sampleArticle(publishedAt: "2026-11-18")
        let secondArticle = sampleArticle(publishedAt: "2026-11-18")
        #expect(!firstArticle.isNewerThan(secondArticle))
        #expect(!secondArticle.isNewerThan(firstArticle))
    }

    /// Creates a sample article with the given publication date.
    private func sampleArticle(publishedAt: String) -> NewsArticle {
        NewsArticle(
            identifier: "sample-article",
            title: "Beispiel-Titel",
            publishedAt: publishedAt,
            body: "Beispiel-Text.",
            originalArticleUrl: "https://beispiel.org/nachricht"
        )
    }
}