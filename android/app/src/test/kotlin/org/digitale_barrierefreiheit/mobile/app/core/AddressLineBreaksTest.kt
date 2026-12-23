package org.digitale_barrierefreiheit.mobile.app.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Specification of the line breaks in web and mail addresses (FR-07,
 * AGENTS.md §7.2).
 */
class AddressLineBreaksTest {

    @Test
    fun `should allow a break between the parts of a mail address`() {
        assertEquals(
            listOf("verein@", "digitale-", "barrierefreiheit", ".org"),
            partsOf("verein@digitale-barrierefreiheit.org"),
        )
    }

    @Test
    fun `should allow a break between the parts of a web address`() {
        assertEquals(
            listOf("https://", "www", ".example", ".org/", "files/", "antrag", ".pdf"),
            partsOf("https://www.example.org/files/antrag.pdf"),
        )
    }

    @Test
    fun `should keep the extension of a phone number with its hyphen`() {
        assertEquals(listOf("0911 477 94 24-0"), partsOf("0911 477 94 24-0"))
    }

    @Test
    fun `should leave a sentence without an address unchanged`() {
        val sentence = "Die Nachrichten wurden aktualisiert."
        assertEquals(sentence, AddressLineBreaks.allowIn(sentence))
    }

    /** The parts of [text] between which a line may end. */
    private fun partsOf(text: String): List<String> =
        AddressLineBreaks.allowIn(text).split("\u200B")
}
