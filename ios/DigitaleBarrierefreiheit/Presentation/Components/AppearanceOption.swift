import SwiftUI

/// One selectable appearance option (FR-02, FR-05).
///
/// Carries the localized text keys and the value that represents the
/// choice; the value type is generic so the same option drives the
/// color scheme, text size and visual style lists.
public struct AppearanceOption<Option: Hashable>: Identifiable, Equatable {
    /// Stable identifier of the option (used for list identity).
    public let identifier: String

    /// The stable identity used by `Identifiable` (aliases `identifier`).
    public var id: String { identifier }

    /// The localized option title key.
    public let titleKey: String

    /// The localized option description key, or nil without one.
    public let descriptionKey: String?

    /// The appearance value the option represents.
    public let value: Option

    /// Creates an option.
    ///
    /// - Parameters:
    ///   - identifier: Stable identifier of the option.
    ///   - titleKey: Localized option title key.
    ///   - descriptionKey: Localized description key, or nil.
    ///   - value: Appearance value the option represents.
    public init(
        identifier: String,
        titleKey: String,
        descriptionKey: String?,
        value: Option
    ) {
        self.identifier = identifier
        self.titleKey = titleKey
        self.descriptionKey = descriptionKey
        self.value = value
    }
}