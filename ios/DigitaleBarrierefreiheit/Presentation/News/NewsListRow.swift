import DbfUI
import SwiftUI

/// One row of the news list, which opens its article (FR-04, D-21).
///
/// VoiceOver reads the title, the date and the teaser as one element that
/// keeps the action of the row (AC-04).
struct NewsListRow: View {
    /// The space between the text and the border that people with more
    /// contrast see.
    private static let paddingInsideBorder: CGFloat = 12

    /// The article to show.
    let newsArticle: NewsArticle

    /// Opens the detail of the article.
    let onOpen: @MainActor () -> Void

    /// Whether the person has asked for more contrast.
    @Environment(\.hasMoreContrast) private var hasMoreContrast

    var body: some View {
        Button(action: onOpen) {
            VStack(alignment: .leading, spacing: 4) {
                Text(newsArticle.title)
                    .dbfTextStyle(.label)
                Text(NewsDateFormatter.format(newsArticle.publishedAt))
                    .dbfTextStyle(.small)
                    .foregroundStyle(.dbf(.textMuted))
                Text(NewsTeaserText.teaser(for: newsArticle.body))
            }
            .padding(hasMoreContrast ? Self.paddingInsideBorder : 0)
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
