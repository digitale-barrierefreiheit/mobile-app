package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import org.digitale_barrierefreiheit.mobile.app.testsupport.stylesOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Specification of the text styles for German texts (AGENTS.md §4.3,
 * §7.2, D-59).
 */
class GermanTypographyTest {

    /** Some text styles, as they come from a theme. */
    private val themeStyles = Typography()

    @Test
    fun `should divide words after German rules in every text`() {
        stylesOf(themeStyles.forGermanTexts()).forEach { style ->
            assertEquals(Hyphens.Auto, style.hyphens)
            assertEquals(LocaleList("de"), style.localeList)
        }
    }

    @Test
    fun `should fill lines one after the other so that short words stay whole`() {
        stylesOf(themeStyles.forGermanTexts())
            .forEach { assertEquals(LineBreak.Simple, it.lineBreak) }
    }

    @Test
    fun `should keep everything else as the theme has it`() {
        val germanStyles = stylesOf(themeStyles.forGermanTexts())
        stylesOf(themeStyles).zip(germanStyles).forEach { (themeStyle, germanStyle) ->
            val restored = germanStyle.copy(
                localeList = themeStyle.localeList,
                hyphens = themeStyle.hyphens,
                lineBreak = themeStyle.lineBreak,
            )
            assertEquals(themeStyle, restored)
        }
    }
}
