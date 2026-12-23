import Foundation

/// What is happening with the content of the news list (FR-04, D-24, D-42).
///
/// Exactly one status applies at any time, and the list tells every status
/// except ``upToDate`` in words (FR-07).
public enum NewsListStatus: CaseIterable, Equatable, Sendable {
    /// The content is loading for the first time or again after a failure.
    case loading
    /// Nothing could be loaded, and there is no earlier content.
    case loadFailed
    /// The list shows what the feed delivered; there is nothing to say.
    case upToDate
    /// The content is loading anew while the list stays readable.
    case refreshing
    /// The person has asked for new content, and the feed has delivered.
    case refreshed
    /// The feed has not delivered, so the list shows earlier content.
    case lastKnownState

    /// What the list says about its content; nil when there is nothing to
    /// say.
    public var message: String? {
        switch self {
        case .loading:
            return String(localized: "news_list_loading")
        case .loadFailed:
            return String(localized: "news_list_error")
        case .upToDate:
            return nil
        case .refreshing:
            return String(localized: "news_list_refreshing")
        case .refreshed:
            return String(localized: "news_list_refreshed")
        case .lastKnownState:
            return String(localized: "news_list_last_known_state")
        }
    }
}
