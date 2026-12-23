import SwiftUI

/// The settings screen (FR-05).
///
/// Offers the three appearance settings with live effect, the app-info
/// block with the contact of the association and the three labeled
/// outbound links to its website (AC-05). Every change is announced to
/// VoiceOver.
public struct AppearanceSettingsView: View {
    /// The settings logic of this screen.
    public let settingsViewModel: SettingsViewModel

    /// Creates the settings screen.
    ///
    /// - Parameter settingsViewModel: The settings logic.
    public init(settingsViewModel: SettingsViewModel) {
        self.settingsViewModel = settingsViewModel
    }

    public var body: some View {
        ScrollViewReader { scrollProxy in
            Form {
                Group {
                    appearanceSection
                    appInfoSection
                    outboundLinksSection
                }
                .raisedRows()
            }
            .onChange(of: settingsViewModel.appearanceSettings.textSizeLevel) { _, textSizeLevel in
                keepInView(textSizeLevel, with: scrollProxy)
            }
        }
        .screenSurface()
        .navigationTitle("settings_title")
    }

    /// Scrolls the chosen text size back into view, because the rows above
    /// it grow or shrink with the text and move it away (FR-07, D-48).
    ///
    /// - Parameters:
    ///   - textSizeLevel: The text size that the person has just chosen.
    ///   - scrollProxy: Scrolls the rows once they have their new size.
    private func keepInView(_ textSizeLevel: TextSizeLevel, with scrollProxy: ScrollViewProxy) {
        Task {
            scrollProxy.scrollTo(textSizeLevel)
        }
    }

    /// The appearance section with the three settings from FR-02 (FR-05).
    private var appearanceSection: some View {
        Section {
            Text("settings_appearance").heading(.heading3)
            colorSchemeGroup
            textSizeGroup
            visualStyleGroup
        }
    }

    /// The color scheme option group (FR-05).
    private var colorSchemeGroup: some View {
        Group {
            Text("settings_color_scheme").heading(.label)
            AppearanceOptionList(
                options: AppearanceOptionCatalog.colorSchemes,
                selection: settingsViewModel.appearanceSettings.colorSchemeMode,
                onSelect: settingsViewModel.selectColorScheme
            )
        }
    }

    /// The text size option group (FR-05).
    private var textSizeGroup: some View {
        Group {
            Text("settings_text_size").heading(.label)
            AppearanceOptionList(
                options: AppearanceOptionCatalog.textSizes,
                selection: settingsViewModel.appearanceSettings.textSizeLevel,
                onSelect: settingsViewModel.selectTextSize
            )
        }
    }

    /// The visual style option group (FR-05).
    private var visualStyleGroup: some View {
        Group {
            Text("settings_visual_style").heading(.label)
            AppearanceOptionList(
                options: AppearanceOptionCatalog.visualStyles,
                selection: settingsViewModel.appearanceSettings.visualStyle,
                onSelect: settingsViewModel.selectVisualStyle
            )
        }
    }

    /// The app-info block: app name, version, association contact (FR-05).
    private var appInfoSection: some View {
        Section {
            Text("settings_app_info").heading(.heading3)
            InfoRow(labelKey: "settings_app_name_label", value: String(localized: "app_name"))
            InfoRow(labelKey: "settings_version", value: appVersionString)
            InfoRow(
                labelKey: "settings_association",
                value: String(localized: "settings_association_name")
            )
            mailRow
            phoneRow
            Text("settings_association_phone_hours")
        }
    }

    /// The mail address of the association, which opens a new mail (FR-05,
    /// D-51).
    private var mailRow: some View {
        let mailAddress = String(localized: "settings_association_email")
        return ContactRow(
            labelKey: "settings_email_label",
            value: mailAddress,
            address: AssociationAddress.mail,
            hintKey: "settings_email_hint",
            failureMessage: String(format: String(localized: "settings_email_failed"), mailAddress)
        )
    }

    /// The phone number of the association, which starts a call (FR-05,
    /// D-51).
    private var phoneRow: some View {
        let phoneNumber = String(localized: "settings_association_phone")
        return ContactRow(
            labelKey: "settings_phone_label",
            value: phoneNumber,
            address: AssociationAddress.phone,
            hintKey: "settings_phone_hint",
            failureMessage: String(format: String(localized: "settings_phone_failed"), phoneNumber)
        )
    }

    /// The outbound links to the association website (FR-05).
    private var outboundLinksSection: some View {
        Section {
            Text("settings_links").heading(.heading3)
            outboundLink(
                titleKey: "settings_link_association",
                destinationKey: "settings_link_association_destination",
                address: AssociationAddress.website
            )
            outboundLink(
                titleKey: "settings_link_knowledge",
                destinationKey: "settings_link_knowledge_destination",
                address: AssociationAddress.knowledgeBase
            )
            outboundLink(
                titleKey: "settings_link_membership",
                destinationKey: "settings_link_membership_destination",
                address: AssociationAddress.membershipForm
            )
        }
    }

    /// A labeled outbound link; the label states the destination, for
    /// everybody and not only for VoiceOver (FR-05, AGENTS.md §10).
    private func outboundLink(
        titleKey: String.LocalizationValue,
        destinationKey: String.LocalizationValue,
        address: String
    ) -> some View {
        ExternalAddressLink(
            address: address,
            failureMessage: String(format: String(localized: "link_open_failed"), address)
        ) {
            OutboundLinkLabel(
                String(
                    format: String(localized: "settings_link_label"),
                    String(localized: titleKey),
                    String(localized: destinationKey)
                )
            )
        }
    }

    /// The marketing version of the app from the bundle metadata (FR-05).
    private var appVersionString: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
    }
}
