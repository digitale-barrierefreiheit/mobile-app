package org.digitale_barrierefreiheit.mobile.app.core.theming

import android.app.UiModeManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * The contrast of a device on which nobody has asked for more.
 */
private const val STANDARD_CONTRAST = 0.0f

/**
 * Whether the person has asked the device for more contrast (FR-07,
 * AGENTS.md §4.2).
 *
 * Android offers this setting since version 14; earlier versions always
 * report false.
 */
@Composable
internal fun deviceWantsMoreContrast(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        observedDeviceContrast() > STANDARD_CONTRAST

/**
 * The contrast that is set on the device, also when it changes while the
 * app is open.
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
private fun observedDeviceContrast(): Float {
    val context = LocalContext.current
    val uiModeManager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var contrast by remember(uiModeManager) {
        mutableFloatStateOf(uiModeManager?.contrast ?: STANDARD_CONTRAST)
    }
    DisposableEffect(uiModeManager) {
        val contrastListener = UiModeManager.ContrastChangeListener { contrast = it }
        uiModeManager?.addContrastChangeListener(context.mainExecutor, contrastListener)
        onDispose { uiModeManager?.removeContrastChangeListener(contrastListener) }
    }
    return contrast
}
