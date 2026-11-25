package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOption
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOptionList
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar

/**
 * The settings screen (FR-05).
 *
 * Offers the three appearance settings with live effect, the app-info
 * block and the three labeled outbound links to the association
 * website (AC-05).
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenExternalLink: (String) -> Boolean,
) {
    val appearanceSettings by viewModel.appearanceSettings.collectAsStateWithLifecycle()
    var hasOpeningFailed by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BrandTopAppBar(titleText = stringResource(id = R.string.settings_title))
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            AppearanceSection(viewModel = viewModel, appearanceSettings = appearanceSettings)
            AppInfoSection()
            OutboundLinksSection(
                hasOpeningFailed = hasOpeningFailed,
                onOpenExternalLink = { url ->
                    if (!onOpenExternalLink(url)) {
                        hasOpeningFailed = true
                    }
                },
            )
        }
    }
}

/**
 * The appearance section with the three settings from FR-02 (FR-05).
 */
@Composable
private fun AppearanceSection(
    viewModel: SettingsViewModel,
    appearanceSettings: org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(R.string.settings_appearance)

        Text(text = stringResource(id = R.string.settings_color_scheme), style = MaterialTheme.typography.titleSmall)
        AppearanceOptionList(
            options = colorSchemeOptions(),
            selectedIdentifier = appearanceSettings.colorSchemeMode.name,
            onOptionSelected = { viewModel.selectColorScheme(ColorSchemeMode.valueOf(it.identifier)) },
        )

        Text(text = stringResource(id = R.string.settings_text_size), style = MaterialTheme.typography.titleSmall)
        AppearanceOptionList(
            options = TextSizeLevel.entries.map { level ->
                AppearanceOption(identifier = level.name, title = textLevelTitle(level))
            },
            selectedIdentifier = appearanceSettings.textSizeLevel.name,
            onOptionSelected = { viewModel.selectTextSize(TextSizeLevel.valueOf(it.identifier)) },
        )

        Text(text = stringResource(id = R.string.settings_visual_style), style = MaterialTheme.typography.titleSmall)
        AppearanceOptionList(
            options = visualStyleOptions(),
            selectedIdentifier = appearanceSettings.visualStyle.name,
            onOptionSelected = { viewModel.selectVisualStyle(VisualStyle.valueOf(it.identifier)) },
        )
    }
}

/**
 * The app-info block: app name, version, association contact (FR-05).
 */
@Composable
private fun AppInfoSection() {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(R.string.settings_app_info)
        InfoRow(label = stringResource(id = R.string.settings_app_name_label), value = stringResource(id = R.string.app_name))
        InfoRow(label = stringResource(id = R.string.settings_version), value = appVersionName(context))
        InfoRow(label = stringResource(id = R.string.settings_association), value = stringResource(id = R.string.settings_association_name))
        InfoRow(label = stringResource(id = R.string.settings_email_label), value = stringResource(id = R.string.settings_association_email))
        InfoRow(label = stringResource(id = R.string.settings_phone_label), value = stringResource(id = R.string.settings_association_phone))
    }
}

/**
 * The outbound links to the association website (FR-05).
 *
 * When the system cannot open a link, an actionable error is shown
 * instead of crashing (AGENTS.md §8).
 */
@Composable
private fun OutboundLinksSection(
    hasOpeningFailed: Boolean,
    onOpenExternalLink: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(R.string.settings_links)
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_association),
            destination = stringResource(id = R.string.settings_link_association_destination),
        ) { onOpenExternalLink("https://www.digitale-barrierefreiheit.org/") }
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_knowledge),
            destination = stringResource(id = R.string.settings_link_knowledge_destination),
        ) { onOpenExternalLink("https://www.digitale-barrierefreiheit.org/kb") }
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_membership),
            destination = stringResource(id = R.string.settings_link_membership_destination),
        ) { onOpenExternalLink("https://www.digitale-barrierefreiheit.org/files/mitgliedsantrag.pdf") }
        if (hasOpeningFailed) {
            Text(
                text = stringResource(id = R.string.news_detail_open_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * A section heading of the settings screen.
 */
@Composable
private fun SectionTitle(titleResId: Int) {
    Text(
        text = stringResource(id = titleResId),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    )
}

/**
 * One label/value row of the app-info block.
 */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/**
 * A labeled outbound link button; the label states the destination,
 * so the link is announced with its target (FR-05, AC-04 style).
 */
@Composable
private fun OutboundLinkButton(
    label: String,
    destination: String,
    onOpen: () -> Unit,
) {
    BrandButton(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = stringResource(id = R.string.settings_link_label, label, destination))
    }
}

/**
 * The color scheme options with their German labels.
 */
@Composable
private fun colorSchemeOptions(): List<AppearanceOption> =
    listOf(
        AppearanceOption(
            identifier = ColorSchemeMode.SystemDefault.name,
            title = stringResource(id = R.string.color_scheme_system_default),
            description = stringResource(id = R.string.color_scheme_system_default_description),
        ),
        AppearanceOption(
            identifier = ColorSchemeMode.Light.name,
            title = stringResource(id = R.string.color_scheme_light),
        ),
        AppearanceOption(
            identifier = ColorSchemeMode.Dark.name,
            title = stringResource(id = R.string.color_scheme_dark),
        ),
    )

/**
 * The visual style options with their German labels.
 */
@Composable
private fun visualStyleOptions(): List<AppearanceOption> =
    listOf(
        AppearanceOption(
            identifier = VisualStyle.Normal.name,
            title = stringResource(id = R.string.visual_style_normal),
            description = stringResource(id = R.string.visual_style_normal_description),
        ),
        AppearanceOption(
            identifier = VisualStyle.HighContrast.name,
            title = stringResource(id = R.string.visual_style_high_contrast),
            description = stringResource(id = R.string.visual_style_high_contrast_description),
        ),
    )

/**
 * The localized title of a text size level.
 */
@Composable
private fun textLevelTitle(level: TextSizeLevel): String =
    stringResource(
        when (level) {
            TextSizeLevel.SystemDefault -> R.string.text_size_system_default
            TextSizeLevel.Small -> R.string.text_size_small
            TextSizeLevel.Normal -> R.string.text_size_normal
            TextSizeLevel.Large -> R.string.text_size_large
            TextSizeLevel.ExtraLarge -> R.string.text_size_extra_large
            TextSizeLevel.ExtraExtraLarge -> R.string.text_size_extra_extra_large
        },
    )

/**
 * The marketing version of the app from the package metadata (FR-05).
 */
private fun appVersionName(context: android.content.Context): String =
    runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "1.0.0"