package org.digitale_barrierefreiheit.mobile.app.core

/**
 * The places at which a web or mail address may continue on the next line
 * (AGENTS.md §7.2, D-48).
 *
 * An address must never get a hyphen at the end of a line, because it
 * would then be a different address. With very large text, Android would
 * therefore tear its words apart anywhere.
 */
object AddressLineBreaks {

    /** An invisible character without width, after which a line may end. */
    private const val ZERO_WIDTH_SPACE = "\u200B"

    /**
     * The places between the parts of an address: after „@“, „/“ and „-“
     * and before a dot, each time only when a word follows.
     */
    private val placesBetweenParts = Regex("(?<=[@/-])(?=\\p{L})|(?=\\.\\p{L})")

    /**
     * Returns [text] with permission to break the addresses in it between
     * their parts.
     */
    fun allowIn(text: String): String = text.replace(placesBetweenParts, ZERO_WIDTH_SPACE)
}
