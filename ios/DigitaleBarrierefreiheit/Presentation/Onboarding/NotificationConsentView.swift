import SwiftUI
import UIKit

/// The last step of the onboarding: honest notification consent (FR-03).
///
/// Says what notifications are for and offers the one action that has an
/// effect right now. iOS shows its dialog only once, so after a refusal
/// this is the way to the system settings.
struct NotificationConsentView: View {
    /// What the person has decided so far.
    let consentState: NotificationConsentState

    /// Asks the system for the permission.
    let onAllow: @MainActor () async -> Void

    /// Opens the system settings.
    @Environment(\.openURL) private var openUrl

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("onboarding_notifications_explanation")
            if let resultMessage = resultMessage(for: consentState) {
                StatusMessage(message: resultMessage)
            }
            consentAction
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .onChange(of: consentState) { _, newState in
            guard let resultMessage = resultMessage(for: newState) else {
                return
            }
            VoiceOver.speakNext(resultMessage)
        }
    }

    /// The one action that has an effect in the current state.
    @ViewBuilder
    private var consentAction: some View {
        switch consentState {
        case .notRequested, .requestPending:
            BrandButton(titleKey: "onboarding_notifications_allow", fillsWidth: true) {
                Task {
                    await onAllow()
                }
            }
            .accessibilityHint(Text("onboarding_notifications_allow_hint"))
        case .granted:
            EmptyView()
        case .denied, .permanentlyDenied:
            BrandButton(
                titleKey: "onboarding_notifications_open_settings",
                fillsWidth: true,
                action: openSystemSettings
            )
        }
    }

    /// What the person has decided, in words; nil as long as there is no
    /// decision.
    private func resultMessage(for consentState: NotificationConsentState) -> String? {
        switch consentState {
        case .notRequested, .requestPending:
            return nil
        case .granted:
            return String(localized: "onboarding_notifications_granted")
        case .denied, .permanentlyDenied:
            return String(localized: "onboarding_notifications_permanently_denied")
        }
    }

    /// Opens the app's page in the system settings (FR-03).
    private func openSystemSettings() {
        guard let systemSettingsUrl = URL(string: UIApplication.openSettingsURLString) else {
            return
        }
        openUrl(systemSettingsUrl)
    }
}
