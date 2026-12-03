package org.digitale_barrierefreiheit.mobile.app.presentation.components

/**
 * One selectable appearance option rendered as a row (FR-02, FR-05).
 *
 * [identifier] addresses the option in the UI state, [title] and
 * [description] are the already-localized German texts.
 */
data class AppearanceOption(
    val identifier: String,
    val title: String,
    val description: String = "",
)