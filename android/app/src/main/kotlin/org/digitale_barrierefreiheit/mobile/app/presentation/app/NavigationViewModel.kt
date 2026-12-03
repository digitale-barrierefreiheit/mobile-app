package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * View model that owns the app-wide [AppNavigationState] (AGENTS.md §5.1).
 *
 * Holding the state machine in a ViewModel keeps it alive across
 * configuration changes (rotation, font-scale changes), so the user's
 * position — active tab, open news detail — survives recreation of the
 * UI instead of resetting to the news list.
 */
class NavigationViewModel : ViewModel() {

    /** The single navigation state machine of the app. */
    val navigationState: AppNavigationState = AppNavigationState()

    companion object {

        /**
         * Creates a [ViewModelProvider.Factory] for [NavigationViewModel].
         */
        fun createFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NavigationViewModel() as T
                }
            }
    }
}
