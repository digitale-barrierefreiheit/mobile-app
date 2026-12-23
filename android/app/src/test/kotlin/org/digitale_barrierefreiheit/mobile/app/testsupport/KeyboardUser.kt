package org.digitale_barrierefreiheit.mobile.app.testsupport

import androidx.compose.runtime.Composable
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.platform.app.InstrumentationRegistry

/**
 * A person who can use a keyboard instead of a finger (FR-07).
 *
 * @param composeRule the test that shows the screens.
 */
@OptIn(ExperimentalTestApi::class)
class KeyboardUser(private val composeRule: ComposeContentTestRule) {

    /** Knows whether the person uses a finger or a keyboard. */
    private lateinit var inputModeManager: InputModeManager

    /** Shows [content]; the person has not pressed a key yet. */
    fun opens(content: @Composable () -> Unit) {
        composeRule.setContent {
            inputModeManager = LocalInputModeManager.current
            content()
        }
    }

    /**
     * Tells the device that the person takes the keyboard.
     *
     * Android notices this by itself when the first key is pressed. The
     * simulated device does not.
     */
    fun takesKeyboard() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        composeRule.runOnIdle { inputModeManager.requestInputMode(InputMode.Keyboard) }
        composeRule.waitForIdle()
    }

    /** Presses [key], several [times] if needed. */
    fun presses(key: Key, times: Int = 1) {
        repeat(times) {
            composeRule.onRoot().performKeyInput { pressKey(key) }
            composeRule.waitForIdle()
        }
    }
}
