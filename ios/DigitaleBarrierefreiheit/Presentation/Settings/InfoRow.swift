import DbfUI
import SwiftUI

/// One pair of a label and its value in the app-info block (FR-05).
///
/// VoiceOver reads both together. The value moves below the label when
/// they do not fit side by side (AGENTS.md §7.2).
struct InfoRow: View {
    /// The localized label, for example „Version“.
    let labelKey: LocalizedStringKey

    /// The value, already localized.
    let value: String

    var body: some View {
        ViewThatFits(in: .horizontal) {
            HStack {
                label
                Spacer()
                Text(value)
            }
            VStack(alignment: .leading, spacing: 4) {
                label
                Text(value)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }

    /// The label in the color of secondary text.
    private var label: some View {
        Text(labelKey)
            .foregroundStyle(.dbf(.textMuted))
    }
}
