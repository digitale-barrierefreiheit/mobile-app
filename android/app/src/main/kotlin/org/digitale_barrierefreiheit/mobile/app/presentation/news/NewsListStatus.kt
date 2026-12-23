package org.digitale_barrierefreiheit.mobile.app.presentation.news

/**
 * What is happening with the content of the news list (FR-04, D-24, D-42).
 *
 * Exactly one status applies at any time, and the list tells every status
 * except [UpToDate] in words (FR-07).
 */
enum class NewsListStatus {

    /** The content is loading for the first time or again after a failure. */
    Loading,

    /** Nothing could be loaded, and there is no earlier content. */
    LoadFailed,

    /** The list shows what the feed delivered; there is nothing to say. */
    UpToDate,

    /** The content is loading anew while the list stays readable. */
    Refreshing,

    /** The person has asked for new content, and the feed has delivered. */
    Refreshed,

    /** The feed has not delivered, so the list shows earlier content. */
    LastKnownState,
}
