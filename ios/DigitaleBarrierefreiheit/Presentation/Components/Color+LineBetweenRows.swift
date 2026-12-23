import DbfUI
import SwiftUI
import UIKit

/// Colors that the system draws for the app (AGENTS.md §4.1).
extension Color {
    /// The color of the lines between the rows of a list, which is the role
    /// `border` of the design system.
    ///
    /// SwiftUI hands the color of a line to the system only once and leaves
    /// it there when the person chooses another look. The line therefore
    /// gets a color that looks up the appearance of its window itself.
    static let lineBetweenRows = Color(uiColor: UIColor { traits in
        let isDark = traits.userInterfaceStyle == .dark
        guard traits.accessibilityContrast == .high else {
            return UIColor(isDark ? DbfTokens.DarkRoles.border : DbfTokens.LightRoles.border)
        }
        return UIColor(
            isDark ? DbfTokens.DarkRolesMoreContrast.border : DbfTokens.LightRolesMoreContrast.border
        )
    })
}
