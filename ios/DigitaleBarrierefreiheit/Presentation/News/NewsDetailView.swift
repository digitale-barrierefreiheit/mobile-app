import SwiftUI

/// The news detail screen (FR-04, D-21).
///
/// Shows the full text with the date. The original article opens in the
/// external browser (decision D-02); the link is labeled with its
/// destination. When the original cannot be linked, a short note
/// explains this instead.
public struct NewsDetailView: View {
    /// The article to show.
    public let newsArticle: NewsArticle

    /// Creates the detail screen.
    ///
    /// - Parameter newsArticle: The article to show.
    public init(newsArticle: NewsArticle) {
        self.newsArticle = newsArticle
    }

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    public var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text(newsArticle.title)
                    .font(.title2)
                    .accessibilityAddTraits(.isHeader)
                Text(germanDate)
                    .font(.subheadline)
                    .foregroundStyle(brandTheme.secondary.asColor)
                Text(newsArticle.body)
                    .font(.body)
                originalContent
            }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .navigationTitle("news_detail_title")
    }

    /// The German publication date of the detail.
    private var germanDate: String {
        NewsDateFormatter.format(newsArticle.publishedAt)
    }

    /// The original link or the „not linked" note (FR-04, D-02).
    @ViewBuilder
    private var originalContent: some View {
        if let originalUrl = originalUrl {
            ExternalAddressLink(
                address: originalUrl.absoluteString,
                hintKey: "news_detail_link_hint",
                failureMessage: String(
                    format: String(localized: "link_open_failed"),
                    originalUrl.absoluteString
                )
            ) {
                OutboundLinkLabel(
                    String(format: String(localized: "news_detail_open_original"), hostOf(originalUrl))
                )
            }
            .font(.body)
        } else {
            Text("news_detail_no_link")
                .font(.body)
                .foregroundStyle(brandTheme.onSurface.asColor)
        }
    }

    /// The original article as a URL, if present.
    ///
    /// Only `http` and `https` addresses are accepted; anything else in
    /// a feed entry would let the feed choose the app's destination
    /// scheme (AGENTS.md §10).
    private var originalUrl: URL? {
        guard let rawUrl = newsArticle.originalArticleUrl,
              let url = URL(string: rawUrl),
              let scheme = url.scheme?.lowercased(),
              scheme == "http" || scheme == "https"
        else {
            return nil
        }
        return url
    }

    /// The destination host of the original link, used as its label.
    private func hostOf(_ url: URL) -> String {
        url.host() ?? url.absoluteString
    }
}
