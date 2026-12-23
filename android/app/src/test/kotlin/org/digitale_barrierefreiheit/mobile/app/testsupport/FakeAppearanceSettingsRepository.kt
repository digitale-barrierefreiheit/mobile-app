package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.repository.AppearanceSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory test double of [AppearanceSettingsRepository] for the
 * presentation tests.
 *
 * @param storedSettings what the person has chosen before.
 */
class FakeAppearanceSettingsRepository(
    storedSettings: AppearanceSettings = AppearanceSettings.default,
) : AppearanceSettingsRepository {

    private val mutableSettings = MutableStateFlow(storedSettings)

    private val mutableOnboardingCompleted = MutableStateFlow(false)

    /** The appearance settings delivered by this fake. */
    override val settings: Flow<AppearanceSettings> = mutableSettings

    /** The onboarding flag delivered by this fake. */
    override val onboardingCompleted: Flow<Boolean> = mutableOnboardingCompleted

    /** All settings the presenter persisted through this fake. */
    val persistedSettings = mutableListOf<AppearanceSettings>()

    /** How often the presenter marked onboarding as completed. */
    var markOnboardingAsCompletedCount = 0

    /** The current settings value, for assertions. */
    val currentSettings: AppearanceSettings get() = mutableSettings.value

    override suspend fun updateSettings(appearanceSettings: AppearanceSettings) {
        mutableSettings.value = appearanceSettings
        persistedSettings.add(appearanceSettings)
    }

    override suspend fun markOnboardingAsCompleted() {
        mutableOnboardingCompleted.value = true
        markOnboardingAsCompletedCount += 1
    }

    override suspend fun completeOnboardingWithSettings(appearanceSettings: AppearanceSettings) {
        updateSettings(appearanceSettings)
        markOnboardingAsCompleted()
    }

    /** Completes onboarding in the fake state. */
    fun completeOnboarding() {
        mutableOnboardingCompleted.value = true
    }
}