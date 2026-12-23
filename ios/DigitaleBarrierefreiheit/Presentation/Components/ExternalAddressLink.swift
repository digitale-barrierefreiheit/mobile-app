import SwiftUI

/// A link that opens an address in another app and says when that did not
/// work (FR-04, FR-05, D-02, AGENTS.md §8).
///
/// The `Link` of SwiftUI stays silent when the device has no app for an
/// address, for example for a phone number on an iPad. Here the message
/// appears in the place of the link and pushes it down. The person thus
/// sees it wherever the link stands, also at the lower edge of the screen,
/// and VoiceOver speaks it at once.
struct ExternalAddressLink<LinkLabel: View>: View {
    /// The website, mail address or phone number in the form that other
    /// apps understand.
    private let address: String

    /// What happens when the person opens the link; nil when the label
    /// says it already.
    private let hintKey: LocalizedStringKey?

    /// What went wrong and what the person can do instead.
    private let failureMessage: String

    /// What the person sees and presses.
    private let label: LinkLabel

    /// Whether the device could not open the address the last time.
    @State private var hasOpeningFailed = false

    /// Opens addresses in the browser and in other apps.
    @Environment(\.openURL) private var openUrl

    /// Creates the link.
    ///
    /// - Parameters:
    ///   - address: The website, mail address or phone number in the form
    ///     that other apps understand.
    ///   - hintKey: What happens when the person opens the link; nil when
    ///     the label says it already.
    ///   - failureMessage: What went wrong and what the person can do
    ///     instead, already localized.
    ///   - label: What the person sees and presses.
    init(
        address: String,
        hintKey: LocalizedStringKey? = nil,
        failureMessage: String,
        @ViewBuilder label: () -> LinkLabel
    ) {
        self.address = address
        self.hintKey = hintKey
        self.failureMessage = failureMessage
        self.label = label()
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            if hasOpeningFailed {
                StatusMessage(message: failureMessage)
            }
            Button(action: openAddress) {
                label
                    .frame(
                        maxWidth: .infinity,
                        minHeight: TapTarget.minimumHeight,
                        alignment: .leading
                    )
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityHint(hint)
            .accessibilityAddTraits(.isLink)
            .accessibilityRemoveTraits(.isButton)
        }
    }

    /// What VoiceOver says after the label.
    private var hint: Text {
        guard let hintKey else {
            return Text(verbatim: "")
        }
        return Text(hintKey)
    }

    /// Opens the address and watches whether that works.
    private func openAddress() {
        guard let url = URL(string: address) else {
            showOutcome(isOpened: false)
            return
        }
        openUrl(url) { isAccepted in
            showOutcome(isOpened: isAccepted)
        }
    }

    /// Shows and says when the address could not be opened.
    ///
    /// - Parameter isOpened: Whether the device has an app for the address.
    private func showOutcome(isOpened: Bool) {
        hasOpeningFailed = !isOpened
        guard hasOpeningFailed else {
            return
        }
        VoiceOver.speakAtOnce(failureMessage)
    }
}
