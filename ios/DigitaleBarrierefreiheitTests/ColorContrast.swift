import SwiftUI

/// The contrast between two colors as WCAG 2.2 defines it (AGENTS.md §4.1).
enum ColorContrast {
    /// The light that WCAG adds to every color, because no screen is really
    /// dark.
    private static let strayLight = 0.05

    /// How much the red, green and blue light of a color adds to its
    /// brightness.
    private static let brightness = (red: 0.2126, green: 0.7152, blue: 0.0722)

    /// The contrast ratio between two colors.
    ///
    /// - Returns: A number from 1 for the same color to 21 for black and
    ///   white.
    static func ratio(between color: Color.Resolved, and otherColor: Color.Resolved) -> Double {
        let luminances = [luminance(of: color), luminance(of: otherColor)].sorted()
        return (luminances[1] + strayLight) / (luminances[0] + strayLight)
    }

    /// How bright a color is, from 0 for black to 1 for white.
    private static func luminance(of color: Color.Resolved) -> Double {
        brightness.red * Double(color.linearRed)
            + brightness.green * Double(color.linearGreen)
            + brightness.blue * Double(color.linearBlue)
    }
}
