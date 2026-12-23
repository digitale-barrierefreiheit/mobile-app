package org.digitale_barrierefreiheit.mobile.app.core

import android.content.Context
import org.digitale_barrierefreiheit.mobile.app.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Specification of the language that screen readers use for the app
 * (FR-07, AGENTS.md §2.3).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 34])
class GermanLanguageTest {

    /** The context of the app with the settings of the device. */
    private val deviceContext: Context get() = RuntimeEnvironment.getApplication()

    @Test
    @Config(qualifiers = "en-rUS")
    fun should_use_german_on_a_device_with_another_language() {
        assertEquals("de-DE", languageOf(GermanLanguage.applyTo(deviceContext)))
    }

    @Test
    @Config(qualifiers = "de-rAT")
    fun should_keep_the_german_of_the_device_with_its_own_voice() {
        assertSame(deviceContext, GermanLanguage.applyTo(deviceContext))
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun should_keep_the_text_size_of_the_device() {
        RuntimeEnvironment.setFontScale(1.3f)
        val fontScale = GermanLanguage.applyTo(deviceContext).resources.configuration.fontScale
        assertEquals(1.3f, fontScale, 0.001f)
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun should_open_the_app_window_in_german() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).get()
        assertEquals("de-DE", languageOf(activity))
    }

    /** The first language of [context], for example „de-DE“. */
    private fun languageOf(context: Context): String =
        context.resources.configuration.locales[0].toLanguageTag()
}
