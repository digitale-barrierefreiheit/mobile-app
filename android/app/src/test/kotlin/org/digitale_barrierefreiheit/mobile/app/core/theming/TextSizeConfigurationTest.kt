package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification for the text size level to font scale mapping
 * (FR-02, AGENTS.md §4.3).
 */
class TextSizeConfigurationTest {

    @Test
    fun `system default leaves the system scale untouched`() {
        assertEquals(1.0f, TextSizeConfiguration.fontScaleFactor(TextSizeLevel.SystemDefault))
        assertEquals(1.0f, TextSizeConfiguration.fontScaleFactor(TextSizeLevel.Normal))
    }

    @Test
    fun `explicit levels map to ascending font scale factors`() {
        val explicitLevels = TextSizeLevel.values()
            .filter { it != TextSizeLevel.SystemDefault }
        val factors = explicitLevels.map { TextSizeConfiguration.fontScaleFactor(it) }
        factors.zip(factors.drop(1))
            .forEach { (smaller, larger) -> assertTrue(smaller < larger) }
    }

    @Test
    fun `all factors are positive`() {
        TextSizeLevel.values().forEach { level ->
            assertTrue(TextSizeConfiguration.fontScaleFactor(level) > 0.0f)
        }
    }
}
