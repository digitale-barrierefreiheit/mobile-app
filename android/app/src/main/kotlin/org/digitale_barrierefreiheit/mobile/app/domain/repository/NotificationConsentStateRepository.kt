package org.digitale_barrierefreiheit.mobile.app.domain.repository

import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState

/**
 * Persistence seam for the user's notification consent decision (FR-03,
 * FR-06).
 *
 * The app never persists the system permission state itself, only the
 * user's consent decision from the onboarding workflow (FR-03). The
 * implementation stores the value locally only (AGENTS.md §10).
 */
interface NotificationConsentStateRepository {

    /**
     * The persisted consent decision, or null when the user has never
     * made one.
     */
    suspend fun persistedConsentState(): NotificationConsentState?

    /**
     * Persists the consent decision [state].
     *
     * Transient states ([NotificationConsentState.NotRequested] and
     * [NotificationConsentState.RequestPending]) are ignored, so a skip
     * of the consent step never erases a previous decision.
     */
    suspend fun persistConsentState(state: NotificationConsentState)
}
