import Foundation

/// Computes WCAG 2.x relative luminance and contrast ratios.
///
/// Pure arithmetic without platform UI dependencies so the contrast
/// specification (AGENTS.md §4.1 contrast gate) runs as a fast unit test.
public enum ContrastRatioCalculator {
    /// Threshold below which the sRGB channel is in the linear segment.
    private static let sRGBLinearThreshold = 0.03928

    /// The WCAG relative luminance of a color given as 0–255 channels.
    ///
    /// - Parameters:
    ///   - red: 0–255 red channel value.
    ///   - green: 0–255 green channel value.
    ///   - blue: 0–255 blue channel value.
    public static func relativeLuminance(
        red: Double,
        green: Double,
        blue: Double
    ) -> Double {
        let linearRed = linearize(red / 255.0)
        let linearGreen = linearize(green / 255.0)
        let linearBlue = linearize(blue / 255.0)
        return 0.2126 * linearRed + 0.7152 * linearGreen + 0.0722 * linearBlue
    }

    /// The WCAG contrast ratio between two colors given as 0–255 channels.
    ///
    /// The result is between 1 (identical colors) and 21 (black on white).
    public static func contrastRatio(
        foreground: BrandColorToken,
        background: BrandColorToken
    ) -> Double {
        let foregroundLuminance = relativeLuminance(
            red: foreground.red,
            green: foreground.green,
            blue: foreground.blue
        )
        let backgroundLuminance = relativeLuminance(
            red: background.red,
            green: background.green,
            blue: background.blue
        )
        let lighterLuminance = max(foregroundLuminance, backgroundLuminance)
        let darkerLuminance = min(foregroundLuminance, backgroundLuminance)
        return (lighterLuminance + 0.05) / (darkerLuminance + 0.05)
    }

    /// Converts a single sRGB channel (0–1) to its linearized value.
    ///
    /// - Parameter channel: sRGB channel value between 0 and 1.
    private static func linearize(_ channel: Double) -> Double {
        if channel <= sRGBLinearThreshold {
            return channel / 12.92
        }
        return pow((channel + 0.055) / 1.055, 2.4)
    }
}
