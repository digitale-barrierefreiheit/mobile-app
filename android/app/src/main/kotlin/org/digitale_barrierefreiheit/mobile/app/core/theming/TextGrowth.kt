package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit

/**
 * The largest text that Android offers in its settings: 200 %.
 */
private const val LARGEST_DEVICE_SCALE = 2.0f

/**
 * These text styles for texts that are [fontScale] times as large as usual
 * (AGENTS.md §4.3).
 *
 * Android lets headings grow less than small text, so long words still fit
 * at 200 %. It knows no larger texts, but the text size of the app makes
 * them possible. Compose then enlarges all sizes alike, and headings
 * suddenly become much larger from one step to the next. In these styles,
 * every text grows evenly from its size at 200 %.
 */
internal fun Typography.growingEvenly(fontScale: Float): Typography =
    if (fontScale > LARGEST_DEVICE_SCALE) withEveryStyle { it.growingEvenly(fontScale) } else this

/**
 * These text styles after [change] was applied to every single one.
 */
private fun Typography.withEveryStyle(change: (TextStyle) -> TextStyle): Typography = copy(
    displayLarge = change(displayLarge),
    displayMedium = change(displayMedium),
    displaySmall = change(displaySmall),
    headlineLarge = change(headlineLarge),
    headlineMedium = change(headlineMedium),
    headlineSmall = change(headlineSmall),
    titleLarge = change(titleLarge),
    titleMedium = change(titleMedium),
    titleSmall = change(titleSmall),
    bodyLarge = change(bodyLarge),
    bodyMedium = change(bodyMedium),
    bodySmall = change(bodySmall),
    labelLarge = change(labelLarge),
    labelMedium = change(labelMedium),
    labelSmall = change(labelSmall),
)

/**
 * This style with a size that grows evenly, and with lines that keep their
 * distance in relation to it.
 */
private fun TextStyle.growingEvenly(fontScale: Float): TextStyle {
    val evenSize = fontSize.growingEvenly(fontScale)
    return copy(
        fontSize = evenSize,
        lineHeight = lineHeight * (evenSize.value / fontSize.value),
    )
}

/**
 * The font size that gives a text the wanted size on the screen.
 *
 * A text only takes the scale from its surroundings and converts its size
 * by itself. This is therefore the exact way back of that conversion.
 */
private fun TextUnit.growingEvenly(fontScale: Float): TextUnit {
    val sizeOnTheDevice = with(textDensity(LARGEST_DEVICE_SCALE)) { toDp() }
    val sizeOnTheScreen = sizeOnTheDevice * (fontScale / LARGEST_DEVICE_SCALE)
    return with(textDensity(fontScale)) { sizeOnTheScreen.toSp() }
}

/**
 * How Compose converts text sizes at [fontScale]. The pixels of the screen
 * do not matter for that.
 */
private fun textDensity(fontScale: Float): Density =
    Density(density = 1.0f, fontScale = fontScale)
