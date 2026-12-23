package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

/**
 * The text scaling of the device with the app's own factor on top
 * (AGENTS.md §4.3).
 *
 * Headings grow less than small text when the text of the device is
 * enlarged, so long words still fit at 200 %. Compose only knows how much
 * less up to 200 %. With the factor of the app on top the scale can be
 * higher, and headings would suddenly become twice as high. This class
 * therefore leaves the conversion to the device and multiplies its
 * result.
 *
 * @param deviceDensity the scaling that the person has set on the device.
 * @param appFontScale the factor of the app's own text size setting.
 */
internal data class AppTextDensity(
    private val deviceDensity: Density,
    private val appFontScale: Float,
) : Density {

    /** The pixels per dp of the screen, which the app never changes. */
    override val density: Float get() = deviceDensity.density

    /** The text scale of the device multiplied by the factor of the app. */
    override val fontScale: Float get() = deviceDensity.fontScale * appFontScale

    /** Converts a text size into its size on the screen. */
    override fun TextUnit.toDp(): Dp =
        with(deviceDensity) { this@toDp.toDp() } * appFontScale

    /** Converts a size on the screen back into a text size. */
    override fun Dp.toSp(): TextUnit =
        with(deviceDensity) { (this@toSp / appFontScale).toSp() }
}
