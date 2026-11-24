import Foundation
import DigitaleBarrierefreiheit

/// Fixed sample news items for unit tests.
///
/// The samples cover the fields the screens use (FR-04, D-21); the ISO
/// dates are chosen so the newest-first order is unambiguous.
enum SampleNewsArticle {
    /// A sample article with an original link.
    static let linked = NewsArticle(
        identifier: "sample-linked",
        title: "Beispiel: Barrierefreiheit im Alltag",
        publishedAt: "2026-11-21",
        body: "Der vollständige Beispieltext der Nachricht.",
        originalArticleUrl: "https://www.digitale-barrierefreiheit.org/"
    )

    /// A sample article without an original link.
    static let unlinked = NewsArticle(
        identifier: "sample-unlinked",
        title: "Beispiel: Ohne Originalartikel",
        publishedAt: "2026-11-18",
        body: "Der vollständige Beispieltext der Nachricht ohne Link.",
        originalArticleUrl: nil
    )

    /// The sample articles, newest first.
    static let newestFirst = [linked, unlinked]
}