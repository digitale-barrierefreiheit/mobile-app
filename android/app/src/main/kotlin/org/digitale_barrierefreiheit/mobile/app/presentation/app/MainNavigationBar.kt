package org.digitale_barrierefreiheit.mobile.app.presentation.app

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.core.theming.LocalBrandBorder

/**
 * The smallest size of a label, which it only takes when the text of the
 * device is so large that the word does not fit otherwise.
 */
private val smallestLabelSize = 12.dp

/**
 * The navigation bar with the two sections of the app (FR-04, FR-05,
 * AGENTS.md §4.4).
 *
 * The selected section is recognizable without color: a filled shape lies
 * behind its symbol and its label is bold (AGENTS.md §7.5).
 */
@Composable
internal fun MainNavigationBar(
    selectedSection: MainSection,
    onSectionSelected: (MainSection) -> Unit,
) {
    Column {
        LocalBrandBorder.current?.let { border ->
            HorizontalDivider(
                thickness = border.width,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        NavigationBar {
            MainSection.entries.forEach { section ->
                NavigationBarItem(
                    selected = section == selectedSection,
                    onClick = { onSectionSelected(section) },
                    icon = { Icon(imageVector = sectionIcon(section), contentDescription = null) },
                    label = {
                        SectionLabel(section = section, isSelected = section == selectedSection)
                    },
                    colors = sectionColors(),
                )
            }
        }
    }
}

/**
 * The name of a section on one line.
 *
 * Very large text would break the words „Nachrichten“ and „Einstellungen“
 * in the middle, so the label only grows as far as the word fits.
 */
@Composable
private fun SectionLabel(section: MainSection, isSelected: Boolean) {
    val largestSize = MaterialTheme.typography.labelMedium.fontSize
    val smallestSize = with(LocalDensity.current) { smallestLabelSize.toSp() }
    Text(
        text = stringResource(id = sectionTitle(section)),
        modifier = Modifier.padding(horizontal = 4.dp),
        fontWeight = if (isSelected) FontWeight.Bold else null,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(
            minFontSize = if (smallestSize < largestSize) smallestSize else largestSize,
            maxFontSize = largestSize,
        ),
    )
}

/**
 * The colors of the sections, all with at least 4.5:1 to the bar
 * (AGENTS.md §4.1).
 */
@Composable
private fun sectionColors(): NavigationBarItemColors {
    val colorScheme = MaterialTheme.colorScheme
    return NavigationBarItemDefaults.colors(
        selectedIconColor = colorScheme.onPrimary,
        selectedTextColor = colorScheme.onSurface,
        indicatorColor = colorScheme.primary,
        unselectedIconColor = colorScheme.onSurfaceVariant,
        unselectedTextColor = colorScheme.onSurfaceVariant,
    )
}

/** The text resource with the name of [section]. */
@StringRes
private fun sectionTitle(section: MainSection): Int =
    when (section) {
        MainSection.News -> R.string.news_tab
        MainSection.Settings -> R.string.settings_tab
    }

/** The symbol of [section]. */
private fun sectionIcon(section: MainSection): ImageVector =
    when (section) {
        MainSection.News -> Icons.Outlined.Newspaper
        MainSection.Settings -> Icons.Outlined.Settings
    }
