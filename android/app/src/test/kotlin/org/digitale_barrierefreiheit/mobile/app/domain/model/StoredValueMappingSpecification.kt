package org.digitale_barrierefreiheit.mobile.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Specification for the mapping of persisted stored values onto the
 * enum entries of the appearance settings and the consent state
 * (FR-06, review finding M12).
 *
 * A stored value that matches no current entry must map onto null, so
 * renamed or removed entries in later releases fall back to the
 * defaults instead of crashing (AGENTS.md §8).
 */
class StoredValueMappingSpecification {

    @Test
    fun `should map a stored color scheme value onto its entry`() {
        assertEquals(ColorSchemeMode.Dark, ColorSchemeMode.fromStoredValue("Dark"))
        assertEquals(ColorSchemeMode.Light, ColorSchemeMode.fromStoredValue("Light"))
        assertEquals(
            ColorSchemeMode.SystemDefault,
            ColorSchemeMode.fromStoredValue("SystemDefault"),
        )
    }

    @Test
    fun `should map a stored text size value onto its entry`() {
        assertEquals(TextSizeLevel.ExtraLarge, TextSizeLevel.fromStoredValue("ExtraLarge"))
        assertEquals(TextSizeLevel.Small, TextSizeLevel.fromStoredValue("Small"))
    }

    @Test
    fun `should map a stored visual style value onto its entry`() {
        assertEquals(VisualStyle.HighContrast, VisualStyle.fromStoredValue("HighContrast"))
        assertEquals(VisualStyle.Normal, VisualStyle.fromStoredValue("Normal"))
    }

    @Test
    fun `should map a stored consent value onto its entry`() {
        assertEquals(
            NotificationConsentState.Denied,
            NotificationConsentState.fromStoredValue("Denied"),
        )
        assertEquals(
            NotificationConsentState.Granted,
            NotificationConsentState.fromStoredValue("Granted"),
        )
    }

    @Test
    fun `should map a null stored value onto null`() {
        assertNull(ColorSchemeMode.fromStoredValue(null))
        assertNull(TextSizeLevel.fromStoredValue(null))
        assertNull(VisualStyle.fromStoredValue(null))
        assertNull(NotificationConsentState.fromStoredValue(null))
    }

    @Test
    fun `should map an unknown stored value onto null`() {
        assertNull(ColorSchemeMode.fromStoredValue("RenamedInReleaseTwo"))
        assertNull(TextSizeLevel.fromStoredValue("renamed"))
        assertNull(VisualStyle.fromStoredValue("  "))
        assertNull(NotificationConsentState.fromStoredValue("UnknownState"))
    }
}
