import Foundation

/// Design variant of the app (AGENTS.md §4.2).
///
/// ``normal`` keeps the standard visual language (shadows, accents).
/// ``highContrast`` switches to a flat variant without shadows, gradients
/// or other effects, using the strongest token pairs.
public enum VisualStyle: String, CaseIterable, Codable, Sendable {
    /// Standard visual language with accents and effects.
    case normal
    /// Flat variant without effects, strongest contrast.
    case highContrast
}
