package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak

/**
 * The language of all texts, which decides where words may be divided.
 */
private val germanLocaleList = LocaleList("de")

/**
 * These text styles for German texts (AGENTS.md §4.3, §7.2, D-59).
 *
 * German has long words, and Android breaks a word that is longer than its
 * line anywhere and without a hyphen. With these styles, such a word goes
 * on in the next line after a hyphen, at every text size.
 *
 * Android would also divide shorter words to make the lines equally long,
 * unless it fills them simply one after the other.
 */
internal fun Typography.forGermanTexts(): Typography = withEveryStyle { style ->
    style.copy(
        localeList = germanLocaleList,
        hyphens = Hyphens.Auto,
        lineBreak = LineBreak.Simple,
    )
}
