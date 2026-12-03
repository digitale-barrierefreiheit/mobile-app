package org.digitale_barrierefreiheit.mobile.app.core.theming

import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel.SystemDefault

/**
 * Maps the user's [TextSizeLevel] to the app-level font scale factor
 * (AGENTS.md §4.3).
 *
 * The factor is multiplied on top of the system font scale — it never
 * replaces it. [SystemDefault] means factor 1.0, i.e. the system decides.
 */
object TextSizeConfiguration {

    /** App-level factor for [TextSizeLevel.Small] (Klein). */
    private const val SMALL_FACTOR = 0.85f

    /** App-level factor for [TextSizeLevel.Normal]. */
    private const val NORMAL_FACTOR = 1.0f

    /** App-level factor for [TextSizeLevel.Large] (Groß). */
    private const val LARGE_FACTOR = 1.15f

    /** App-level factor for [TextSizeLevel.ExtraLarge] (Sehr groß). */
    private const val EXTRA_LARGE_FACTOR = 1.30f

    /** App-level factor for [TextSizeLevel.ExtraExtraLarge] (Extra groß). */
    private const val EXTRA_EXTRA_LARGE_FACTOR = 1.45f

    /**
     * The app-level font scale factor for [textSizeLevel].
     */
    fun fontScaleFactor(textSizeLevel: TextSizeLevel): Float = when (textSizeLevel) {
        SystemDefault -> NORMAL_FACTOR
        TextSizeLevel.Small -> SMALL_FACTOR
        TextSizeLevel.Normal -> NORMAL_FACTOR
        TextSizeLevel.Large -> LARGE_FACTOR
        TextSizeLevel.ExtraLarge -> EXTRA_LARGE_FACTOR
        TextSizeLevel.ExtraExtraLarge -> EXTRA_EXTRA_LARGE_FACTOR
    }
}
