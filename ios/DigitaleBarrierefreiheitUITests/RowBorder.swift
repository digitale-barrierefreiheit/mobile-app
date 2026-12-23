import XCTest

/// Looks for the border around a row, as people see it on the screen
/// (FR-07, AGENTS.md §4.2).
///
/// No element tells a test what it looks like, so this takes a picture.
enum RowBorder {
    /// How much a line has to differ from the surface of the row, on a
    /// scale from 0 to 255.
    ///
    /// The border reaches from one side to the other, which makes a
    /// difference of at least 155. Words leave most of a line empty, so they
    /// come to 73 at most.
    private static let leastDifference: CGFloat = 110

    /// How often a test looks for the border before it gives up.
    private static let numberOfLooks = 10

    /// The pause between two looks, in which the app goes on.
    private static let pauseBetweenLooks: TimeInterval = 0.5

    /// Waits until a row has a border.
    ///
    /// - Parameter row: The row on the screen.
    /// - Returns: Whether the border appeared in time.
    static func waitUntilVisible(around row: XCUIElement) -> Bool {
        for _ in 0..<numberOfLooks {
            guard !isVisible(around: row) else {
                return true
            }
            Thread.sleep(forTimeInterval: pauseBetweenLooks)
        }
        return false
    }

    /// Whether a row has a border at this moment.
    ///
    /// - Parameter row: The row on the screen.
    static func isVisible(around row: XCUIElement) -> Bool {
        let brightness = brightnessOfLines(in: row.screenshot().image)
        guard let brightest = brightness.max(), let darkest = brightness.min() else {
            return false
        }
        return brightest - darkest > leastDifference
    }

    /// How bright every line of a picture is on average, from 0 for black
    /// to 255 for white.
    ///
    /// - Parameter image: The picture of a part of the screen.
    /// - Returns: The brightness of the lines from top to bottom, or nothing
    ///   if the picture cannot be read.
    private static func brightnessOfLines(in image: UIImage) -> [CGFloat] {
        guard
            let picture = image.cgImage,
            let drawing = CGContext(
                data: nil,
                width: picture.width,
                height: picture.height,
                bitsPerComponent: 8,
                bytesPerRow: picture.width,
                space: CGColorSpaceCreateDeviceGray(),
                bitmapInfo: CGImageAlphaInfo.none.rawValue
            )
        else {
            return []
        }
        drawing.draw(picture, in: CGRect(x: 0, y: 0, width: picture.width, height: picture.height))
        guard let pixels = drawing.data?.assumingMemoryBound(to: UInt8.self) else {
            return []
        }
        return (0..<picture.height).map { line in
            let start = pixels + line * drawing.bytesPerRow
            let sum = UnsafeBufferPointer(start: start, count: picture.width).reduce(0) { $0 + Int($1) }
            return CGFloat(sum) / CGFloat(picture.width)
        }
    }
}
