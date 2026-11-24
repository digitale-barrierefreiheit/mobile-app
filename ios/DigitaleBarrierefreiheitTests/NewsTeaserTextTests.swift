import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the list-row teaser (FR-04, D-21).
///
/// The teaser shortens the feed body for the list; the detail always
/// shows the full body.
@Suite
struct NewsTeaserTextTests {
    /// A body shorter than the limit stays unchanged (FR-04).
    @Test
    func shouldKeepShortBodiesUnchanged() {
        #expect(NewsTeaserText.teaser(for: "Kurzer Text.") == "Kurzer Text.")
    }

    /// A body longer than the limit ends at a word boundary with the
    /// marker and never exceeds the limit (FR-04).
    @Test
    func shouldCutLongBodiesAtAWordBoundary() {
        let longBody = Array(repeating: "Wort", count: 100).joined(separator: " ")
        let teaser = NewsTeaserText.teaser(for: longBody)
        #expect(teaser.hasSuffix(" …"))
        #expect(teaser.count <= 200)
        #expect(!teaser.hasSuffix(" "))
    }

    /// Surrounding whitespace is trimmed from the teaser (FR-04).
    @Test
    func shouldTrimWhitespaceFromTheTeaser() {
        #expect(NewsTeaserText.teaser(for: "  Kurzer Text.  ") == "Kurzer Text.")
    }
}