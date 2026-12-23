import SwiftUI

/// Maps the user's [TextSizeLevel] to the platform text scaling
/// (FR-02, FR-07, AGENTS.md §4.3).
///
/// iOS uses semantic Dynamic Type text styles instead of a font scale
/// factor (AGENTS.md §6.2). The levels therefore count in the steps of
/// ``DynamicTypeSize``, and always on top of the size of the device: a
/// person who has set very large text there never gets smaller text
/// because of a choice like „Groß“ (D-44).
public enum TextSizeConfiguration {
    /// The Dynamic Type size of the whole app.
    ///
    /// - Parameters:
    ///   - textSizeLevel: What the person has chosen in the app.
    ///   - deviceSize: The size that the device asks for.
    /// - Returns: The size that lies as many steps away from [deviceSize]
    ///   as the level says, at most the largest or smallest one that iOS
    ///   has.
    public static func dynamicTypeSize(
        for textSizeLevel: TextSizeLevel,
        deviceSize: DynamicTypeSize
    ) -> DynamicTypeSize {
        let sizes = DynamicTypeSize.allCases
        guard let devicePosition = sizes.firstIndex(of: deviceSize) else {
            return deviceSize
        }
        let wantedPosition = devicePosition + steps(for: textSizeLevel)
        return sizes[min(max(wantedPosition, sizes.startIndex), sizes.endIndex - 1)]
    }

    /// How many steps larger the text is than the device asks for.
    ///
    /// - Parameter textSizeLevel: What the person has chosen in the app.
    public static func steps(for textSizeLevel: TextSizeLevel) -> Int {
        switch textSizeLevel {
        case .small:
            return -1
        case .systemDefault, .normal:
            return 0
        case .large:
            return 1
        case .extraLarge:
            return 2
        case .extraExtraLarge:
            return 3
        }
    }
}
