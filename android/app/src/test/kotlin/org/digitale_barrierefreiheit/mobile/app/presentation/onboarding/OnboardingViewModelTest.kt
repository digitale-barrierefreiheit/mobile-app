package org.digitale_barrierefreiheit.mobile.app.presentation.onboarding

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationPermissionState
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeAppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.testsupport.FakeNotificationPermissionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Specification for the onboarding workflow (FR-02, FR-03, D-08, AC-02a).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val appearanceSettingsRepository = FakeAppearanceSettingsRepository()

    private val consentStateRepository = FakeNotificationConsentStateRepository()

    private val permissionRepository = FakeNotificationPermissionRepository()

    private lateinit var viewModel: OnboardingViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = OnboardingViewModel(
            appearanceSettingsRepository = appearanceSettingsRepository,
            notificationConsentStateRepository = consentStateRepository,
            notificationPermissionRepository = permissionRepository,
        )
    }

    @AfterEach
    fun uninstallTestDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `should start at the color scheme step with system defaults preselected`() {
        val state = viewModel.uiState.value
        assertEquals(OnboardingStep.ColorScheme, state.currentStep)
        assertEquals(ColorSchemeMode.SystemDefault, state.colorSchemeMode)
        assertEquals(TextSizeLevel.SystemDefault, state.textSizeLevel)
        assertEquals(VisualStyle.Normal, state.visualStyle)
        assertEquals(NotificationConsentState.NotRequested, state.notificationConsentState)
    }

    @Test
    fun `should seed the draft from the persisted settings`() = runTest {
        appearanceSettingsRepository.updateSettings(
            AppearanceSettings(
                colorSchemeMode = ColorSchemeMode.Dark,
                textSizeLevel = TextSizeLevel.ExtraLarge,
                visualStyle = VisualStyle.HighContrast,
            ),
        )
        val viewModel = OnboardingViewModel(
            appearanceSettingsRepository = appearanceSettingsRepository,
            notificationConsentStateRepository = consentStateRepository,
            notificationPermissionRepository = permissionRepository,
        )
        val state = viewModel.uiState.value
        assertEquals(ColorSchemeMode.Dark, state.colorSchemeMode)
        assertEquals(TextSizeLevel.ExtraLarge, state.textSizeLevel)
        assertEquals(VisualStyle.HighContrast, state.visualStyle)
    }

    @Test
    fun `should seed a granted permission straight into the consent state`() {
        permissionRepository.systemPermissionState = NotificationPermissionState.Granted
        val viewModel = OnboardingViewModel(
            appearanceSettingsRepository = appearanceSettingsRepository,
            notificationConsentStateRepository = consentStateRepository,
            notificationPermissionRepository = permissionRepository,
        )
        assertEquals(NotificationConsentState.Granted, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should resume an ungranted permission with the persisted consent decision`() = runTest {
        permissionRepository.systemPermissionState = NotificationPermissionState.Denied
        consentStateRepository.persistConsentState(NotificationConsentState.Denied)
        val viewModel = OnboardingViewModel(
            appearanceSettingsRepository = appearanceSettingsRepository,
            notificationConsentStateRepository = consentStateRepository,
            notificationPermissionRepository = permissionRepository,
        )
        assertEquals(NotificationConsentState.Denied, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should fall back to not requested when no consent decision is persisted`() {
        permissionRepository.systemPermissionState = NotificationPermissionState.Denied
        assertEquals(NotificationConsentState.NotRequested, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should move through the steps in order`() {
        viewModel.next()
        assertEquals(OnboardingStep.TextSize, viewModel.uiState.value.currentStep)
        viewModel.next()
        assertEquals(OnboardingStep.VisualStyle, viewModel.uiState.value.currentStep)
        viewModel.next()
        assertEquals(OnboardingStep.NotificationConsent, viewModel.uiState.value.currentStep)
        viewModel.next()
        assertEquals(OnboardingStep.NotificationConsent, viewModel.uiState.value.currentStep)
    }

    @Test
    fun `should not move back before the first step`() {
        viewModel.previous()
        assertEquals(OnboardingStep.ColorScheme, viewModel.uiState.value.currentStep)
    }

    @Test
    fun `should move back one step`() {
        viewModel.next()
        viewModel.previous()
        assertEquals(OnboardingStep.ColorScheme, viewModel.uiState.value.currentStep)
    }

    @Test
    fun `should update the draft selection without persisting`() = runTest {
        viewModel.selectColorScheme(ColorSchemeMode.Dark)
        viewModel.selectTextSize(TextSizeLevel.ExtraLarge)
        viewModel.selectVisualStyle(VisualStyle.HighContrast)
        val state = viewModel.uiState.value
        assertEquals(ColorSchemeMode.Dark, state.colorSchemeMode)
        assertEquals(TextSizeLevel.ExtraLarge, state.textSizeLevel)
        assertEquals(VisualStyle.HighContrast, state.visualStyle)
        assertEquals(0, appearanceSettingsRepository.persistedSettings.size)
    }

    @Test
    fun `should persist the draft and mark onboarding completed on skip`() = runTest {
        viewModel.selectColorScheme(ColorSchemeMode.Dark)
        viewModel.skip()
        assertEquals(ColorSchemeMode.Dark, appearanceSettingsRepository.currentSettings.colorSchemeMode)
        assertEquals(1, appearanceSettingsRepository.markOnboardingAsCompletedCount)
    }

    @Test
    fun `should persist the draft and mark onboarding completed on finish`() = runTest {
        viewModel.selectTextSize(TextSizeLevel.ExtraExtraLarge)
        viewModel.finish()
        assertEquals(TextSizeLevel.ExtraExtraLarge, appearanceSettingsRepository.currentSettings.textSizeLevel)
        assertEquals(1, appearanceSettingsRepository.markOnboardingAsCompletedCount)
    }

    @Test
    fun `should map a granted permission onto the consent state and persist it`() {
        viewModel.requestNotificationPermission()
        assertEquals(NotificationConsentState.RequestPending, viewModel.uiState.value.notificationConsentState)
        viewModel.onPermissionRequestResult(granted = true, rationaleAvailable = false)
        assertEquals(NotificationConsentState.Granted, viewModel.uiState.value.notificationConsentState)
        assertEquals(NotificationConsentState.Granted, consentStateRepository.persistedState)
    }

    @Test
    fun `should map a re-askable denial onto the consent state and persist it`() {
        viewModel.requestNotificationPermission()
        viewModel.onPermissionRequestResult(granted = false, rationaleAvailable = true)
        assertEquals(NotificationConsentState.Denied, viewModel.uiState.value.notificationConsentState)
        assertEquals(NotificationConsentState.Denied, consentStateRepository.persistedState)
    }

    @Test
    fun `should map a permanent denial onto the consent state and persist it`() {
        viewModel.requestNotificationPermission()
        viewModel.onPermissionRequestResult(granted = false, rationaleAvailable = false)
        assertEquals(NotificationConsentState.PermanentlyDenied, viewModel.uiState.value.notificationConsentState)
        assertEquals(NotificationConsentState.PermanentlyDenied, consentStateRepository.persistedState)
    }

    @Test
    fun `should keep the refusal when the app returns from the system dialog`() {
        viewModel.requestNotificationPermission()
        viewModel.onPermissionRequestResult(granted = false, rationaleAvailable = true)
        consentStateRepository.persistedState = null
        viewModel.refreshNotificationConsentState()
        assertEquals(NotificationConsentState.Denied, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should notice a permission that was given in the system settings`() {
        viewModel.requestNotificationPermission()
        viewModel.onPermissionRequestResult(granted = false, rationaleAvailable = false)
        permissionRepository.systemPermissionState = NotificationPermissionState.Granted
        viewModel.refreshNotificationConsentState()
        assertEquals(NotificationConsentState.Granted, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should notice a permission that was taken back in the system settings`() {
        permissionRepository.systemPermissionState = NotificationPermissionState.Granted
        viewModel.refreshNotificationConsentState()
        permissionRepository.systemPermissionState = NotificationPermissionState.Denied
        viewModel.refreshNotificationConsentState()
        assertEquals(NotificationConsentState.Denied, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should leave an open system dialog alone when the app comes back`() {
        viewModel.requestNotificationPermission()
        viewModel.refreshNotificationConsentState()
        assertEquals(NotificationConsentState.RequestPending, viewModel.uiState.value.notificationConsentState)
    }

    @Test
    fun `should not persist the transient pending state`() {
        viewModel.requestNotificationPermission()
        assertEquals(0, consentStateRepository.persistedConsentStates.size)
    }
}
