package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * User-facing text size option (AGENTS.md §4.3).
 *
 * [SystemDefault] leaves the device font scale untouched; the remaining
 * levels apply an app-level factor on top of the system scale.
 * Declared in ascending size order.
 */
enum class TextSizeLevel {

    SystemDefault,
    Small,
    Normal,
    Large,
    ExtraLarge,
    ExtraExtraLarge;

    companion object {

        /**
         * Maps a stored value onto its entry (FR-06).
         *
         * Returns null when the stored value matches no current entry
         * (for example after a rename in a later release), so stale
         * data falls back to the default instead of crashing the
         * settings flow (AGENTS.md §8).
         */
        fun fromStoredValue(storedValue: String?): TextSizeLevel? =
            storedValue?.let { value -> entries.firstOrNull { it.name == value } }
    }
}
