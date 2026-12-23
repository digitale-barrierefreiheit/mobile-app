import SwiftUI
import Testing

/// Specification for the contrast calculation, which the contrast gate
/// relies on (AGENTS.md §4.1).
@Suite("ColorContrast")
struct ColorContrastTests {
    /// Black and white have the strongest contrast that there is.
    @Test
    func shouldBeTwentyOneBetweenBlackAndWhite() {
        #expect(abs(contrast(of: .black, and: .white) - 21) < 0.01)
    }

    /// A color has no contrast with itself.
    @Test
    func shouldBeOneForTheSameColor() {
        #expect(abs(contrast(of: .white, and: .white) - 1) < 0.01)
    }

    /// It does not matter which of the colors is the text.
    @Test
    func shouldNotDependOnTheOrder() {
        #expect(contrast(of: .black, and: .white) == contrast(of: .white, and: .black))
    }

    /// The contrast ratio between two colors.
    private func contrast(of color: Color, and otherColor: Color) -> Double {
        let surroundings = EnvironmentValues()
        return ColorContrast.ratio(
            between: color.resolve(in: surroundings),
            and: otherColor.resolve(in: surroundings)
        )
    }
}
