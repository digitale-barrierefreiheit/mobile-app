package org.digitale_barrierefreiheit.mobile.app.core

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Formats ISO-8601 news dates (yyyy-MM-dd) into human-readable German
 * dates for the news screens (FR-04).
 */
object NewsDateFormatter {

    /** Formatter producing German dates like „28. Juni 2025“. */
    private val germanDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d. MMMM yyyy", Locale.GERMAN)

    /**
     * Formats [isoDate] (yyyy-MM-dd) as a German date.
     *
     * Returns an empty string for values that are not valid dates, so a
     * malformed entry never crashes the list.
     */
    fun format(isoDate: String): String {
        return try {
            LocalDate.parse(isoDate).format(germanDateFormatter)
        } catch (parseFailure: DateTimeParseException) {
            ""
        }
    }
}