package org.digitale_barrierefreiheit.mobile.app.domain.repository

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import kotlinx.coroutines.flow.Flow

/**
 * Persistence seam for the appearance preferences and the onboarding flag
 * (FR-02, FR-05, FR-06).
 *
 * Implementations store the values locally only; the interface exposes
 * them as streams so screens can react to live changes.
 */
interface AppearanceSettingsRepository {

    /** Current appearance preferences; re-emitted on every change. */
    val settings: Flow<AppearanceSettings>

    /** Persists [appearanceSettings] as the new user preference. */
    suspend fun updateSettings(appearanceSettings: AppearanceSettings)

    /** Whether the onboarding workflow has been completed (FR-02). */
    val onboardingCompleted: Flow<Boolean>

    /** Marks the onboarding workflow as completed (FR-02). */
    suspend fun markOnboardingAsCompleted()

    /**
     * Persists [appearanceSettings] and marks onboarding completed in
     * one atomic write (FR-02, AC-02a), so a crash can never leave new
     * appearance settings behind an uncompleted onboarding flag.
     */
    suspend fun completeOnboardingWithSettings(appearanceSettings: AppearanceSettings)
}
