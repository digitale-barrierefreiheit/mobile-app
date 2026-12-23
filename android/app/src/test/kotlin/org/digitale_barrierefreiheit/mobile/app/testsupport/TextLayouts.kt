package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.Hyphens

/**
 * How the text of this element is laid out on the screen.
 */
fun SemanticsNodeInteraction.textLayout(): TextLayoutResult =
    fetchSemanticsNode().config.textLayouts().single()

/**
 * The words of the screen that a line break tears apart without a hyphen,
 * each with a bar where it breaks.
 *
 * Only words in a text with automatic hyphenation get a hyphen, and web
 * and mail addresses never do. Every other break between two letters
 * makes the word hard to read (AGENTS.md §7.2).
 */
fun SemanticsNodeInteractionsProvider.tornWords(): List<String> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .flatMap { it.config.textLayouts() }
        .flatMap { layout ->
            val getsHyphens = layout.layoutInput.style.hyphens == Hyphens.Auto
            wordsWithBreak(layout).filter { !getsHyphens || addressSign in it }
        }

/** What tells an address from a word: an „@“ or a dot between letters. */
private val addressSign = Regex("@|\\p{L}\\W?\\.\\p{L}")

/** The layouts of the text that belongs to these semantics. */
private fun SemanticsConfiguration.textLayouts(): List<TextLayoutResult> {
    val layouts = mutableListOf<TextLayoutResult>()
    getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
    return layouts
}

/** The words of [layout] in whose middle a new line starts. */
private fun wordsWithBreak(layout: TextLayoutResult): List<String> {
    val text = layout.layoutInput.text.text
    val breaks = (1 until layout.lineCount)
        .map(layout::getLineStart)
        .filter { text[it - 1].isLetterOrDigit() && text[it].isLetterOrDigit() }
        .toSet()
    val marked = text.indices.joinToString("") { index ->
        if (index in breaks) "|${text[index]}" else "${text[index]}"
    }
    return marked.split(Regex("\\s+")).filter { '|' in it }
}
