import SwiftUI

/// A mail address or phone number that the person can press instead of
/// having to copy it by hand (FR-05, D-51).
///
/// The underline shows without color that the row can be pressed
/// (AGENTS.md §7.5).
struct ContactRow: View {
    /// The kind of contact, for example „E-Mail“.
    let labelKey: LocalizedStringKey

    /// The address or number as people read it, already localized.
    let value: String

    /// The address or number in the form that other apps understand.
    let address: String

    /// What happens when the person presses the row.
    let hintKey: LocalizedStringKey

    /// What the person can do when the device has no suitable app, already
    /// localized.
    let failureMessage: String

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    var body: some View {
        ExternalAddressLink(address: address, hintKey: hintKey, failureMessage: failureMessage) {
            VStack(alignment: .leading, spacing: 4) {
                Text(labelKey)
                    .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
                AddressText(value)
                    .underline()
                    .foregroundStyle(brandTheme.accent.asColor)
            }
        }
    }
}
