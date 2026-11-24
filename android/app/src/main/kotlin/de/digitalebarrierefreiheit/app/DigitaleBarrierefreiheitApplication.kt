package de.digitalebarrierefreiheit.app

import android.app.Application
import de.digitalebarrierefreiheit.app.presentation.app.AppDependencies

/**
 * Application class of the „Digitale Barrierefreiheit" app.
 *
 * Owns the app-wide [AppDependencies]; the activity reads them from here.
 */
class DigitaleBarrierefreiheitApplication : Application() {

    /** The app-wide composition root, created once per process. */
    val dependencies: AppDependencies by lazy {
        AppDependencies(applicationContext)
    }
}
