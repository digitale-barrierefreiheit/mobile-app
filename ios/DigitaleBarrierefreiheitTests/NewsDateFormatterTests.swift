import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the German news date formatting (FR-04).
@Suite
struct NewsDateFormatterTests {
    /// An ISO date is formatted as a German date.
    @Test
    func shouldFormatAnIsoDateAsAGermanDate() {
        #expect(NewsDateFormatter.format("2025-06-28") == "28. Juni 2025")
    }

    /// An ISO date of the current news content is formatted correctly.
    @Test
    func shouldFormatTheNewsContentDates() {
        #expect(NewsDateFormatter.format("2026-11-21") == "21. November 2026")
        #expect(NewsDateFormatter.format("2025-07-23") == "23. Juli 2025")
    }

    /// Malformed dates return an empty string instead of failing
    /// (AC-04).
    @Test
    func shouldReturnAnEmptyStringForMalformedDates() {
        #expect(NewsDateFormatter.format("not-a-date") == "")
        #expect(NewsDateFormatter.format("") == "")
    }
}