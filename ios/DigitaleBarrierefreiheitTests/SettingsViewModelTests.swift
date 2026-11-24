import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the settings view model (FR-05, AC-05).
///
/// The model exposes the current appearance settings and applies every
/// change immediately and persistently, so all three appearance
/// settings from FR-02 are editable at any time.
@MainActor
@Suite
struct SettingsViewModelTests {
    /// The in-memory persistence used by the shared state.
    private let appearanceSettingsRepository = FakeAppearanceSettingsRepository()

    /// The shared appearance state used by the model.
    private var appearanceState: AppAppearanceState {
        AppAppearanceState(appearanceSettingsRepository: appearanceSettingsRepository)
    }

    /// Creates the model under test.
    private func makeViewModel() -> SettingsViewModel {
        SettingsViewModel(appearanceState: appearanceState)
    }

    /// A color scheme change applies and persists immediately (FR-05).
    @Test
    func shouldPersistAnImmediateColorSchemeChange() {
        appearanceSettingsRepository.storedAppearanceSettings = AppearanceSettings.defaultValue
        let viewModel = makeViewModel()
        viewModel.selectColorScheme(.dark)
        #expect(viewModel.appearanceSettings.colorSchemeMode == .dark)
        #expect(appearanceSettingsRepository.storedAppearanceSettings.colorSchemeMode == .dark)
    }

    /// A text size change applies and persists immediately (FR-05).
    @Test
    func shouldPersistAnImmediateTextSizeChange() {
        let viewModel = makeViewModel()
        viewModel.selectTextSize(.extraLarge)
        #expect(viewModel.appearanceSettings.textSizeLevel == .extraLarge)
        #expect(appearanceSettingsRepository.storedAppearanceSettings.textSizeLevel == .extraLarge)
    }

    /// A visual style change applies and persists immediately (FR-05).
    @Test
    func shouldPersistAnImmediateVisualStyleChange() {
        let viewModel = makeViewModel()
        viewModel.selectVisualStyle(.highContrast)
        #expect(viewModel.appearanceSettings.visualStyle == .highContrast)
        #expect(appearanceSettingsRepository.storedAppearanceSettings.visualStyle == .highContrast)
    }

    /// The model exposes the persisted settings on start (FR-05, FR-06).
    @Test
    func shouldExposePersistedSettings() {
        appearanceSettingsRepository.storedAppearanceSettings = AppearanceSettings(
            colorSchemeMode: .dark,
            textSizeLevel: .small,
            visualStyle: .highContrast
        )
        let viewModel = makeViewModel()
        #expect(viewModel.appearanceSettings == AppearanceSettings(
            colorSchemeMode: .dark,
            textSizeLevel: .small,
            visualStyle: .highContrast
        ))
    }
}