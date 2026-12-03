package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * Determines which color scheme the app applies.
 *
 * [SystemDefault] follows the device setting (light or dark).
 * [Light] and [Dark] force the respective app theme regardless of the device.
 */
enum class ColorSchemeMode {

    SystemDefault,
    Light,
    Dark;

    companion object {

        /**
         * Maps a stored value onto its entry (FR-06).
         *
         * Returns null when the stored value matches no current entry
         * (for example after a rename in a later release), so stale
         * data falls back to the default instead of crashing the
         * settings flow (AGENTS.md §8).
         */
        fun fromStoredValue(storedValue: String?): ColorSchemeMode? =
            storedValue?.let { value -> entries.firstOrNull { it.name == value } }
    }
}
