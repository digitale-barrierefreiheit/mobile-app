/// All options of the three appearance settings in the order in which the
/// onboarding and the settings offer them (FR-02, FR-05).
public enum AppearanceOptionCatalog {
    /// The color schemes.
    public static var colorSchemes: [AppearanceOption<ColorSchemeMode>] {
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
            )
        ]
    }

    /// The text sizes from small to large, after the one of the device.
    public static var textSizes: [AppearanceOption<TextSizeLevel>] {
        TextSizeLevel.allCases.map { level in
            AppearanceOption(
                identifier: level.rawValue,
                titleKey: titleKey(for: level),
                descriptionKey: nil,
                value: level
            )
        }
    }

    /// The visual styles.
    public static var visualStyles: [AppearanceOption<VisualStyle>] {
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
            )
        ]
    }

    /// The localized title key of a text size.
    private static func titleKey(for level: TextSizeLevel) -> String {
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
}
