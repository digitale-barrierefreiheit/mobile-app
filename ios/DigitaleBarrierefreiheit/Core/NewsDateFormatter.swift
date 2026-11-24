import Foundation

/// German date formatting for news items (FR-04).
///
/// The news content carries ISO-8601 dates (yyyy-MM-dd); the screens
/// show them as plain German dates ("28. Juni 2025") in simple language
/// (AGENTS.md §2.3).
public enum NewsDateFormatter {
    /// ISO-8601 pattern of the stored news dates.
    private static let isoDatePattern = "yyyy-MM-dd"

    /// German date pattern used for display.
    private static let germanDatePattern = "d. MMMM yyyy"

    /// The German locale of all user-facing text.
    private static let germanLocale = Locale(identifier: "de_DE")

    /// Formats an ISO date as a German date, e.g. "28. Juni 2025".
    ///
    /// Returns an empty string for malformed dates instead of failing,
    /// so the screens never break on unexpected content (AC-04).
    ///
    /// - Parameter isoDate: Date in yyyy-MM-dd format.
    /// - Returns: The German date, or an empty string.
    public static func format(_ isoDate: String) -> String {
        guard let inputDate = dateFormatter(with: isoDatePattern).date(from: isoDate) else {
            return ""
        }
        return dateFormatter(with: germanDatePattern).string(from: inputDate)
    }

    /// A date formatter configured for the German locale and [pattern].
    private static func dateFormatter(with pattern: String) -> DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = germanLocale
        formatter.dateFormat = pattern
        return formatter
    }
}