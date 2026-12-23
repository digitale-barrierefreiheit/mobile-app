package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * How strong the colors of the app are (AGENTS.md §4.2).
 *
 * [Normal] shows the usual colors, or the stronger ones if the person has
 * asked the device for more contrast. [HighContrast] always shows the
 * stronger colors, with more lines around elements.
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
