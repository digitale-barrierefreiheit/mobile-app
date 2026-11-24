import SwiftUI

/// Default minimum tap target of this app (AGENTS.md §4.4).
private let appearanceOptionMinimumTargetHeight: CGFloat = 56

/// The border width of the high-contrast variant (AGENTS.md §4.2).
private let highContrastBorderWidth: CGFloat = 2

/// A list of mutually exclusive appearance options (FR-02, FR-05).
///
/// Each row is a real selection control: the selection state is conveyed
/// by the filled icon plus the accessibility value, never by color alone
/// (AGENTS.md §7.5). The list is generic in the option value type so the
/// same component serves the color scheme, text size and visual style
/// lists of onboarding and settings.
public struct AppearanceOptionList<Option: Hashable>: View {
    /// The options to show.
    public let options: [AppearanceOption<Option>]

    /// The value currently selected.
    public let selection: Option

    /// Reports a selection to the caller (FR-02, FR-05).
    public let onSelect: (Option) -> Void

    /// Creates the option list.
    ///
    /// - Parameters:
    ///   - options: The options to show.
    ///   - selection: The value currently selected.
    ///   - onSelect: Callback for selections.
    public init(options: [AppearanceOption<Option>], selection: Option, onSelect: @escaping (Option) -> Void) {
        self.options = options
        self.selection = selection
        self.onSelect = onSelect
    }

    public var body: some View {
        VStack(spacing: 8) {
            ForEach(options) { option in
                AppearanceOptionRow(
                    option: option,
                    isSelected: option.value == selection,
                    onSelect: onSelect
                )
            }
        }
    }
}

/// A single selectable option row with icon, title and optional
/// description (FR-02, FR-05).
private struct AppearanceOptionRow<Option: Hashable>: View {
    /// The option to show.
    let option: AppearanceOption<Option>

    /// Whether this option is the current selection.
    let isSelected: Bool

    /// Reports the selection to the caller.
    let onSelect: (Option) -> Void

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The body of the row.
    var body: some View {
        Button {
            onSelect(option.value)
        } label: {
            HStack(spacing: 12) {
                Image(systemName: isSelected ? "checkmark.circle.fill" : "circle")
                    .imageScale(.large)
                    .foregroundStyle(brandTheme.onSurface.asColor)
                VStack(alignment: .leading, spacing: 2) {
                    Text(LocalizedStringKey(option.titleKey))
                    if let descriptionKey = option.descriptionKey {
                        Text(LocalizedStringKey(descriptionKey))
                            .font(.subheadline)
                            .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
                    }
                }
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, minHeight: appearanceOptionMinimumTargetHeight)
            .padding(.horizontal, 16)
            .overlay(highContrastRowBorder)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityLabel(Text(rowAccessibilityLabel))
        .accessibilityAddTraits(isSelected ? AccessibilityTraits.isSelected : AccessibilityTraits())
    }

    /// The visible border of the high-contrast variant, so the
    /// selection rows never rely on color alone (AGENTS.md §4.2, §7.5).
    @ViewBuilder
    private var highContrastRowBorder: some View {
        if brandTheme.isHighContrast {
            Rectangle()
                .stroke(brandTheme.onSurface.asColor, lineWidth: highContrastBorderWidth)
        }
    }

    /// The row label with the selection state, mirroring the Android
    /// semantics: title, optional description and „ausgewählt“ when
    /// selected (FR-02, FR-05, AGENTS.md §7.5).
    private var rowAccessibilityLabel: String {
        var label = String(localized: String.LocalizationValue(option.titleKey))
        if let descriptionKey = option.descriptionKey {
            label += ", " + String(localized: String.LocalizationValue(descriptionKey))
        }
        if isSelected {
            label += ", " + String(localized: "option_selected")
        }
        return label
    }
}