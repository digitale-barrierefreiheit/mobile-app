import XCTest

/// Looks for the blue of links, as people see it on the screen (AGENTS.md
/// §4.1).
///
/// No element tells a test which color its words have, so this takes a
/// picture.
enum LinkColor {
    /// How much more blue than red there has to be in a dot, on a scale
    /// from 0 to 255.
    ///
    /// In the design system, links have a difference of at least 70 and
    /// texts one of 4 at most.
    private static let leastDifference = 50

    /// The number of bytes for one dot: red, green, blue and one that is
    /// not needed.
    private static let bytesPerDot = 4

    /// Whether some part of an element has the blue of links.
    ///
    /// - Parameter element: The element on the screen.
    static func isVisible(in element: XCUIElement) -> Bool {
        guard
            let picture = element.screenshot().image.cgImage,
            let colorSpace = CGColorSpace(name: CGColorSpace.sRGB),
            let drawing = CGContext(
                data: nil,
                width: picture.width,
                height: picture.height,
                bitsPerComponent: 8,
                bytesPerRow: picture.width * bytesPerDot,
                space: colorSpace,
                bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
            )
        else {
            return false
        }
        drawing.draw(picture, in: CGRect(x: 0, y: 0, width: picture.width, height: picture.height))
        guard let bytes = drawing.data?.assumingMemoryBound(to: UInt8.self) else {
            return false
        }
        let end = drawing.bytesPerRow * picture.height
        return stride(from: 0, to: end, by: bytesPerDot).contains { red in
            Int(bytes[red + 2]) - Int(bytes[red]) > leastDifference
        }
    }
}
