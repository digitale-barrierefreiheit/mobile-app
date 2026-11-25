package org.digitale_barrierefreiheit.mobile.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Specification for the text size level ordering (FR-02, AGENTS.md §4.3).
 */
class TextSizeLevelTest {

    @Test
    fun `text size levels are declared in ascending order`() {
        val levels = TextSizeLevel.values()
        assertEquals(
            listOf(
                TextSizeLevel.SystemDefault,
                TextSizeLevel.Small,
                TextSizeLevel.Normal,
                TextSizeLevel.Large,
                TextSizeLevel.ExtraLarge,
                TextSizeLevel.ExtraExtraLarge,
            ),
            levels.toList(),
        )
    }

    @Test
    fun `level order index grows with the visual size`() {
        val explicitLevels = TextSizeLevel.values()
            .filter { it != TextSizeLevel.SystemDefault }
        val first = explicitLevels.first()
        val last = explicitLevels.last()
        // SystemDefault holds ordinal 0; the explicit levels follow in
        // ascending visual size from ordinal 1 upwards.
        assertEquals(1, first.ordinal)
        assertEquals(TextSizeLevel.values().size - 1, last.ordinal)
    }
}
