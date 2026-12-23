package org.digitale_barrierefreiheit.mobile.app.core

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * The language of the app (AGENTS.md §1, §2.3, D-52).
 *
 * All texts of the app are German, whatever language the device uses.
 * Screen readers take the language of a window from its configuration, so
 * a device set to English would read the German texts with an English
 * voice, which nobody can understand.
 */
object GermanLanguage {

    /**
     * The value of a text scale that a configuration leaves to the device.
     *
     * Android 7 would otherwise reset the text size of the person to
     * 100 % together with the language.
     */
    private const val TEXT_SCALE_OF_THE_DEVICE = 0.0f

    /**
     * Returns [context] with German as its language.
     *
     * A device that already uses German keeps its own variety, for example
     * the one of Austria or Switzerland, and with it its own voice.
     */
    fun applyTo(context: Context): Context {
        val deviceLanguage = context.resources.configuration.locales[0].language
        if (deviceLanguage == Locale.GERMAN.language) return context
        val germanConfiguration = Configuration().apply {
            fontScale = TEXT_SCALE_OF_THE_DEVICE
            setLocale(Locale.GERMANY)
        }
        return context.createConfigurationContext(germanConfiguration)
    }
}
