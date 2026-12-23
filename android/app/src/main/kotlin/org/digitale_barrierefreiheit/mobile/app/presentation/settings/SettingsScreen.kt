package org.digitale_barrierefreiheit.mobile.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.digitale_barrierefreiheit.mobile.app.R
import org.digitale_barrierefreiheit.mobile.app.domain.model.AppearanceSettings
import org.digitale_barrierefreiheit.mobile.app.domain.model.ColorSchemeMode
import org.digitale_barrierefreiheit.mobile.app.domain.model.TextSizeLevel
import org.digitale_barrierefreiheit.mobile.app.domain.model.VisualStyle
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AddressText
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOption
import org.digitale_barrierefreiheit.mobile.app.presentation.components.AppearanceOptionList
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandButton
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandScreen
import org.digitale_barrierefreiheit.mobile.app.presentation.components.BrandTopAppBar
import org.digitale_barrierefreiheit.mobile.app.presentation.components.ExternalAddressLink
import org.digitale_barrierefreiheit.mobile.app.presentation.components.HeadingText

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
    onOpenExternalAddress: (String) -> Boolean,
) {
    val appearanceSettings by viewModel.appearanceSettings.collectAsStateWithLifecycle()
    val title = stringResource(id = R.string.settings_title)
    BrandScreen(
        spokenTitle = title,
        topBar = { BrandTopAppBar(titleText = title) },
    ) {
        AppearanceSection(viewModel = viewModel, appearanceSettings = appearanceSettings)
        AppInfoSection(onOpenExternalAddress = onOpenExternalAddress)
        OutboundLinksSection(onOpenExternalAddress = onOpenExternalAddress)
    }
}

/**
 * The appearance section with the three settings from FR-02 (FR-05).
 */
@Composable
private fun AppearanceSection(
    viewModel: SettingsViewModel,
    appearanceSettings: AppearanceSettings,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(R.string.settings_appearance)

        SettingTitle(R.string.settings_color_scheme)
        AppearanceOptionList(
            options = colorSchemeOptions(),
            selectedIdentifier = appearanceSettings.colorSchemeMode.name,
            onOptionSelected = { viewModel.selectColorScheme(ColorSchemeMode.valueOf(it.identifier)) },
        )

        SettingTitle(R.string.settings_text_size)
        AppearanceOptionList(
            options = TextSizeLevel.entries.map { level ->
                AppearanceOption(identifier = level.name, title = textLevelTitle(level))
            },
            selectedIdentifier = appearanceSettings.textSizeLevel.name,
            onOptionSelected = { viewModel.selectTextSize(TextSizeLevel.valueOf(it.identifier)) },
            changesTextSize = true,
        )

        SettingTitle(R.string.settings_visual_style)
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
private fun AppInfoSection(onOpenExternalAddress: (String) -> Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(R.string.settings_app_info)
        InfoRow(
            label = stringResource(id = R.string.settings_app_name_label),
            value = stringResource(id = R.string.app_name),
        )
        InfoRow(
            label = stringResource(id = R.string.settings_version),
            value = appVersionName(LocalContext.current),
        )
        InfoRow(
            label = stringResource(id = R.string.settings_association),
            value = stringResource(id = R.string.settings_association_name),
        )
        AssociationContact(onOpenExternalAddress = onOpenExternalAddress)
    }
}

/**
 * The mail address and the phone number of the association, both of which
 * can be pressed (FR-05, D-51).
 */
@Composable
private fun AssociationContact(onOpenExternalAddress: (String) -> Boolean) {
    val mailAddress = stringResource(id = R.string.settings_association_email)
    ContactRow(
        label = stringResource(id = R.string.settings_email_label),
        value = mailAddress,
        address = AssociationAddress.MAIL,
        actionLabel = stringResource(id = R.string.settings_email_action),
        failureText = stringResource(id = R.string.settings_email_failed, mailAddress),
        onOpenExternalAddress = onOpenExternalAddress,
    )
    val phoneNumber = stringResource(id = R.string.settings_association_phone)
    ContactRow(
        label = stringResource(id = R.string.settings_phone_label),
        value = phoneNumber,
        address = AssociationAddress.PHONE,
        actionLabel = stringResource(id = R.string.settings_phone_action),
        failureText = stringResource(id = R.string.settings_phone_failed, phoneNumber),
        onOpenExternalAddress = onOpenExternalAddress,
    )
    Text(
        text = stringResource(id = R.string.settings_association_phone_hours),
        style = MaterialTheme.typography.bodyLarge,
    )
}

/**
 * The outbound links to the association website (FR-05).
 */
@Composable
private fun OutboundLinksSection(onOpenExternalAddress: (String) -> Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(R.string.settings_links)
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_association),
            destination = stringResource(id = R.string.settings_link_association_destination),
            address = AssociationAddress.WEBSITE,
            onOpenExternalAddress = onOpenExternalAddress,
        )
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_knowledge),
            destination = stringResource(id = R.string.settings_link_knowledge_destination),
            address = AssociationAddress.KNOWLEDGE_BASE,
            onOpenExternalAddress = onOpenExternalAddress,
        )
        OutboundLinkButton(
            label = stringResource(id = R.string.settings_link_membership),
            destination = stringResource(id = R.string.settings_link_membership_destination),
            address = AssociationAddress.MEMBERSHIP_FORM,
            onOpenExternalAddress = onOpenExternalAddress,
        )
    }
}

/**
 * A section heading of the settings screen.
 */
@Composable
private fun SectionTitle(titleResId: Int) {
    HeadingText(
        text = stringResource(id = titleResId),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    )
}

/**
 * The heading above the options of one setting.
 */
@Composable
private fun SettingTitle(titleResId: Int) {
    HeadingText(
        text = stringResource(id = titleResId),
        style = MaterialTheme.typography.titleMedium,
    )
}

/**
 * One label/value pair of the app-info block.
 *
 * Screen readers speak both together. The value moves below the label
 * when they do not fit side by side.
 */
@Composable
private fun InfoRow(label: String, value: String) {
    FlowRow(
        modifier = Modifier.semantics(mergeDescendants = true) { },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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
    address: String,
    onOpenExternalAddress: (String) -> Boolean,
) {
    ExternalAddressLink(
        address = address,
        failureText = stringResource(id = R.string.link_open_failed, address),
        onOpenExternalAddress = onOpenExternalAddress,
    ) { onOpen ->
        BrandButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
            AddressText(text = stringResource(id = R.string.settings_link_label, label, destination))
        }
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
