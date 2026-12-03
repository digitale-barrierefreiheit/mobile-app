package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * Design variant of the app (AGENTS.md §4.2).
 *
 * [Normal] keeps the standard visual language (shadows, accents).
 * [HighContrast] switches to a flat variant without shadows, gradients or
 * other effects, using the strongest token pairs.
 */
enum class VisualStyle {

    Normal,
    HighContrast;

    companion object {

        /**
         * Maps a stored value onto its entry (FR-06).
         *
         * Returns null when the stored value matches no current entry
         * (for example after a rename in a later release), so stale
         * data falls back to the default instead of crashing the
         * settings flow (AGENTS.md §8).
         */
        fun fromStoredValue(storedValue: String?): VisualStyle? =
            storedValue?.let { value -> entries.firstOrNull { it.name == value } }
    }
}
