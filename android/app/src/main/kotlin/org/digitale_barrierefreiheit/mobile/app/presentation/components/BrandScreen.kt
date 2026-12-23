package org.digitale_barrierefreiheit.mobile.app.presentation.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * The least window height, measured in the size of its text, that leaves
 * enough room for the content between bars that stay in place.
 */
private val minimumHeightForFixedBars = 480.dp

/**
 * The frame of every screen: a top bar, the scrolling content and, where
 * a screen has them, actions below it.
 *
 * The bars stay in place as long as the window has room for them. With
 * very large text, or on a phone held sideways, they would leave hardly
 * any room for the content, so they scroll with it there (AC-02b, FR-07).
 * The content keeps its place in the composition when this changes, so a
 * screen reader keeps its focus while a person tries out text sizes.
 *
 * @param spokenTitle what a screen reader says when the screen opens.
 * @param topBar the bar above the content.
 * @param bottomBar the actions below the content.
 * @param scrollState the scroll position of the content.
 * @param scrollFrame surrounds the scrolling part, for example with the
 *   gesture that refreshes the content.
 * @param content the elements of the screen, one below the other.
 */
@Composable
fun BrandScreen(
    spokenTitle: String,
    topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    scrollState: ScrollState = rememberScrollState(),
    scrollFrame: @Composable (@Composable () -> Unit) -> Unit = { scrollingPart -> scrollingPart() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val hasFixedBars = hasRoomForFixedBars()
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .semantics { paneTitle = spokenTitle },
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (hasFixedBars) topBar()
            Box(modifier = Modifier.weight(1f)) {
                scrollFrame {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                    ) {
                        if (!hasFixedBars) topBar()
                        ScreenContent(content)
                        if (!hasFixedBars) bottomBar()
                    }
                }
            }
            if (hasFixedBars) bottomBar()
        }
    }
}

/**
 * The elements of a screen with the same margins and distances everywhere.
 */
@Composable
private fun ScreenContent(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

/**
 * Whether the window is high enough for bars that stay in place, measured
 * in the text size that the person has chosen.
 */
@Composable
private fun hasRoomForFixedBars(): Boolean {
    val windowHeight = LocalWindowInfo.current.containerDpSize.height
    return windowHeight / LocalDensity.current.fontScale >= minimumHeightForFixedBars
}
