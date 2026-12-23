import Foundation

/// How strong the colors of the app are (AGENTS.md §4.2).
///
/// ``normal`` shows the usual colors, or the stronger ones if the person
/// has asked the device for more contrast. ``highContrast`` always shows
/// the stronger colors, with more lines around elements.
public enum VisualStyle: String, CaseIterable, Codable, Sendable {
    /// The contrast that is set on the device.
    case normal
    /// The stronger colors, whatever is set on the device.
    case highContrast
}
