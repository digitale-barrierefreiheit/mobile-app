package org.digitale_barrierefreiheit.mobile.app.domain.model

import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode.SystemDefault
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel.SystemDefault as TextSizeSystemDefault
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle.Normal

/**
 * The user's appearance preferences (FR-02, FR-05).
 *
 * An immutable value; changes are always made by creating a new instance.
 * [default] is the preselection used by onboarding (AGENTS.md §3, FR-02).
 */
data class AppearanceSettings(
    val colorSchemeMode: ColorSchemeMode = SystemDefault,
    val textSizeLevel: TextSizeLevel = TextSizeSystemDefault,
    val visualStyle: VisualStyle = Normal,
) {

    companion object {

        /** Appearance preferences before the user has made any choice. */
        val default: AppearanceSettings = AppearanceSettings()
    }
}
