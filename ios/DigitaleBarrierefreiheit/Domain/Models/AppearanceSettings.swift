import Foundation

/// The user's appearance preferences (FR-02, FR-05).
///
/// An immutable value; changes are always made by creating a new
/// instance. ``defaultValue`` is the preselection used by onboarding
/// (AGENTS.md §3, FR-02).
public struct AppearanceSettings: Equatable, Codable, Sendable {
    /// The color scheme mode the user selected.
    public var colorSchemeMode: ColorSchemeMode
    /// The text size level the user selected.
    public var textSizeLevel: TextSizeLevel
    /// The visual style the user selected.
    public var visualStyle: VisualStyle

    /// Creates settings with explicit choices for all three aspects.
    ///
    /// - Parameters:
    ///   - colorSchemeMode: Light, dark or system default.
    ///   - textSizeLevel: System default or one of the explicit sizes.
    ///   - visualStyle: Normal or high contrast.
    public init(
        colorSchemeMode: ColorSchemeMode = .systemDefault,
        textSizeLevel: TextSizeLevel = .systemDefault,
        visualStyle: VisualStyle = .normal
    ) {
        self.colorSchemeMode = colorSchemeMode
        self.textSizeLevel = textSizeLevel
        self.visualStyle = visualStyle
    }

    /// Appearance preferences before the user has made any choice.
    public static let defaultValue = AppearanceSettings()
}
