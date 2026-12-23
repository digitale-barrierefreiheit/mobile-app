package org.digitale_barrierefreiheit.mobile.app.testsupport

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowAccessibilityRecord

/**
 * A screen reader that notes what it speaks without being asked (FR-07).
 *
 * TalkBack speaks a change only when the element that reports it is
 * itself a live region and has words. This class follows the same rule,
 * so a message that the app only seems to announce fails the test.
 *
 * It has to be created before the content of [activity] is set, because
 * Compose looks for services when it creates its view.
 */
class SimulatedScreenReader(activity: Activity) {

    /** Everything that was spoken by itself, in order. */
    val spokenMessages = mutableListOf<String>()

    /** Receives every change that Compose reports to services. */
    private val changeListener = object : View.AccessibilityDelegate() {

        override fun onRequestSendAccessibilityEvent(
            host: ViewGroup,
            child: View,
            event: AccessibilityEvent,
        ): Boolean {
            if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) speakSource(event)
            return super.onRequestSendAccessibilityEvent(host, child, event)
        }
    }

    init {
        startService(activity)
        activity.findViewById<ViewGroup>(android.R.id.content).accessibilityDelegate = changeListener
    }

    /**
     * Tells the device that a service with spoken feedback is running.
     */
    private fun startService(activity: Activity) {
        val service = AccessibilityServiceInfo().apply {
            feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN
        }
        shadowOf(activity.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabledAccessibilityServiceList(listOf(service))
            setTouchExplorationEnabled(true)
            setEnabled(true)
        }
    }

    /**
     * Speaks the element that has sent [event] when it is a live region
     * and still on the screen.
     */
    private fun speakSource(event: AccessibilityEvent) {
        val source = Shadow.extract<ShadowAccessibilityRecord>(event)
        val provider = source.sourceRoot?.accessibilityNodeProvider ?: return
        val node = AssistiveTechnologyNode.find(provider, source.virtualDescendantId) ?: return
        if (!node.isSpokenWhenChanged) return
        val words = node.text
        if (words.isNotEmpty() && words != spokenMessages.lastOrNull()) spokenMessages += words
    }
}
