import Testing
import DigitaleBarrierefreiheit

/// Specification of the places at which an address may continue on the
/// next line (FR-07, AGENTS.md §7.2, D-48).
@Suite
struct AddressLineBreaksTests {
    /// The invisible character after which a line may end.
    private let lineEnd = "\u{200B}"

    /// A mail address may break between its parts, never inside a word.
    @Test
    func shouldAllowLineBreaksBetweenThePartsOfAMailAddress() {
        #expect(
            AddressLineBreaks.allow(in: "verein@digitale-barrierefreiheit.org")
                == "verein@\(lineEnd)digitale-\(lineEnd)barrierefreiheit\(lineEnd).org"
        )
    }

    /// The parts of a path may stand on lines of their own.
    @Test
    func shouldAllowLineBreaksInAPath() {
        #expect(
            AddressLineBreaks.allow(in: "beispiel.org/files/antrag.pdf")
                == "beispiel\(lineEnd).org/\(lineEnd)files/\(lineEnd)antrag\(lineEnd).pdf"
        )
    }

    /// Everything that is not an address stays as it is, also the phone
    /// number, which nobody may read in two pieces.
    @Test
    func shouldLeaveOtherTextsAsTheyAre() {
        for text in ["0911 477 94 24-0", "Das ist ein Satz. Hier ist noch einer.", ""] {
            #expect(AddressLineBreaks.allow(in: text) == text)
        }
    }
}
