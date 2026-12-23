package org.digitale_barrierefreiheit.mobile.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen
import org.digitale_barrierefreiheit.mobile.app.core.GermanLanguage
import org.digitale_barrierefreiheit.mobile.app.core.theming.BrandTheme
import org.digitale_barrierefreiheit.mobile.app.presentation.app.RootScreen

/**
 * The single activity of the app.
 *
 * Installs the official splash screen (FR-01) and composes the root
 * screen inside the brand theme. The navigation state machine takes over
 * after the splash phase.
 */
class MainActivity : ComponentActivity() {

    /**
     * Sets German as the language of the window, so screen readers read
     * the German texts with a German voice on every device (FR-07, D-52).
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(GermanLanguage.applyTo(newBase))
    }

    /**
     * Handles the system window and installs the splash screen.
     *
     * [savedInstanceState] is the standard Android restore bundle.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen: SplashScreen = SplashBridge.install(this)
        super.onCreate(savedInstanceState)
        val appDependencies =
            (application as DigitaleBarrierefreiheitApplication).dependencies
        splashScreen.setKeepOnScreenCondition { false }
        setContent {
            BrandTheme {
                RootScreen(appDependencies = appDependencies)
            }
        }
    }
}
