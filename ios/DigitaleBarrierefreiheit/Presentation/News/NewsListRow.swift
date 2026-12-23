import SwiftUI

/// One row of the news list, which opens its article (FR-04, D-21).
///
/// VoiceOver reads the title, the date and the teaser as one element that
/// keeps the action of the row (AC-04).
struct NewsListRow: View {
    /// The space between the text and the border of the high-contrast
    /// variant.
    private static let paddingInsideBorder: CGFloat = 12

    /// The article to show.
    let newsArticle: NewsArticle

    /// Opens the detail of the article.
    let onOpen: @MainActor () -> Void

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    var body: some View {
        Button(action: onOpen) {
            VStack(alignment: .leading, spacing: 4) {
                Text(newsArticle.title)
                    .font(.headline)
                Text(NewsDateFormatter.format(newsArticle.publishedAt))
                    .font(.subheadline)
                    .foregroundStyle(brandTheme.secondary.asColor)
                Text(NewsTeaserText.teaser(for: newsArticle.body))
                    .font(.body)
            }
            .padding(brandTheme.isHighContrast ? Self.paddingInsideBorder : 0)
            .frame(maxWidth: .infinity, alignment: .leading)
            .highContrastBorder()
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("news_list_row")
        .accessibilityElement(children: .combine)
        .accessibilityHint(Text("news_list_item_hint"))
    }
}
