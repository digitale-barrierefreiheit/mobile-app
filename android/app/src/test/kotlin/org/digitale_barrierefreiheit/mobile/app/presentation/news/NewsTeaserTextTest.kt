package org.digitale_barrierefreiheit.mobile.app.presentation.news

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Specification of the list-row teaser (FR-04, D-21).
 */
class NewsTeaserTextTest {

    @Test
    fun `should keep short bodies unchanged`() {
        assertEquals("Kurzer Text.", NewsTeaserText.teaser("Kurzer Text."))
    }

    @Test
    fun `should cut long bodies at a word boundary`() {
        val longBody = List(100) { "Wort" }.joinToString(" ")
        val teaser = NewsTeaserText.teaser(longBody)
        assertTrue(teaser.endsWith(" …"))
        assertTrue(teaser.length <= 200)
        assertTrue(!teaser.endsWith(" "))
    }

    @Test
    fun `should trim whitespace from the teaser`() {
        assertEquals("Kurzer Text.", NewsTeaserText.teaser("  Kurzer Text.  "))
    }
}