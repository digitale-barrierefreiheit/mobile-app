import SwiftUI

/// The size of the areas that people tap (AGENTS.md §4.4, §7.4).
enum TapTarget {
    /// The least height of every control.
    ///
    /// The audience of this app needs generous tap areas, so the default
    /// is 56 pt instead of the 44 pt minimum of iOS.
    static let minimumHeight: CGFloat = 56
}
