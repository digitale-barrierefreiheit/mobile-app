import SwiftUI

/// The entry point of the „Digitale Barrierefreiheit" iOS app.
///
/// Owns the app-wide `AppDependencies` and composes the root view. The
/// navigation state machine takes over after the splash phase.
@main
@MainActor
struct DigitaleBarrierefreiheitApp: App {
    /// The app-wide composition root, created once per launch.
    private let appDependencies = AppDependencies()

    /// The app's single window with the root view.
    var body: some Scene {
        WindowGroup {
            RootView(appDependencies: appDependencies)
        }
    }
}