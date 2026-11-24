import SwiftUI

/// Splash screen shown while the app initializes (FR-01).
///
/// Shows the logo with the app name. No progress indicator (D-07): the
/// content is local and Apple's HIG discourages non-functional progress
/// displays. The screen leaves as soon as the next screen is ready, so
/// it is never a dead end (AC-02).
public struct SplashView: View {
    /// The splash logic; the screen watches readiness.
    public let splashViewModel: SplashViewModel

    /// Switches the app to the next screen (onboarding or main, AC-02).
    public let onReady: () -> Void

    /// The resolved theme tokens (AGENTS.md §4.1, §4.2).
    @Environment(\.brandTheme) private var brandTheme

    /// Creates the splash screen.
    ///
    /// - Parameters:
    ///   - splashViewModel: Model that reports readiness.
    ///   - onReady: Navigation intent triggered when ready.
    public init(splashViewModel: SplashViewModel, onReady: @escaping () -> Void) {
        self.splashViewModel = splashViewModel
        self.onReady = onReady
    }

    public var body: some View {
        VStack(spacing: 16) {
            Image("LaunchLogo")
                .resizable()
                .scaledToFit()
                .frame(width: 120, height: 120)
                .accessibilityHidden(true)
            Text("app_name")
                .font(.largeTitle)
                .accessibilityAddTraits(.isHeader)
            Text("splash_loading")
                .font(.body)
                .foregroundStyle(brandTheme.onSurfaceVariant.asColor)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text("app_name"))
        .accessibilityHint(Text("splash_loading"))
        .task {
            await splashViewModel.prepare()
        }
        .onChange(of: splashViewModel.isReady) { _, ready in
            guard ready else {
                return
            }
            onReady()
        }
    }
}