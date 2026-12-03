package org.digitale_barrierefreiheit.mobile.app.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Specification for the German news date formatting (FR-04).
 */
class NewsDateFormatterTest {

    @Test
    fun `should format an iso date as a german date`() {
        assertEquals("28. Juni 2025", NewsDateFormatter.format("2025-06-28"))
    }

    @Test
    fun `should format the year and month without a day suffix`() {
        assertEquals("23. Juli 2025", NewsDateFormatter.format("2025-07-23"))
    }

    @Test
    fun `should return an empty string for malformed dates`() {
        assertEquals("", NewsDateFormatter.format("not-a-date"))
    }
}