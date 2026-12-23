import SwiftUI

/// A message about what is happening, which VoiceOver reads as one element
/// (FR-07, AGENTS.md §7.5).
///
/// The view that knows about the change also announces it with
/// ``VoiceOver``, because a list creates its rows again and again while
/// the person scrolls.
struct StatusMessage: View {
    /// What to say, already localized.
    let message: String

    /// Whether a progress ring stands beside the message.
    var isInProgress = false

    var body: some View {
        HStack(spacing: 12) {
            if isInProgress {
                ProgressView()
                    .accessibilityHidden(true)
            }
            AddressText(message)
                .font(.body)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }
}
