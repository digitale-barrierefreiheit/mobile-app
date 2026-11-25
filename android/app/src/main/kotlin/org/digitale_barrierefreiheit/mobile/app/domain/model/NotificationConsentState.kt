package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * Consent outcomes of the notification step (FR-03).
 *
 * [NotRequested] covers the state before the user taps „Erlauben";
 * [RequestPending] while the system dialog is open; [Granted],
 * [Denied] and [PermanentlyDenied] are the possible outcomes and the
 * only states the [org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationConsentStateRepository]
 * persists (FR-06).
 */
enum class NotificationConsentState {

    /** The user has not been asked yet. */
    NotRequested,

    /** The system permission dialog is open. */
    RequestPending,

    /** The user allowed notifications. */
    Granted,

    /** The user denied once; asking again is allowed. */
    Denied,

    /** The user chose „Niemals wieder“; only the system settings can change it. */
    PermanentlyDenied;

    companion object {

        /**
         * Maps a stored value onto its entry (FR-06).
         *
         * Returns null when the stored value matches no current entry
         * (for example after a rename in a later release), so stale
         * data falls back to the default instead of crashing the
         * consent flow (AGENTS.md §8).
         */
        fun fromStoredValue(storedValue: String?): NotificationConsentState? =
            storedValue?.let { value -> entries.firstOrNull { it.name == value } }
    }
}
