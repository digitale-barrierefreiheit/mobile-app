package org.digitale_barrierefreiheit.mobile.app.testsupport

import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.presentation.app.AppRepositories

/**
 * What the whole app needs to start in a test, without network and
 * storage.
 *
 * @param storedSettings what the person has chosen before.
 */
class FakeAppRepositories(
    storedSettings: AppearanceSettings = AppearanceSettings.default,
) : AppRepositories {

    override val appearanceSettingsRepository = FakeAppearanceSettingsRepository(storedSettings)

    override val notificationConsentStateRepository = FakeNotificationConsentStateRepository()

    override val newsRepository = FakeNewsRepository(listOf(sampleNewsArticle(title = "Stammtisch in Nürnberg")))

    override val notificationPermissionRepository = FakeNotificationPermissionRepository()
}
