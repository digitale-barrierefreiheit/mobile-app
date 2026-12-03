package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.model.NotificationConsentState
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationConsentStateRepository

/**
 * In-memory test double of [NotificationConsentStateRepository] for the
 * onboarding tests (FR-03, FR-06).
 */
class FakeNotificationConsentStateRepository : NotificationConsentStateRepository {

    /** The persisted consent decision; null when the user never decided. */
    var persistedState: NotificationConsentState? = null

    /** The consent states the presenter persisted, in order. */
    val persistedConsentStates = mutableListOf<NotificationConsentState>()

    override suspend fun persistedConsentState(): NotificationConsentState? = persistedState

    override suspend fun persistConsentState(consentState: NotificationConsentState) {
        if (isTransientConsentState(consentState)) return
        persistedState = consentState
        persistedConsentStates.add(consentState)
    }

    private fun isTransientConsentState(consentState: NotificationConsentState): Boolean =
        consentState == NotificationConsentState.NotRequested ||
            consentState == NotificationConsentState.RequestPending
}
