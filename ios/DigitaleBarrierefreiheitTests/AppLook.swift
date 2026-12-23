import SwiftUI
import Testing
import UIKit
@testable import DigitaleBarrierefreiheit

/// How the app looks with some appearance settings (FR-05, AGENTS.md §4.2,
/// §4.3).
///
/// Stronger colors and larger text reach the screens through their window
/// (D-58). A look can therefore only be read in a real window.
@MainActor
struct AppLook {
    /// Light and dark, each with the usual colors and with more contrast.
    nonisolated static let everyChoice = [ColorSchemeMode.light, .dark].flatMap { colorSchemeMode in
        VisualStyle.allCases.map { visualStyle in
            AppearanceSettings(colorSchemeMode: colorSchemeMode, visualStyle: visualStyle)
        }
    }

    /// What every view of a screen knows about its surroundings.
    let surroundings: EnvironmentValues

    /// The text size of the window, which the bars and menus of the system
    /// take.
    let textSizeOfTheWindow: DynamicTypeSize?

    /// The text size that is set on the device.
    let textSizeOfTheDevice: DynamicTypeSize

    /// Shows a screen in the look of the app and reads what it gets.
    ///
    /// - Parameter settings: What the person has chosen.
    /// - Throws: An error if the app has no window scene or shows nothing,
    ///   or if the screen never takes over the contrast of its window.
    init(for settings: AppearanceSettings) async throws {
        let scene = try await AppScene.find()
        let notes = SurroundingsNotes()
        let window = UIWindow(windowScene: scene)
        window.rootViewController = UIHostingController(
            rootView: SurroundingsReader(notes: notes).appearanceTheme(settings)
        )
        window.isHidden = false
        window.layoutIfNeeded()
        window.updateTraitsIfNeeded()
        let hasFollowedTheWindow = await StateWaiting.waitUntil { notes.haveTheContrast(of: window) }
        try #require(hasFollowedTheWindow, "The screen never took over the contrast of its window.")
        surroundings = try #require(notes.surroundings)
        textSizeOfTheWindow = DynamicTypeSize(window.traitCollection.preferredContentSizeCategory)
        textSizeOfTheDevice = try #require(
            DynamicTypeSize(scene.traitCollection.preferredContentSizeCategory)
        )
        window.isHidden = true
    }
}

/// What a ``SurroundingsReader`` has read last.
@MainActor
private final class SurroundingsNotes {
    /// The surroundings of the view; nil before it has appeared.
    private(set) var surroundings: EnvironmentValues?

    /// Whether the view shows more contrast; nil before it has appeared.
    private var hasMoreContrast: Bool?

    /// Notes down the surroundings of the view.
    ///
    /// A view only gets new surroundings when something changes that it has
    /// read from them. It therefore has to read the contrast while it is
    /// being drawn. Any later is too late on iOS 18, where the contrast of
    /// the window arrives at once.
    ///
    /// - Parameter surroundings: Everything that the view knows.
    func take(_ surroundings: EnvironmentValues) {
        self.surroundings = surroundings
        hasMoreContrast = surroundings.hasMoreContrast
    }

    /// Whether the view already knows the contrast of its window.
    ///
    /// The window hears of a choice first. On iOS 27, the views in it only
    /// follow when the screen is drawn the next time.
    ///
    /// - Parameter window: The window around the view.
    func haveTheContrast(of window: UIWindow) -> Bool {
        hasMoreContrast == (window.traitCollection.accessibilityContrast == .high)
    }
}

/// A screen without content that notes down what it knows about its
/// surroundings.
private struct SurroundingsReader: View {
    /// Where the screen notes it down.
    let notes: SurroundingsNotes

    /// Everything that the app and its window hand down to the screen.
    @Environment(\.self) private var surroundings

    var body: some View {
        notes.take(surroundings)
        return Rectangle()
    }
}
