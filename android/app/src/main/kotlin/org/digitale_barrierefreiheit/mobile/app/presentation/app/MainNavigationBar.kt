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
import androidx.compose.ui.unit.dp
import org.digitale_barrierefreiheit.design.DbfTokens
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.ui.theme.DbfTheme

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
 * behind its symbol and its label is semibold (AGENTS.md §7.5).
 */
@Composable
internal fun MainNavigationBar(
    selectedSection: MainSection,
    onSectionSelected: (MainSection) -> Unit,
) {
    Column {
        HorizontalDivider(
            thickness = DbfTokens.Sizes.borderHairline,
            color = DbfTheme.colors.border,
        )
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
    val typography = MaterialTheme.typography
    val style = if (isSelected) typography.labelMedium else typography.bodySmall
    val smallestSize = with(LocalDensity.current) { smallestLabelSize.toSp() }
    Text(
        text = stringResource(id = sectionTitle(section)),
        modifier = Modifier.padding(horizontal = 4.dp),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(
            minFontSize = if (smallestSize < style.fontSize) smallestSize else style.fontSize,
            maxFontSize = style.fontSize,
        ),
        style = style,
    )
}

/**
 * The colors of the sections, which are those of the navigation in the
 * design system (AGENTS.md §4.1).
 */
@Composable
private fun sectionColors(): NavigationBarItemColors {
    val colors = DbfTheme.colors
    return NavigationBarItemDefaults.colors(
        selectedIconColor = colors.onSelected,
        selectedTextColor = colors.text,
        indicatorColor = colors.selected,
        unselectedIconColor = colors.text,
        unselectedTextColor = colors.text,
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
