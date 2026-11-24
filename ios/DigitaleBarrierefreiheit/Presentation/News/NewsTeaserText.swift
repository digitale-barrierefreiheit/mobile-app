import Foundation

/// Shortens a news body for the list row (FR-04, D-21).
///
/// The feed carries the full body per item; the list shows a shortened
/// form (teaser) that ends at a word boundary, so rows stay comparable
/// in length. The detail screen always shows the full body.
public enum NewsTeaserText {
    /// The maximum number of characters a teaser may use.
    private static let maximumTeaserLength = 200

    /// The marker appended when the teaser is cut.
    private static let truncationMarker = " …"

    /// The teaser of a news body (FR-04).
    ///
    /// - Parameter body: The full German body text.
    /// - Returns: The body, or the shortened form with a trailing marker
    ///   when it is longer than the limit.
    public static func teaser(for body: String) -> String {
        let trimmedBody = body.trimmingCharacters(in: .whitespacesAndNewlines)
        guard trimmedBody.count > maximumTeaserLength else {
            return trimmedBody
        }
        let markerLength = truncationMarker.count
        var cutPosition = trimmedBody.index(
            trimmedBody.startIndex,
            offsetBy: maximumTeaserLength - markerLength
        )
        while cutPosition > trimmedBody.startIndex,
              !trimmedBody[cutPosition].isWhitespace
        {
            cutPosition = trimmedBody.index(before: cutPosition)
        }
        guard cutPosition > trimmedBody.startIndex else {
            return String(trimmedBody.prefix(maximumTeaserLength - markerLength)) + truncationMarker
        }
        let teaserText = String(
            trimmedBody[trimmedBody.startIndex..<cutPosition]
        ).trimmingCharacters(in: .whitespaces)
        return teaserText + truncationMarker
    }
}