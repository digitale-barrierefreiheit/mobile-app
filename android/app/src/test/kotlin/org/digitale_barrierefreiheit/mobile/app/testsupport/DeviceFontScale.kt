package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment

/**
 * Sets the text size of the simulated device before the activity starts
 * (FR-07, AGENTS.md §4.3).
 *
 * The rule has to surround the Compose rule, because the activity reads
 * the text size when it starts.
 */
class DeviceFontScale(private val fontScale: Float) : ExternalResource() {

    override fun before() {
        RuntimeEnvironment.setFontScale(fontScale)
    }

    override fun after() {
        RuntimeEnvironment.setFontScale(1.0f)
    }

    companion object {

        /** The largest text that Android offers in its settings: 200 %. */
        const val LARGEST = 2.0f
    }
}
