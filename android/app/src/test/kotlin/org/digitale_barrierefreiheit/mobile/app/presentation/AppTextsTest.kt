package org.digitale_barrierefreiheit.mobile.app.presentation

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.digitale_barrierefreiheit.mobile.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Specification of the wording that all texts of the app share (D-60).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "de-rDE")
class AppTextsTest {

    @Test
    fun should_address_people_with_du_in_every_text() {
        val texts = appTexts()
        assertTrue("The texts were not found.", texts.containsKey("app_name"))
        assertEquals(
            emptyMap<String, String>(),
            texts.filterValues { text -> FORMAL_ADDRESS.containsMatchIn(text) },
        )
    }

    /** Every text of the app by its name. */
    private fun appTexts(): Map<String, String> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return R.string::class.java.fields.associate { field ->
            field.name to context.getString(field.getInt(null))
        }
    }

    private companion object {

        /** The words with which German texts address people formally. */
        val FORMAL_ADDRESS = Regex("""\b(Sie|Ihnen|Ihre?[mnrs]?)\b""")
    }
}
