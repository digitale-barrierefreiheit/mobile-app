package org.digitale_barrierefreiheit.mobile.app.domain.model

/**
 * A failure while loading the news content from the feed (FR-04, D-21).
 *
 * The error is explicit and typed (AGENTS.md §8). The presentation maps
 * both outcomes onto the same user-visible state (error text plus
 * retry action), because the user's action is the same in both cases.
 */
sealed class NewsLoadError(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /** The feed was unreachable (network, timeout or HTTP error). */
    class FeedUnreachable(cause: Throwable? = null) :
        NewsLoadError("The feed was unreachable.", cause)

    /** The feed content could not be evaluated (unreadable bytes,
     * invalid document or no usable items). */
    object InvalidFeedContent :
        NewsLoadError("The feed content could not be evaluated.")
}
