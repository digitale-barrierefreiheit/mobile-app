import DbfUI
import SwiftUI

/// A filled button for the main action of a screen (AGENTS.md §4.4).
///
/// Every prominent action of the app uses this button, so the size of the
/// target, the colors and the shape are decided in one place.
struct BrandButton: View {
    /// The least width of a button that is only as wide as its label.
    ///
    /// Without it, a short word like „Weiter“ would leave the button
    /// narrow and tall, which reads as a circle instead of a button.
    private static let minimumWidth: CGFloat = 120

    /// The radius of the corners, which does not grow with the button.
    ///
    /// The ends of a system button become rounder the higher it gets. With
    /// very large text, they would then cut off the first letters of a
    /// label with several lines (AGENTS.md §7.2, D-48).
    private static let cornerRadius = TapTarget.minimumHeight / 2

    /// The localized label.
    let titleKey: LocalizedStringKey

    /// Whether the button is as wide as the screen instead of its label.
    var fillsWidth = false

    /// What happens when the person presses the button.
    let action: @MainActor () -> Void

    /// Everything that decides which color a role of the design system has.
    @Environment(\.self) private var surroundings

    var body: some View {
        Button(action: action) {
            Text(titleKey)
                .dbfTextStyle(.button)
                .foregroundStyle(.dbf(.onAction))
                .multilineTextAlignment(.center)
                .frame(
                    minWidth: Self.minimumWidth,
                    maxWidth: fillsWidth ? CGFloat.infinity : nil,
                    minHeight: TapTarget.minimumHeight
                )
        }
        .buttonStyle(.borderedProminent)
        .buttonBorderShape(.roundedRectangle(radius: Self.cornerRadius))
        .tint(DbfColorRole.action.resolve(in: surroundings))
    }
}
