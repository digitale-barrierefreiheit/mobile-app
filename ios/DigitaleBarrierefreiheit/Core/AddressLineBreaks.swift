import Foundation

/// The places at which a web or mail address may continue on the next line
/// (AGENTS.md §7.2, D-48).
///
/// An address must never get a hyphen at the end of a line, because it
/// would then be a different address. With very large text, iOS would
/// therefore tear its words apart anywhere.
public enum AddressLineBreaks {
    /// An invisible character without width, after which a line may end.
    private static let zeroWidthSpace = "\u{200B}"

    /// The places between the parts of an address: after „@“, „/“ and „-“
    /// and before a dot, each time only when a word follows.
    private static let placesBetweenParts = "(?<=[@/-])(?=\\p{L})|(?=\\.\\p{L})"

    /// Returns [text] with permission to break the addresses in it between
    /// their parts.
    ///
    /// - Parameter text: A text that contains an address.
    public static func allow(in text: String) -> String {
        text.replacingOccurrences(
            of: placesBetweenParts,
            with: zeroWidthSpace,
            options: .regularExpression
        )
    }
}
