import SwiftUI
import Testing
@testable import DigitaleBarrierefreiheit

/// Specification for the look of the app, which follows the appearance
/// settings (FR-02, FR-05, FR-07, AGENTS.md §4.2, §4.3).
@MainActor
@Suite("AppearanceTheme")
struct AppearanceThemeTests {
    /// The screens are light or dark as the person has chosen it.
    @Test(arguments: [(ColorSchemeMode.light, ColorScheme.light), (.dark, .dark)])
    func shouldShowTheChosenColorScheme(mode: ColorSchemeMode, colorScheme: ColorScheme) async throws {
        let look = try await AppLook(for: AppearanceSettings(colorSchemeMode: mode))
        #expect(look.surroundings.colorScheme == colorScheme)
    }

    /// „Hoher Kontrast“ reaches every view as if the person had asked the
    /// device for more contrast (D-58).
    @Test
    func shouldShowMoreContrastWhenThePersonHasChosenIt() async throws {
        let look = try await AppLook(for: AppearanceSettings(visualStyle: .highContrast))
        #expect(look.surroundings.hasMoreContrast)
    }

    /// „Normal“ leaves it to the device, which has no wish in the tests.
    @Test
    func shouldLeaveTheContrastToTheDeviceWithoutAChoice() async throws {
        let look = try await AppLook(for: AppearanceSettings(visualStyle: .normal))
        #expect(!look.surroundings.hasMoreContrast)
    }

    /// The screens add the chosen steps to the text size of the device
    /// (D-44).
    @Test(arguments: TextSizeLevel.allCases)
    func shouldAddTheChosenTextSizeToTheOneOfTheDevice(level: TextSizeLevel) async throws {
        let look = try await AppLook(for: AppearanceSettings(textSizeLevel: level))
        let expectedSize = TextSizeConfiguration.dynamicTypeSize(
            for: level,
            deviceSize: look.textSizeOfTheDevice
        )
        #expect(look.surroundings.dynamicTypeSize == expectedSize)
    }

    /// The bars and menus of the system grow together with the screens.
    /// They never show smaller text than the device.
    @Test(arguments: TextSizeLevel.allCases)
    func shouldEnlargeWhatTheSystemDraws(level: TextSizeLevel) async throws {
        let look = try await AppLook(for: AppearanceSettings(textSizeLevel: level))
        let expectedSize = max(look.surroundings.dynamicTypeSize, look.textSizeOfTheDevice)
        #expect(look.textSizeOfTheWindow == expectedSize)
    }

    /// Running text takes the typeface of the design system, not the one
    /// of iOS.
    @Test
    func shouldSetRunningTextInTheTypefaceOfTheDesignSystem() async throws {
        let look = try await AppLook(for: .defaultValue)
        #expect(look.surroundings.font != nil)
        #expect(look.surroundings.font != .body)
    }
}
