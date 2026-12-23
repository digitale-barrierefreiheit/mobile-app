package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer

/** How much wider than its letters a line is at least when it ends with a hyphen, in pixels. */
private const val LEAST_HYPHEN_WIDTH = 1.0f

/** The signs after which a line may end anyway, such as a space or a hyphen. */
private val wordEnd = Regex("[\\s\\u200B-]")

/** The signs that end an address. */
private val addressEnd = Regex("\\s")

/** What tells an address from a word: an „@“ or a dot between letters. */
private val addressSign = Regex("@|\\p{L}\\W?\\.\\p{L}")

/**
 * A word that begins on one line and goes on in the next one (AGENTS.md
 * §7.2).
 *
 * @param layout the text to which the word belongs.
 * @param line the number of the line on which the word begins.
 */
class DividedWord(private val layout: TextLayoutResult, private val line: Int) {

    /** The whole text. */
    private val text: String = layout.layoutInput.text.text

    /** The place of the first letter on the next line. */
    private val breakPlace: Int = layout.getLineStart(line + 1)

    /** The word itself. */
    private val word: IntRange = surroundings(end = wordEnd)

    /** Whether the word belongs to a web or mail address. */
    val isPartOfAddress: Boolean
        get() = addressSign.containsMatchIn(text.substring(surroundings(end = addressEnd)))

    /** Whether a hyphen shows that the word goes on in the next line. */
    val hasHyphen: Boolean
        get() {
            val lineWidth = layout.getLineRight(line) - layout.getLineLeft(line)
            return lineWidth - widthOf(layout.getLineStart(line) until breakPlace) >= LEAST_HYPHEN_WIDTH
        }

    /** Whether one line has room for the whole word. */
    val wouldFitOnOneLine: Boolean
        get() = widthOf(word) <= layout.layoutInput.constraints.maxWidth

    /** The word with a bar where it breaks. */
    override fun toString(): String =
        "${text.substring(word.first, breakPlace)}|${text.substring(breakPlace, word.last + 1)}"

    /** The part of the text around the line break that lies between two signs of the kind [end]. */
    private fun surroundings(end: Regex): IntRange {
        val signs = end.findAll(text).map { it.range.first }
        val start = signs.lastOrNull { it < breakPlace }?.plus(1) ?: 0
        return start until (signs.firstOrNull { it >= breakPlace } ?: text.length)
    }

    /** How many pixels the letters at [range] need side by side. */
    private fun widthOf(range: IntRange): Float = with(layout.layoutInput) {
        TextMeasurer(fontFamilyResolver, density, layoutDirection)
            .measure(this@DividedWord.text.substring(range), style, softWrap = false)
            .multiParagraph.maxIntrinsicWidth
    }
}
