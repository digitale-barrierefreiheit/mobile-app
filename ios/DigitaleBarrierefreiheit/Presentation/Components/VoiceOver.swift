import Accessibility
import SwiftUI

/// What the app tells VoiceOver by itself (FR-07, AGENTS.md §7.5).
///
/// VoiceOver reads what has its focus. When something changes elsewhere on
/// the screen, the app has to say it.
@MainActor
enum VoiceOver {
    /// How urgent an announcement is.
    private typealias Priority =
        AttributeScopes.AccessibilityAttributes.AnnouncementPriorityAttribute.AnnouncementPriority

    /// How long VoiceOver needs to notice a view that has just appeared.
    ///
    /// Only then can its focus move to the view.
    static let timeToNoticeViews = Duration.milliseconds(500)

    /// Lets VoiceOver say [message] as soon as it has finished speaking,
    /// so it never cuts off what the person is listening to.
    ///
    /// - Parameter message: What has happened, already localized.
    static func speakNext(_ message: String) {
        announce(message, priority: .low)
    }

    /// Lets VoiceOver say [message] at once, for failures after an action
    /// that the person has to know about.
    ///
    /// - Parameter message: What has happened, already localized.
    static func speakAtOnce(_ message: String) {
        announce(message, priority: .high)
    }

    /// Hands an announcement over to VoiceOver.
    private static func announce(_ message: String, priority: Priority) {
        var announcement = AttributedString(message)
        announcement.accessibilitySpeechAnnouncementPriority = priority
        AccessibilityNotification.Announcement(announcement).post()
    }
}
