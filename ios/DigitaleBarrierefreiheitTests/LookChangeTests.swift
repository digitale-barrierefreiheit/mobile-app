import DbfUI
import SwiftUI
import Testing
import UIKit
@testable import DigitaleBarrierefreiheit

/// Specification for a look that the person changes while the app is open
/// (FR-02, FR-05, AC-05, AGENTS.md §4.1).
///
/// The system draws the lines between rows and the surface of buttons. A
/// view can know the new colors while these still have the old ones, so the
/// tests look at pictures.
@MainActor
@Suite("LookChange")
struct LookChangeTests {
    /// How often a test looks for the colors before it gives up.
    private static let numberOfLooks = 40

    /// The size of the window in points.
    private static let windowSize = CGSize(width: 320, height: 480)

    /// Rows and buttons have the colors of the chosen look, also when they
    /// were already visible in another one.
    @Test(arguments: AppLook.everyChoice, AppLook.everyChoice)
    func shouldShowTheColorsOfTheLook(
        settings: AppearanceSettings,
        afterStartingWith firstSettings: AppearanceSettings
    ) async throws {
        let screen = UIHostingController(rootView: SampleRows().appearanceTheme(firstSettings))
        let window = UIWindow(windowScene: try await AppScene.find())
        window.frame = CGRect(origin: .zero, size: Self.windowSize)
        window.rootViewController = screen
        window.isHidden = false
        _ = try await colorsMissing(in: window, for: firstSettings)
        screen.rootView = SampleRows().appearanceTheme(settings)
        let missingColors = try await colorsMissing(in: window, for: settings)
        window.isHidden = true
        #expect(missingColors.isEmpty)
    }

    /// Looks for the colors of the lines and of the button until all of
    /// them have been there.
    ///
    /// - Parameters:
    ///   - window: The window.
    ///   - settings: The look that the window should have.
    /// - Returns: The colors that never appear.
    /// - Throws: An error if the colors of the look cannot be found out.
    private func colorsMissing(
        in window: UIWindow,
        for settings: AppearanceSettings
    ) async throws -> [DbfColorRole] {
        let surroundings = try await AppLook(for: settings).surroundings
        var missingColors = [DbfColorRole.border, .action]
        _ = await StateWaiting.waitUntil(numberOfLooks: Self.numberOfLooks) {
            let picture = ScreenPicture(of: window)
            missingColors.removeAll { role in
                let color = role.resolve(in: surroundings).resolve(in: surroundings)
                return picture?.hasLineOrSurface(in: color) == true
            }
            return missingColors.isEmpty
        }
        return missingColors
    }
}

/// Some rows with lines between them and a button, as on the screens of the
/// app.
private struct SampleRows: View {
    var body: some View {
        List {
            Group {
                Section {
                    Text(verbatim: "1")
                    Text(verbatim: "2")
                    BrandButton(titleKey: "news_list_retry") {}
                }
            }
            .raisedRows()
        }
        .screenSurface()
    }
}
