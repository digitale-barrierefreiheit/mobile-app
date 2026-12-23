package org.digitale_barrierefreiheit.mobile.app.presentation.components

import android.content.Context
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.digitale_barrierefreiheit.mobile.app.testsupport.TestActivity

/**
 * Specification of the hand-over to other apps (FR-04, FR-05,
 * AGENTS.md §10): always an app that the person sees, never a mail or a
 * call without them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExternalAddressOpenerTest {

    /** The screen from which an address is opened. */
    private val context: Context by lazy {
        Robolectric.buildActivity(TestActivity::class.java).setup().get()
    }

    @Test
    fun should_open_a_website_in_the_browser() {
        val intent = ExternalAddressOpener.createIntent("https://www.example.org/seite")
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://www.example.org/seite", intent.dataString)
    }

    @Test
    fun should_write_a_mail_in_the_mail_app_without_sending_it() {
        val intent = ExternalAddressOpener.createIntent("mailto:verein@example.org")
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto:verein@example.org", intent.dataString)
    }

    @Test
    fun should_show_a_number_in_the_phone_app_without_calling_it() {
        val intent = ExternalAddressOpener.createIntent("tel:+499111234")
        assertEquals(Intent.ACTION_DIAL, intent.action)
        assertEquals("tel:+499111234", intent.dataString)
    }

    @Test
    fun should_report_when_the_device_has_an_app_for_the_address() {
        assertTrue(ExternalAddressOpener.open(context, "https://www.example.org/"))
    }

    @Test
    fun should_report_when_the_device_has_no_app_for_the_address() {
        shadowOf(RuntimeEnvironment.getApplication()).checkActivities(true)
        assertFalse(ExternalAddressOpener.open(context, "mailto:verein@example.org"))
    }
}
