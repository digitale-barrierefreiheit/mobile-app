package org.digitale_barrierefreiheit.mobile.app.core.theming

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.digitale_barrierefreiheit.mobile.app.testsupport.DeviceFontScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Specification of the text scaling at the largest text of the device
 * (FR-07, AGENTS.md §4.3): the app adds its own factor to what the device
 * does and changes nothing else about it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp")
class AppTextDensityTest {

    /** Sets the text of the device to 200 %. */
    @get:Rule
    val deviceFontScale = DeviceFontScale(DeviceFontScale.LARGEST)

    /** The scaling that Android itself applies at 200 %. */
    private val deviceDensity: Density by lazy { Density(RuntimeEnvironment.getApplication()) }

    /** The same with the factor of the setting „Extra groß“ on top. */
    private val appTextDensity: Density by lazy {
        AppTextDensity(deviceDensity = deviceDensity, appFontScale = 1.45f)
    }

    @Test
    fun should_enlarge_headings_less_than_small_text_as_the_device_does() {
        assertTrue(growth(28.sp) < growth(12.sp))
    }

    @Test
    fun should_multiply_the_text_size_of_the_device_with_the_factor_of_the_app() {
        listOf(12.sp, 16.sp, 28.sp).forEach { textSize ->
            val deviceSize = with(deviceDensity) { textSize.toDp() }.value
            val appSize = with(appTextDensity) { textSize.toDp() }.value
            assertEquals(deviceSize * 1.45f, appSize, 0.01f)
        }
        assertEquals(DeviceFontScale.LARGEST * 1.45f, appTextDensity.fontScale, 0.001f)
    }

    @Test
    fun should_convert_a_size_on_the_screen_back_into_the_same_text_size() {
        val textSize = with(appTextDensity) { 40.dp.toSp() }
        assertEquals(40.0f, with(appTextDensity) { textSize.toDp() }.value, 0.01f)
    }

    /** How many times larger than normal a text of [textSize] becomes. */
    private fun growth(textSize: TextUnit): Float =
        with(appTextDensity) { textSize.toDp() }.value / textSize.value
}
