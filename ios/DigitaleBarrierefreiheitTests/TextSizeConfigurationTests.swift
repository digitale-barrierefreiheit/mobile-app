import SwiftUI
import Testing
import DigitaleBarrierefreiheit

/// Specification for the text size of the app (FR-02, FR-07, AGENTS.md
/// §4.3, D-44).
@Suite("TextSizeConfiguration")
struct TextSizeConfigurationTests {
    /// The levels count in steps on top of the usual size of iOS.
    @Test
    func shouldAddTheChosenStepsToTheUsualSize() {
        #expect(textSize(.small, on: .large) == .medium)
        #expect(textSize(.normal, on: .large) == .large)
        #expect(textSize(.large, on: .large) == .xLarge)
        #expect(textSize(.extraLarge, on: .large) == .xxLarge)
        #expect(textSize(.extraExtraLarge, on: .large) == .xxxLarge)
    }

    /// A person who has set very large text on the device never gets
    /// smaller text because of a larger choice in the app (FR-07).
    @Test
    func shouldAddTheChosenStepsToVeryLargeTextOfTheDevice() {
        #expect(textSize(.large, on: .accessibility1) == .accessibility2)
        #expect(textSize(.extraExtraLarge, on: .accessibility1) == .accessibility4)
    }

    /// „Systemstandard“ and „Normal“ leave every size of the device as it
    /// is.
    @Test
    func shouldKeepTheSizeOfTheDeviceWithoutAChoice() {
        for deviceSize in DynamicTypeSize.allCases {
            #expect(textSize(.systemDefault, on: deviceSize) == deviceSize)
            #expect(textSize(.normal, on: deviceSize) == deviceSize)
        }
    }

    /// The steps end at the smallest and at the largest size of iOS.
    @Test
    func shouldStayWithinTheSizesOfTheSystem() {
        #expect(textSize(.small, on: .xSmall) == .xSmall)
        #expect(textSize(.large, on: .accessibility5) == .accessibility5)
        #expect(textSize(.extraExtraLarge, on: .accessibility4) == .accessibility5)
    }

    /// The text size of the app for a choice on a device.
    private func textSize(
        _ textSizeLevel: TextSizeLevel,
        on deviceSize: DynamicTypeSize
    ) -> DynamicTypeSize {
        TextSizeConfiguration.dynamicTypeSize(for: textSizeLevel, deviceSize: deviceSize)
    }
}
