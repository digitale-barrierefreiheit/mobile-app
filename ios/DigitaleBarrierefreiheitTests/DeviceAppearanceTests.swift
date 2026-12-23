import SwiftUI
import Testing
import UIKit
@testable import DigitaleBarrierefreiheit

/// Specification for reading the settings of the device (FR-02, FR-07,
/// D-22, D-44).
///
/// The window shows what the person has chosen in the app. That must never
/// count as a setting of the device.
@MainActor
@Suite("DeviceAppearance")
struct DeviceAppearanceTests {
    /// Without that, „Systemstandard“ would keep the color scheme that the
    /// person has chosen in the app before.
    @Test(arguments: ColorScheme.allCases)
    func shouldTellTheColorSchemeOfTheDevice(windowColorScheme: ColorScheme) async throws {
        let settings = try await AppScene.find().traitCollection
        let device = DeviceAppearance(windowColorScheme: windowColorScheme, windowTextSize: .large)
        #expect(device.colorScheme == ColorScheme(settings.userInterfaceStyle))
    }

    /// Without that, larger text would grow again with every change.
    @Test(arguments: DynamicTypeSize.allCases)
    func shouldTellTheTextSizeOfTheDevice(windowTextSize: DynamicTypeSize) async throws {
        let settings = try await AppScene.find().traitCollection
        let device = DeviceAppearance(windowColorScheme: .light, windowTextSize: windowTextSize)
        #expect(device.textSize == DynamicTypeSize(settings.preferredContentSizeCategory))
    }
}
