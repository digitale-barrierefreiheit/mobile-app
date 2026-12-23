import SwiftUI

/// The rows of mutually exclusive appearance options (FR-02, FR-05).
///
/// The filled symbol shows the selection, never color alone, and VoiceOver
/// receives it as the state of the option (AGENTS.md §7.5). The list is
/// generic in the option value type so the same component serves the color
/// scheme, text size and visual style lists of onboarding and settings.
///
/// The surrounding view arranges the rows. Each row has the value of its
/// option as its `id`, so that the screen can scroll to it.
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
    public init(
        options: [AppearanceOption<Option>],
        selection: Option,
        onSelect: @escaping (Option) -> Void
    ) {
        self.options = options
        self.selection = selection
        self.onSelect = onSelect
    }

    public var body: some View {
        ForEach(options) { option in
            AppearanceOptionRow(
                option: option,
                isSelected: option.value == selection
            ) {
                select(option)
            }
            .id(option.value)
        }
    }

    /// Passes the choice on and lets VoiceOver confirm it (FR-07, AC-05).
    private func select(_ option: AppearanceOption<Option>) {
        onSelect(option.value)
        let title = String(localized: String.LocalizationValue(option.titleKey))
        VoiceOver.speakNext(String(format: String(localized: "option_chosen"), title))
    }
}

/// A single selectable option row with symbol, title and optional
/// description (FR-02, FR-05).
private struct AppearanceOptionRow<Option: Hashable>: View {
    /// The option to show.
    let option: AppearanceOption<Option>

    /// Whether this option is the current selection.
    let isSelected: Bool

    /// Reports the selection to the caller.
    let onSelect: @MainActor () -> Void

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// The text size of the app.
    @Environment(\.dynamicTypeSize) private var textSize

    var body: some View {
        Button(action: onSelect) {
            symbolAndWords {
                selectionSymbol
                words
            }
            .padding(.vertical, 8)
            .frame(maxWidth: .infinity, minHeight: TapTarget.minimumHeight, alignment: .leading)
            .padding(.horizontal, 16)
            .highContrastBorder()
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityLabel(Text(spokenLabel))
        .accessibilityInputLabels([LocalizedStringKey(option.titleKey)])
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }

    /// The arrangement of the symbol and the words: side by side, or one
    /// below the other with very large text, so that the words keep the
    /// whole width (AC-02b).
    private var symbolAndWords: AnyLayout {
        textSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: 4))
            : AnyLayout(HStackLayout(spacing: 12))
    }

    /// The circle, which is filled and ticked for the selected option.
    private var selectionSymbol: some View {
        Image(systemName: isSelected ? "checkmark.circle.fill" : "circle")
            .imageScale(.large)
            .foregroundStyle(brandTheme.onSurface.asColor)
            .accessibilityHidden(true)
    }

    /// The title of the option and, where it has one, its description.
    private var words: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(LocalizedStringKey(option.titleKey))
            if let descriptionKey = option.descriptionKey {
                Text(LocalizedStringKey(descriptionKey))
                    .font(.subheadline)
                    .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
            }
        }
    }

    /// The title and the description; VoiceOver adds itself whether the
    /// option is selected (AGENTS.md §7.5).
    private var spokenLabel: String {
        [option.titleKey, option.descriptionKey]
            .compactMap { $0 }
            .map { String(localized: String.LocalizationValue($0)) }
            .joined(separator: ", ")
    }
}
