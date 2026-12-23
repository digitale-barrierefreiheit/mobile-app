package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.text.TextLayoutResult

/**
 * How the text of this element is laid out on the screen.
 */
fun SemanticsNodeInteraction.textLayout(): TextLayoutResult =
    fetchSemanticsNode().config.textLayouts().single()

/**
 * The words of the screen that are hard to read because of a line break,
 * each with a bar where it breaks (AGENTS.md §7.2, D-48, D-59).
 *
 * Without a hyphen, nobody can tell that a word goes on in the next line.
 * In a web or mail address it is the other way round: people would take a
 * hyphen for a part of it. Its words only break where they do not fit on a
 * line at all.
 */
fun SemanticsNodeInteractionsProvider.tornWords(): List<String> =
    dividedWords()
        .filter { word ->
            if (word.isPartOfAddress) word.hasHyphen || word.wouldFitOnOneLine else !word.hasHyphen
        }
        .map { it.toString() }

/**
 * The words of the screen that go on in the next line although they would
 * fit on a line of their own, each with a bar where it breaks (D-59).
 */
fun SemanticsNodeInteractionsProvider.needlesslyDividedWords(): List<String> =
    dividedWords().filter { it.wouldFitOnOneLine }.map { it.toString() }

/**
 * Every word of the screen that goes on in the next line.
 */
fun SemanticsNodeInteractionsProvider.dividedWords(): List<DividedWord> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .flatMap { it.config.textLayouts() }
        .flatMap { layout -> dividedWordsOf(layout) }

/** The words of [layout] in whose middle a new line starts. */
private fun dividedWordsOf(layout: TextLayoutResult): List<DividedWord> {
    val text = layout.layoutInput.text.text
    return (0 until layout.lineCount - 1)
        .filter { line ->
            val nextLine = layout.getLineStart(line + 1)
            text[nextLine - 1].isLetterOrDigit() && text[nextLine].isLetterOrDigit()
        }
        .map { line -> DividedWord(layout, line) }
}

/** The layouts of the text that belongs to these semantics. */
private fun SemanticsConfiguration.textLayouts(): List<TextLayoutResult> {
    val layouts = mutableListOf<TextLayoutResult>()
    getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
    return layouts
}
