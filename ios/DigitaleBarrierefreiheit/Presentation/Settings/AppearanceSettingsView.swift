import SwiftUI

/// The settings screen (FR-05).
///
/// Offers the three appearance settings with live effect, the app-info
/// block and the three labeled outbound links to the association
/// website (AC-05). Every change is announced to VoiceOver.
public struct AppearanceSettingsView: View {
    /// The settings logic of this screen.
    public let settingsViewModel: SettingsViewModel

    /// Opens external URLs in the browser (FR-05, D-02).
    @Environment(\.openURL) private var openUrl

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// Creates the settings screen.
    ///
    /// - Parameter settingsViewModel: The settings logic.
    public init(settingsViewModel: SettingsViewModel) {
        self.settingsViewModel = settingsViewModel
    }

    public var body: some View {
        Form {
            appearanceSection
            appInfoSection
            outboundLinksSection
        }
        .scrollContentBackground(.hidden)
        .background(rowSurface)
        .listRowBackground(rowBackground)
        .navigationTitle("settings_title")
    }

    /// The screen background: the brand surface, not the system group
    /// background (AGENTS.md §2.2).
    private var rowSurface: Color {
        brandTheme.surface.asColor
    }

    /// The row background: the subtle brand surface, flat in the
    /// high-contrast variant (AGENTS.md §4.2).
    private var rowBackground: Color {
        brandTheme.surfaceVariant.asColor
    }

    /// The appearance section with the three settings from FR-02 (FR-05).
    private var appearanceSection: some View {
        Section {
            SectionHeading("settings_appearance")
            colorSchemeGroup
            textSizeGroup
            visualStyleGroup
        }
    }

    /// The color scheme option group (FR-05).
    private var colorSchemeGroup: some View {
        let settings = settingsViewModel.appearanceSettings
        return Group {
            SectionHeading("settings_color_scheme")
            AppearanceOptionList(
                options: colorSchemeOptions,
                selection: settings.colorSchemeMode
            ) { mode in
                settingsViewModel.selectColorScheme(mode)
                announceSelection(colorSchemeTitle(mode))
            }
        }
    }

    /// The text size option group (FR-05).
    private var textSizeGroup: some View {
        let settings = settingsViewModel.appearanceSettings
        return Group {
            SectionHeading("settings_text_size")
            AppearanceOptionList(
                options: TextSizeLevel.allCases.map { level in
                    AppearanceOption(
                        identifier: level.rawValue,
                        titleKey: textLevelTitle(level),
                        descriptionKey: nil,
                        value: level
                    )
                },
                selection: settings.textSizeLevel
            ) { level in
                settingsViewModel.selectTextSize(level)
                announceSelection(textLevelTitle(level))
            }
        }
    }

    /// The visual style option group (FR-05).
    private var visualStyleGroup: some View {
        let settings = settingsViewModel.appearanceSettings
        return Group {
            SectionHeading("settings_visual_style")
            AppearanceOptionList(
                options: visualStyleOptions,
                selection: settings.visualStyle
            ) { style in
                settingsViewModel.selectVisualStyle(style)
                announceSelection(visualStyleTitle(style))
            }
        }
    }

    /// The app-info block: app name, version, association contact (FR-05).
    private var appInfoSection: some View {
        Section {
            SectionHeading("settings_app_info")
            infoRow("settings_app_name_label", valueKey: "app_name")
            infoRow("settings_version", value: appVersionString)
            infoRow("settings_association", valueKey: "settings_association_name")
            infoRow("settings_email_label", valueKey: "settings_association_email")
            infoRow("settings_phone_label", valueKey: "settings_association_phone")
        }
    }

    /// The outbound links to the association website (FR-05).
    private var outboundLinksSection: some View {
        Section {
            SectionHeading("settings_links")
            outboundLink(
                labelKey: "settings_link_association",
                destinationKey: "settings_link_association_destination",
                url: "https://www.digitale-barrierefreiheit.org/"
            )
            outboundLink(
                labelKey: "settings_link_knowledge",
                destinationKey: "settings_link_knowledge_destination",
                url: "https://www.digitale-barrierefreiheit.org/kb"
            )
            outboundLink(
                labelKey: "settings_link_membership",
                destinationKey: "settings_link_membership_destination",
                url: "https://www.digitale-barrierefreiheit.org/files/mitgliedsantrag.pdf"
            )
        }
    }

    /// One label/value row of the app-info block.
    ///
    /// The value is localized from [valueKey]; the labeled parameter
    /// keeps this overload distinct from the fixed-value row.
    private func infoRow(_ labelKey: LocalizedStringKey, valueKey: String) -> some View {
        HStack {
            Text(labelKey)
                .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
            Spacer()
            Text(LocalizedStringKey(valueKey))
                .multilineTextAlignment(.trailing)
        }
        .accessibilityElement(children: .combine)
    }

    /// One label/value row of the app-info block with a fixed value.
    private func infoRow(_ labelKey: LocalizedStringKey, value: String) -> some View {
        HStack {
            Text(labelKey)
                .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
            Spacer()
            Text(value)
                .multilineTextAlignment(.trailing)
        }
        .accessibilityElement(children: .combine)
    }

    /// A labeled outbound link; the label states the destination (FR-05).
    private func outboundLink(
        labelKey: String,
        destinationKey: String,
        url: String
    ) -> some View {
        Button {
            guard let linkUrl = URL(string: url) else { return }
            openUrl(linkUrl)
        } label: {
            HStack {
                Text(LocalizedStringKey(labelKey))
                Spacer()
                Image(systemName: "arrow.up.right")
                    .accessibilityHidden(true)
            }
            .contentShape(Rectangle())
        }
        .accessibilityLabel(linkLabel(labelKey: labelKey, destinationKey: destinationKey))
    }

    /// The full link label including the destination, announced to
    /// VoiceOver (FR-05).
    private func linkLabel(labelKey: String, destinationKey: String) -> String {
        String(
            format: String(localized: "settings_link_label"),
            String(localized: String.LocalizationValue(labelKey)),
            String(localized: String.LocalizationValue(destinationKey))
        )
    }

    /// The color scheme options with their German labels (FR-05).
    private var colorSchemeOptions: [AppearanceOption<ColorSchemeMode>] {
        [
            AppearanceOption(
                identifier: ColorSchemeMode.systemDefault.rawValue,
                titleKey: "color_scheme_system_default",
                descriptionKey: "color_scheme_system_default_description",
                value: .systemDefault
            ),
            AppearanceOption(
                identifier: ColorSchemeMode.light.rawValue,
                titleKey: "color_scheme_light",
                descriptionKey: nil,
                value: .light
            ),
            AppearanceOption(
                identifier: ColorSchemeMode.dark.rawValue,
                titleKey: "color_scheme_dark",
                descriptionKey: nil,
                value: .dark
            ),
        ]
    }

    /// The visual style options with their German labels (FR-05).
    private var visualStyleOptions: [AppearanceOption<VisualStyle>] {
        [
            AppearanceOption(
                identifier: VisualStyle.normal.rawValue,
                titleKey: "visual_style_normal",
                descriptionKey: "visual_style_normal_description",
                value: .normal
            ),
            AppearanceOption(
                identifier: VisualStyle.highContrast.rawValue,
                titleKey: "visual_style_high_contrast",
                descriptionKey: "visual_style_high_contrast_description",
                value: .highContrast
            ),
        ]
    }

    /// The localized title key of a text size level (FR-05).
    private func textLevelTitle(_ level: TextSizeLevel) -> String {
        switch level {
        case .systemDefault:
            return "text_size_system_default"
        case .small:
            return "text_size_small"
        case .normal:
            return "text_size_normal"
        case .large:
            return "text_size_large"
        case .extraLarge:
            return "text_size_extra_large"
        case .extraExtraLarge:
            return "text_size_extra_extra_large"
        }
    }

    /// Announces a selection to VoiceOver (FR-05, AC-05).
    private func announceSelection(_ titleKey: String) {
        AccessibilityNotification.Announcement(
            String(localized: String.LocalizationValue(titleKey))
        ).post()
    }

    /// The localized title key of a color scheme mode.
    private func colorSchemeTitle(_ mode: ColorSchemeMode) -> String {
        switch mode {
        case .systemDefault:
            return "color_scheme_system_default"
        case .light:
            return "color_scheme_light"
        case .dark:
            return "color_scheme_dark"
        }
    }

    /// The localized title key of a visual style.
    private func visualStyleTitle(_ style: VisualStyle) -> String {
        switch style {
        case .normal:
            return "visual_style_normal"
        case .highContrast:
            return "visual_style_high_contrast"
        }
    }

    /// The marketing version of the app from the bundle metadata (FR-05).
    private var appVersionString: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
    }
}

/// A section heading of the settings screen (FR-05).
private struct SectionHeading: View {
    /// The localized heading.
    let titleKey: LocalizedStringKey

    /// Creates the heading.
    ///
    /// - Parameter titleKey: The localized heading.
    init(_ titleKey: LocalizedStringKey) {
        self.titleKey = titleKey
    }

    var body: some View {
        Text(titleKey)
            .font(.headline)
            .accessibilityAddTraits(.isHeader)
    }
}