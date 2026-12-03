package org.digitale_barrierefreiheit.mobile.app.presentation.news

/**
 * Shortens a news body for the list row (FR-04, D-21).
 *
 * The feed carries the full body per item; the list shows a shortened
 * form (teaser) that ends at a word boundary, so rows stay comparable
 * in length. The detail screen always shows the full body.
 */
internal object NewsTeaserText {

    /** The maximum number of characters a teaser may use. */
    private const val MAXIMUM_TEASER_LENGTH = 200

    /** The marker appended when the teaser is cut. */
    private const val TRUNCATION_MARKER = " …"

    /**
     * The teaser of a news body (FR-04).
     *
     * @param body The full German body text.
     * @return The body, or the shortened form with a trailing marker
     *   when it is longer than the limit.
     */
    fun teaser(body: String): String {
        val trimmedBody = body.trim()
        if (trimmedBody.length <= MAXIMUM_TEASER_LENGTH) return trimmedBody
        val markerLength = TRUNCATION_MARKER.length
        var cutPosition = MAXIMUM_TEASER_LENGTH - markerLength
        while (cutPosition > 0 && !trimmedBody[cutPosition].isWhitespace()) {
            cutPosition -= 1
        }
        if (cutPosition == 0) {
            return trimmedBody.substring(0, MAXIMUM_TEASER_LENGTH - markerLength) + TRUNCATION_MARKER
        }
        return trimmedBody.substring(0, cutPosition).trimEnd() + TRUNCATION_MARKER
    }
}