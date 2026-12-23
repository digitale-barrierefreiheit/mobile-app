package org.digitale_barrierefreiheit.mobile.app.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Hands an address over to the app of the device that can open it
 * (AGENTS.md §10): websites to the browser (D-02), mail addresses to the
 * mail app and phone numbers to the phone app.
 *
 * Nothing is sent and nobody is called without a further action of the
 * person in that other app (D-51).
 */
internal object ExternalAddressOpener {

    /** The start of a mail address, as in `mailto:verein@example.org`. */
    private const val MAIL_SCHEME = "mailto"

    /** The start of a phone number, as in `tel:+499111234`. */
    private const val PHONE_SCHEME = "tel"

    /**
     * Opens [address] in another app.
     *
     * @return true when the device has an app for the address, false when
     *   it has none, so the screen can say what to do instead
     *   (AGENTS.md §8).
     */
    fun open(context: Context, address: String): Boolean =
        try {
            context.startActivity(createIntent(address))
            true
        } catch (noSuitableApp: ActivityNotFoundException) {
            false
        }

    /**
     * The request to the device that fits the kind of [address].
     */
    fun createIntent(address: String): Intent {
        val uri = address.toUri()
        val action = when (uri.scheme) {
            MAIL_SCHEME -> Intent.ACTION_SENDTO
            PHONE_SCHEME -> Intent.ACTION_DIAL
            else -> Intent.ACTION_VIEW
        }
        return Intent(action, uri)
    }
}
