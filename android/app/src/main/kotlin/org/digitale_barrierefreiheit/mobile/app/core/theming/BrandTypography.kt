package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak

/**
 * The language of all texts, which decides where words may be divided.
 */
private val germanLocaleList = LocaleList("de")

/**
 * The text scale from which a line on a phone has room for only about
 * twenty letters, so many German words do not fit on it.
 */
private const val SCALE_WITH_SHORT_LINES = 1.75f

/**
 * The type scale for texts up to [SCALE_WITH_SHORT_LINES].
 */
private val usualTypography: Typography = with(Typography()) {
    copy(
        displayLarge = displayLarge.asGermanTitle(),
        displayMedium = displayMedium.asGermanTitle(),
        displaySmall = displaySmall.asGermanTitle(),
        headlineLarge = headlineLarge.asGermanTitle(),
        headlineMedium = headlineMedium.asGermanTitle(),
        headlineSmall = headlineSmall.asGermanTitle(),
        titleLarge = titleLarge.asGermanTitle(),
        titleMedium = titleMedium.asGermanTitle(),
        titleSmall = titleSmall.asGermanTitle(),
        bodyLarge = bodyLarge.copy(localeList = germanLocaleList),
        bodyMedium = bodyMedium.copy(localeList = germanLocaleList),
        bodySmall = bodySmall.copy(localeList = germanLocaleList),
        labelLarge = labelLarge.asGermanTitle(),
        labelMedium = labelMedium.asGermanTitle(),
        labelSmall = labelSmall.asGermanTitle(),
    )
}

/**
 * The type scale for larger texts, which also divides the words of
 * running text.
 */
private val shortLineTypography: Typography = with(usualTypography) {
    copy(
        bodyLarge = bodyLarge.copy(hyphens = Hyphens.Auto),
        bodyMedium = bodyMedium.copy(hyphens = Hyphens.Auto),
        bodySmall = bodySmall.copy(hyphens = Hyphens.Auto),
    )
}

/**
 * The Material type scale for German texts (AGENTS.md §4.3).
 *
 * German has long words, and Android breaks a word that is longer than
 * its line anywhere and without a hyphen. Titles and labels therefore
 * divide their words with a hyphen. Running text only does so when the
 * text is very large, because hyphens make it harder to read. Texts that
 * are larger than the device itself allows grow evenly.
 *
 * @param fontScale how much larger than normal the text is.
 */
internal fun brandTypography(fontScale: Float): Typography {
    val typography = if (hasShortLines(fontScale)) shortLineTypography else usualTypography
    return typography.growingEvenly(fontScale)
}

/**
 * Whether the text is so large at [fontScale] that long German words need
 * all the width that a phone has.
 */
internal fun hasShortLines(fontScale: Float): Boolean = fontScale >= SCALE_WITH_SHORT_LINES

/**
 * This style for a title or a label of a few words: long words are divided
 * with a hyphen, and the lines become about equally long.
 */
internal fun TextStyle.asGermanTitle(): TextStyle = copy(
    localeList = germanLocaleList,
    hyphens = Hyphens.Auto,
    lineBreak = LineBreak.Heading,
)
