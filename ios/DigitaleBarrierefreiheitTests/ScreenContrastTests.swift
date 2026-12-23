import DbfUI
import SwiftUI
import Testing
@testable import DigitaleBarrierefreiheit

/// Contrast specification of the screens in light and dark, each with the
/// usual colors and with more contrast (FR-07, AGENTS.md §4.1 contrast
/// gate, §4.2).
///
/// The InCL library checks its colors by itself. This specification checks
/// the pairs that really meet on the screens of the app, so the app cannot
/// use a good color in the wrong place, and a new version of the library
/// cannot weaken a screen unnoticed.
@MainActor
@Suite("ScreenContrast")
struct ScreenContrastTests {
    /// The least contrast of every text in the design system.
    private static let leastContrastOfTexts = 7.0

    /// The least contrast of the parts without words that people have to
    /// recognize.
    private static let leastContrastOfComponents = 3.0

    /// The texts of the screens with the grounds they stand on.
    private static let texts = [
        ColorPair(.text, on: .background),
        ColorPair(.textMuted, on: .background),
        ColorPair(.heading, on: .background),
        ColorPair(.link, on: .background),
        ColorPair(.onAction, on: .action),
        ColorPair(.text, on: .surfaceRaised),
        ColorPair(.textMuted, on: .surfaceRaised),
        ColorPair(.heading, on: .surfaceRaised),
        ColorPair(.link, on: .surfaceRaised)
    ]

    /// The buttons, symbols and borders of the screens with the grounds
    /// they stand on.
    private static let components = [
        ColorPair(.action, on: .background),
        ColorPair(.text, on: .background),
        ColorPair(.borderControl, on: .background),
        ColorPair(.borderControl, on: .surfaceRaised),
        ColorPair(.link, on: .background),
        ColorPair(.link, on: .surfaceRaised)
    ]

    /// Every text is easy to read in every look.
    @Test(arguments: AppLook.everyChoice)
    func shouldShowEveryTextWithTheContrastOfTheDesignSystem(settings: AppearanceSettings) async throws {
        let look = try await AppLook(for: settings)
        let weakTexts = Self.texts.filter { $0.contrast(in: look) < Self.leastContrastOfTexts }
        #expect(weakTexts.isEmpty)
    }

    /// Everybody recognizes buttons, symbols and borders in every look.
    @Test(arguments: AppLook.everyChoice)
    func shouldMakeEveryComponentVisibleAgainstItsBackground(settings: AppearanceSettings) async throws {
        let look = try await AppLook(for: settings)
        let weakComponents = Self.components.filter { $0.contrast(in: look) < Self.leastContrastOfComponents }
        #expect(weakComponents.isEmpty)
    }

    /// „Hoher Kontrast“ never makes a text weaker (D-58).
    @Test(arguments: [ColorSchemeMode.light, .dark])
    func shouldStrengthenEveryTextForPeopleWhoWantMoreContrast(mode: ColorSchemeMode) async throws {
        let usualLook = try await AppLook(for: AppearanceSettings(colorSchemeMode: mode))
        let strongerLook = try await AppLook(
            for: AppearanceSettings(colorSchemeMode: mode, visualStyle: .highContrast)
        )
        let weakerTexts = Self.texts.filter { $0.contrast(in: strongerLook) < $0.contrast(in: usualLook) }
        #expect(weakerTexts.isEmpty)
    }
}

/// Two colors that meet on a screen.
private struct ColorPair {
    /// The color of a text, a symbol or a line.
    let foreground: DbfColorRole

    /// The color on which it stands.
    let background: DbfColorRole

    /// Names two colors.
    ///
    /// - Parameters:
    ///   - foreground: The color of a text, a symbol or a line.
    ///   - background: The color on which it stands.
    init(_ foreground: DbfColorRole, on background: DbfColorRole) {
        self.foreground = foreground
        self.background = background
    }

    /// How much the two colors differ.
    ///
    /// - Parameter look: The look in which the person sees them.
    @MainActor
    func contrast(in look: AppLook) -> Double {
        ColorContrast.ratio(
            between: foreground.resolve(in: look.surroundings).resolve(in: look.surroundings),
            and: background.resolve(in: look.surroundings).resolve(in: look.surroundings)
        )
    }
}
