package org.digitale_barrierefreiheit.mobile.app.testsupport

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeProvider
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.SemanticsNodeInteraction

/**
 * One element of the screen as a service such as TalkBack or Switch
 * Access receives it (FR-07).
 *
 * The Compose test API checks the semantics that the app declares. This
 * class asks the Android accessibility interface instead, so a test sees
 * an element that looks fine but cannot be operated by a service. Android
 * only offers what is on the screen, so a test has to scroll there first.
 */
class AssistiveTechnologyNode private constructor(
    private val provider: AccessibilityNodeProvider,
    private val virtualViewIdentifier: Int,
) {

    /** The current description of the element for the service. */
    private val information: AccessibilityNodeInfo
        get() = checkNotNull(provider.createAccessibilityNodeInfo(virtualViewIdentifier)) {
            "assistive technology does not receive this element"
        }

    /**
     * The parts of the element at which a service does not stop, so it
     * speaks them together with the element itself.
     */
    private val spokenParts: List<AssistiveTechnologyNode>
        get() = childIdentifiers(information)
            .mapNotNull { find(provider, it) }
            .filterNot { it.isSeparateStop }

    /** Whether a service stops at this element on its way through the screen. */
    private val isSeparateStop: Boolean
        get() = information.run { isScreenReaderFocusable || isClickable || isFocusable }

    /** The label that replaces the visible words, if there is one. */
    val label: String get() = information.contentDescription?.toString().orEmpty()

    /**
     * The words that the service speaks for the element: its label or its
     * text, followed by those of its parts.
     */
    val text: String
        get() {
            val ownWords = label.ifEmpty { information.text?.toString().orEmpty() }
            return (listOf(ownWords) + spokenParts.map { it.text })
                .filter { it.isNotEmpty() }
                .joinToString()
        }

    /** The words for the state, for example whether an option is selected. */
    val stateDescription: String get() = information.stateDescription?.toString().orEmpty()

    /**
     * The Android control that the service names as the role of the
     * element; Compose puts it into a part of its own.
     */
    val controlName: String
        get() = (listOf(information) + spokenParts.map { it.information })
            .map { it.className?.toString().orEmpty().substringAfterLast('.') }
            .firstOrNull { it !in controlsWithoutRole }
            .orEmpty()

    /** Whether the service can press the element. */
    val isPressable: Boolean
        get() = information.actionList.any { it.id == AccessibilityNodeInfo.ACTION_CLICK }

    /** What the service says about pressing the element, for example „Öffnen“. */
    val pressLabel: String
        get() = information.actionList
            .firstOrNull { it.id == AccessibilityNodeInfo.ACTION_CLICK }
            ?.label?.toString().orEmpty()

    /** Whether the service offers the element as a heading. */
    val isHeading: Boolean get() = information.isHeading

    /** Whether the service reports the element as checked. */
    val isChecked: Boolean get() = information.isChecked

    /**
     * Whether a screen reader speaks the words of the element by itself
     * as soon as they change.
     */
    val isSpokenWhenChanged: Boolean
        get() = information.liveRegion != View.ACCESSIBILITY_LIVE_REGION_NONE

    /** The title of the screen that starts at this element, if there is one. */
    val screenTitle: String get() = information.paneTitle?.toString().orEmpty()

    /**
     * Presses the element the way a service does it, without any touch.
     *
     * @return whether the app accepted the action.
     */
    fun press(): Boolean =
        provider.performAction(virtualViewIdentifier, AccessibilityNodeInfo.ACTION_CLICK, null)

    companion object {

        /** The controls that stand for any element and say nothing about it. */
        private val controlsWithoutRole = setOf("", "View", "TextView")

        /** The place of the element in the number that identifies a child. */
        private const val VIRTUAL_IDENTIFIER_POSITION = 32

        /**
         * The element with [virtualViewIdentifier]; null when services do
         * not receive it, for example because it is not on the screen.
         */
        fun find(
            provider: AccessibilityNodeProvider,
            virtualViewIdentifier: Int,
        ): AssistiveTechnologyNode? =
            provider.createAccessibilityNodeInfo(virtualViewIdentifier)
                ?.let { AssistiveTechnologyNode(provider, virtualViewIdentifier) }

        /**
         * The identifiers of the elements inside [information].
         *
         * A service asks the system for them. A test has no connection to
         * the system, so it reads them where the system does.
         */
        private fun childIdentifiers(information: AccessibilityNodeInfo): List<Int> {
            val readChild = AccessibilityNodeInfo::class.java
                .getDeclaredMethod("getChildId", Int::class.javaPrimitiveType)
                .apply { isAccessible = true }
            return (0 until information.childCount).map { index ->
                (readChild.invoke(information, index) as Long shr VIRTUAL_IDENTIFIER_POSITION).toInt()
            }
        }
    }
}

/**
 * The element of this interaction as assistive technology receives it.
 */
fun SemanticsNodeInteraction.asAssistiveTechnologyNode(): AssistiveTechnologyNode {
    val semanticsNode = fetchSemanticsNode()
    val composeView: View = (semanticsNode.root as ViewRootForTest).view
    return checkNotNull(
        AssistiveTechnologyNode.find(composeView.accessibilityNodeProvider, semanticsNode.id),
    ) { "assistive technology does not receive this element" }
}
