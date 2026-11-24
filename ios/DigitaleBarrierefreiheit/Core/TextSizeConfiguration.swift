import SwiftUI

/// Maps the user's [TextSizeLevel] to the platform text scaling
/// (FR-02, AGENTS.md §4.3).
///
/// iOS uses semantic Dynamic Type text styles instead of a font scale
/// factor (AGENTS.md §6.2); the mapping therefore yields a
/// ``DynamicTypeSize`` per level.
public enum TextSizeConfiguration {
    /// The Dynamic Type size for [textSizeLevel].
    ///
    /// ``TextSizeLevel/systemDefault`` yields `nil`, meaning the device's
    /// Dynamic Type size is used unchanged.
    public static func dynamicTypeSize(
        for textSizeLevel: TextSizeLevel
    ) -> DynamicTypeSize? {
        switch textSizeLevel {
        case .systemDefault:
            return nil
        case .small:
            return .small
        case .normal:
            return .medium
        case .large:
            return .large
        case .extraLarge:
            return .xLarge
        case .extraExtraLarge:
            return .xxLarge
        }
    }
}
