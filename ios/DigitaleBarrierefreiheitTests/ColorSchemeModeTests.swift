import SwiftUI
import Testing
import DigitaleBarrierefreiheit

/// Specification for light and dark mode (FR-02, FR-07, D-22, D-23).
@Suite("ColorSchemeMode")
struct ColorSchemeModeTests {
    /// An explicit choice counts, whatever is set on the device.
    @Test(arguments: ColorScheme.allCases)
    func shouldShowTheChosenColorSchemeOnEveryDevice(deviceColorScheme: ColorScheme) {
        #expect(ColorSchemeMode.light.colorScheme(onDeviceWith: deviceColorScheme) == .light)
        #expect(ColorSchemeMode.dark.colorScheme(onDeviceWith: deviceColorScheme) == .dark)
    }

    /// „Systemstandard“ follows the device.
    @Test(arguments: ColorScheme.allCases)
    func shouldFollowTheDeviceWithoutAChoice(deviceColorScheme: ColorScheme) {
        let colorScheme = ColorSchemeMode.systemDefault.colorScheme(onDeviceWith: deviceColorScheme)
        #expect(colorScheme == deviceColorScheme)
    }

    /// Only an explicit choice is forced onto the window. Otherwise the
    /// window would keep a color scheme that was chosen before.
    @Test
    func shouldForceOnlyAnExplicitChoiceOntoTheWindow() {
        #expect(ColorSchemeMode.light.forcedColorScheme == .light)
        #expect(ColorSchemeMode.dark.forcedColorScheme == .dark)
        #expect(ColorSchemeMode.systemDefault.forcedColorScheme == nil)
    }
}
