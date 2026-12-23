package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect

/** How much a pixel has to change before people notice it. */
private const val NOTICEABLE_CONTRAST = 3.0

/** How little a pixel may change before a letter loses its shape. */
private const val HARMLESS_CONTRAST = 1.2

/** The width in pixels of the thinnest frame that people notice. */
private const val LEAST_FRAME_WIDTH = 2

/** The width and height in pixels of a symbol of the app. */
private const val SYMBOL_SIZE = 24

/**
 * Two pictures of the same element: one without the focus and one with it
 * (FR-07, AGENTS.md §7.5).
 *
 * The pictures have one pixel per dp.
 *
 * @param unfocused the element while the focus is somewhere else.
 * @param focused the element while the keyboard has stopped at it.
 */
class FocusPictures(private val unfocused: PixelMap, private val focused: PixelMap) {

    /** The area of the whole element. */
    private val wholeArea = IntRect(0, 0, unfocused.width, unfocused.height)

    /**
     * Whether people see that the element has the focus.
     *
     * WCAG 2.2 says how large a clear sign is (success criterion 2.4.13):
     * at least as many pixels as in a frame of 2 dp change their color by
     * 3:1 or more. Tabs and round buttons show the focus around their
     * symbol instead of around the whole area for the finger, so the frame
     * is as large as the sign itself, and at least as large as a symbol.
     */
    val isFocusClear: Boolean
        get() {
            val sign = pixelsChangedIn(wholeArea, atLeast = NOTICEABLE_CONTRAST)
            val width = extentOf(sign.map { it.x })
            val height = extentOf(sign.map { it.y })
            return minOf(width, height) >= SYMBOL_SIZE &&
                sign.size >= LEAST_FRAME_WIDTH * 2 * (width + height)
        }

    /**
     * Whether the sign for the focus leaves the letters inside [area] as
     * they are.
     */
    fun keepsLettersIn(area: IntRect): Boolean {
        val background = unfocused[area.left, area.top]
        return pixelsChangedIn(area, atLeast = HARMLESS_CONTRAST)
            .none { pixel -> unfocused[pixel.x, pixel.y] != background }
    }

    /**
     * The pixels of [area] that change their color by the contrast
     * [atLeast].
     */
    private fun pixelsChangedIn(area: IntRect, atLeast: Double): List<IntOffset> {
        val visibleArea = area.intersect(wholeArea)
        return (visibleArea.top until visibleArea.bottom).flatMap { y ->
            (visibleArea.left until visibleArea.right)
                .filter { x -> contrastRatio(unfocused[x, y], focused[x, y]) >= atLeast }
                .map { x -> IntOffset(x, y) }
        }
    }

    /** How many pixels lie between the first and the last of [positions]. */
    private fun extentOf(positions: List<Int>): Int =
        if (positions.isEmpty()) 0 else positions.max() - positions.min() + 1
}
