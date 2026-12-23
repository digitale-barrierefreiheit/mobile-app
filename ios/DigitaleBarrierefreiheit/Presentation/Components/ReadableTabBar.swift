import DbfUI
import SwiftUI
import UIKit

/// Shows the tabs that are not open in a color that everybody can read
/// (AGENTS.md §4.1).
///
/// Before iOS 26, the system shows them in a pale gray with a contrast of
/// only 2.9:1, and SwiftUI offers no way to change it. This view stands
/// inside of a tab, shows nothing itself and colors the bar around it.
private struct ReadableTabBar: UIViewControllerRepresentable {
    /// Creates what finds the bar.
    func makeUIViewController(context: Context) -> TabBarPainter {
        TabBarPainter()
    }

    /// Hands on the color of the current look, also after the person has
    /// chosen another one.
    func updateUIViewController(_ painter: TabBarPainter, context: Context) {
        painter.color = UIColor(DbfColorRole.textMuted.resolve(in: context.environment))
    }
}

/// Colors the tab bar in which it stands.
final class TabBarPainter: UIViewController {
    /// The color of the tabs that are not open.
    var color: UIColor? {
        didSet {
            colorTabBar()
        }
    }

    /// Colors the bar before people see it.
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        colorTabBar()
    }

    /// Gives the color to the bar, if there is one yet.
    private func colorTabBar() {
        tabBarController?.tabBar.unselectedItemTintColor = color
    }
}

/// The names of the tabs (AGENTS.md §4.1).
extension View {
    /// Keeps the tabs that are not open readable while this tab is.
    ///
    /// Since iOS 26, the system does that itself and fits the color to what
    /// lies behind the bar.
    func readableTabBar() -> some View {
        background {
            if #unavailable(iOS 26) {
                ReadableTabBar()
            }
        }
    }
}
