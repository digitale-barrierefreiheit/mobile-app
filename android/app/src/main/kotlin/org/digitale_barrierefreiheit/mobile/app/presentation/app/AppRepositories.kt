package org.digitale_barrierefreiheit.mobile.app.presentation.app

import org.digitale_barrierefreiheit.mobile.app.domain.repository.AppearanceSettingsRepository
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NewsRepository
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationConsentStateRepository
import org.digitale_barrierefreiheit.mobile.app.domain.repository.NotificationPermissionRepository

/**
 * The repositories from which the screens of the app take their data
 * (AGENTS.md §5.1).
 *
 * [AppDependencies] provides the real ones. A test can start the whole app
 * with others, without network and storage.
 */
interface AppRepositories {

    /** Appearance preferences and onboarding flag (FR-06). */
    val appearanceSettingsRepository: AppearanceSettingsRepository

    /** The user's notification consent decision (FR-03, FR-06). */
    val notificationConsentStateRepository: NotificationConsentStateRepository

    /** The news of the association (FR-04, D-21). */
    val newsRepository: NewsRepository

    /** Push-notification permission state from the system (FR-03). */
    val notificationPermissionRepository: NotificationPermissionRepository
}
