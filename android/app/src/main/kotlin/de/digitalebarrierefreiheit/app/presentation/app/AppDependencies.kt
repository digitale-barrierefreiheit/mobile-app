package de.digitalebarrierefreiheit.app.presentation.app

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import de.digitalebarrierefreiheit.app.data.notifications.AndroidNotificationPermissionRepository
import de.digitalebarrierefreiheit.app.data.preferences.AppPreferencesDataStore
import de.digitalebarrierefreiheit.app.data.preferences.DataStoreAppearanceSettingsRepository
import de.digitalebarrierefreiheit.app.data.preferences.DataStoreNewsContentCache
import de.digitalebarrierefreiheit.app.data.preferences.DataStoreNotificationConsentStateRepository
import de.digitalebarrierefreiheit.app.data.rss.RssNewsRepository
import de.digitalebarrierefreiheit.app.domain.repository.AppearanceSettingsRepository
import de.digitalebarrierefreiheit.app.domain.repository.NewsContentCache
import de.digitalebarrierefreiheit.app.domain.repository.NewsRepository
import de.digitalebarrierefreiheit.app.domain.repository.NotificationConsentStateRepository
import de.digitalebarrierefreiheit.app.domain.repository.NotificationPermissionRepository

/**
 * The single composition root of the Android app (AGENTS.md §5.1).
 *
 * Constructs and owns the repository implementations; presentation code
 * receives interfaces, so every layer stays testable in isolation.
 * Deliberately manual — no DI framework (decision D-06).
 */
class AppDependencies(
    private val applicationContext: Context,
) {

    /**
     * The single active DataStore for the app-wide preferences file
     * (FR-03, FR-06). DataStore allows only one active store per file,
     * so the appearance settings and the consent state share this one
     * instance instead of opening the file twice.
     */
    private val appPreferencesDataStore: DataStore<Preferences> by lazy {
        AppPreferencesDataStore.create(applicationContext)
    }

    /** Appearance preferences and onboarding flag, persisted locally (FR-06). */
    val appearanceSettingsRepository: AppearanceSettingsRepository by lazy {
        DataStoreAppearanceSettingsRepository(appPreferencesDataStore)
    }

    /** The user's notification consent decision, persisted locally (FR-03, FR-06). */
    val notificationConsentStateRepository: NotificationConsentStateRepository by lazy {
        DataStoreNotificationConsentStateRepository(appPreferencesDataStore)
    }

    /** Last-known-good news feed content, persisted locally (D-24). */
    val newsContentCache: NewsContentCache by lazy {
        DataStoreNewsContentCache.create(applicationContext)
    }

    /** News content from the association's RSS feed (FR-04, D-21). */
    val newsRepository: NewsRepository by lazy {
        RssNewsRepository(newsContentCache = newsContentCache)
    }

    /** Push-notification permission state from the system (FR-03). */
    val notificationPermissionRepository: NotificationPermissionRepository by lazy {
        AndroidNotificationPermissionRepository(applicationContext)
    }
}
