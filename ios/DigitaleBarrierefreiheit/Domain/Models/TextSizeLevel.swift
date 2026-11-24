import Foundation

/// User-facing text size option (AGENTS.md §4.3).
///
/// ``systemDefault`` leaves the device Dynamic Type setting untouched; the
/// remaining levels select an app-level content size category on top of
/// it. Declared in ascending size order.
public enum TextSizeLevel: String, CaseIterable, Codable, Sendable {
    /// Follow the device Dynamic Type setting.
    case systemDefault
    /// Smallest explicit size (Klein).
    case small
    /// Normal size.
    case normal
    /// Large size (Groß).
    case large
    /// Extra large size (Sehr groß).
    case extraLarge
    /// Extra extra large size (Extra groß).
    case extraExtraLarge
}
