import SwiftUI
import UIKit

/// A picture of a window, for tests that have to see what people see.
@MainActor
struct ScreenPicture {
    /// The number of bytes for one dot: red, green, blue and one that is
    /// not needed.
    private static let bytesPerDot = 4

    /// How many dots the picture looks at in every row of dots.
    private static let numberOfLooksPerRow = 16

    /// How many of these dots have to have the color. Without this, the
    /// blurred edges of a few letters would be enough, because they have
    /// many colors.
    private static let leastNumberOfHits = 4

    /// How much a color may differ, on a scale from 0 to 255, because the
    /// system rounds it.
    private static let tolerance = 2

    /// The colors of all dots, row by row.
    private let bytes: [UInt8]

    /// The number of bytes for one row of dots.
    private let bytesPerRow: Int

    /// Takes a picture.
    ///
    /// - Parameter window: The window, which has to be visible.
    init?(of window: UIWindow) {
        let format = UIGraphicsImageRendererFormat()
        format.preferredRange = .standard
        format.scale = window.traitCollection.displayScale
        let image = UIGraphicsImageRenderer(size: window.bounds.size, format: format).image { _ in
            window.drawHierarchy(in: window.bounds, afterScreenUpdates: true)
        }
        guard
            let picture = image.cgImage,
            let colorSpace = CGColorSpace(name: CGColorSpace.sRGB),
            let drawing = CGContext(
                data: nil,
                width: picture.width,
                height: picture.height,
                bitsPerComponent: 8,
                bytesPerRow: picture.width * Self.bytesPerDot,
                space: colorSpace,
                bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
            )
        else {
            return nil
        }
        drawing.draw(picture, in: CGRect(x: 0, y: 0, width: picture.width, height: picture.height))
        guard let start = drawing.data?.assumingMemoryBound(to: UInt8.self) else {
            return nil
        }
        bytesPerRow = drawing.bytesPerRow
        bytes = Array(UnsafeBufferPointer(start: start, count: bytesPerRow * picture.height))
    }

    /// Whether a line or a surface in the picture has a color.
    ///
    /// - Parameter color: The color.
    func hasLineOrSurface(in color: Color.Resolved) -> Bool {
        let wanted = [color.red, color.green, color.blue].map { Int(($0 * 255).rounded()) }
        let dotsPerRow = bytesPerRow / Self.bytesPerDot
        let step = dotsPerRow / Self.numberOfLooksPerRow * Self.bytesPerDot
        return stride(from: 0, to: bytes.count, by: bytesPerRow).contains { row in
            let looks = stride(from: row, to: row + bytesPerRow, by: step)
            return looks.count { hasColor(wanted, at: $0) } >= Self.leastNumberOfHits
        }
    }

    /// Whether a dot has a color.
    ///
    /// - Parameters:
    ///   - wanted: The red, green and blue of the color, from 0 to 255.
    ///   - dot: The place of the first byte of the dot.
    private func hasColor(_ wanted: [Int], at dot: Int) -> Bool {
        wanted.indices.allSatisfy { abs(Int(bytes[dot + $0]) - wanted[$0]) <= Self.tolerance }
    }
}
