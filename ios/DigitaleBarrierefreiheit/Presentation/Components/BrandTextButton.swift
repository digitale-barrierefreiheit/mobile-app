import DbfUI
import SwiftUI

/// A button without a background for actions beside the main one, such as
/// „Überspringen“, with the app's default touch target (AGENTS.md §4.4).
struct BrandTextButton: View {
    /// The localized label.
    let titleKey: LocalizedStringKey

    /// What happens when the person presses the button.
    let action: @MainActor () -> Void

    var body: some View {
        Button(action: action) {
            Text(titleKey)
                .dbfTextStyle(.button)
                .foregroundStyle(.dbf(.link))
                .frame(minHeight: TapTarget.minimumHeight)
                .contentShape(Rectangle())
        }
    }
}
