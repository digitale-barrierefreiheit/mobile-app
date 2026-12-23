import DbfUI
import SwiftUI
import Testing
import UIKit
@testable import DigitaleBarrierefreiheit

/// Specification for the names of the tabs that are not open (FR-07,
/// AGENTS.md §4.1 contrast gate).
@MainActor
@Suite("ReadableTabBar")
struct ReadableTabBarTests {
    /// The least contrast of every text in the design system.
    private static let leastContrastOfTexts = 7.0

    /// The color of the bar changes at once when the person chooses another
    /// look.
    @Test
    func shouldColorTheBarAroundIt() {
        let painter = TabBarPainter()
        let tabs = UITabBarController()
        tabs.viewControllers = [painter]
        painter.color = .darkGray
        #expect(tabs.tabBar.unselectedItemTintColor == .darkGray)
    }

    /// The color can be known before the tab stands in its bar.
    @Test
    func shouldColorTheBarBeforePeopleSeeIt() {
        let painter = TabBarPainter()
        painter.color = .darkGray
        let tabs = UITabBarController()
        tabs.viewControllers = [painter]
        painter.viewWillAppear(false)
        #expect(tabs.tabBar.unselectedItemTintColor == .darkGray)
    }

    /// Before iOS 26, every look needs a color of the app, whichever section
    /// is open. Since then, the system chooses a readable one, which the app
    /// leaves alone.
    @Test(arguments: AppLook.everyChoice, [MainSection.news, .settings])
    func shouldKeepTheNamesOfAllTabsReadable(
        settings: AppearanceSettings,
        openSection: MainSection
    ) async throws {
        let color = try await tabBar(showing: openSection, afterChoosing: settings).unselectedItemTintColor
        if #available(iOS 26, *) {
            #expect(color == nil)
        } else {
            let surroundings = try await AppLook(for: settings).surroundings
            let contrast = ColorContrast.ratio(
                between: Color(uiColor: try #require(color)).resolve(in: surroundings),
                and: DbfColorRole.background.resolve(in: surroundings).resolve(in: surroundings)
            )
            #expect(contrast >= Self.leastContrastOfTexts)
        }
    }

    /// Shows the sections of the app in a window, changes their look and
    /// finds their bar.
    ///
    /// - Parameters:
    ///   - section: The section that is open.
    ///   - settings: What the person chooses while the app is open.
    /// - Throws: An error if there is no window scene or no bar.
    private func tabBar(
        showing section: MainSection,
        afterChoosing settings: AppearanceSettings
    ) async throws -> UITabBar {
        let navigationState = AppNavigationState()
        navigationState.selectMainSection(section)
        let appearanceState = AppAppearanceState(
            appearanceSettingsRepository: FakeAppearanceSettingsRepository()
        )
        let mainView = MainView(
            navigationState: navigationState,
            newsListViewModel: NewsListViewModel(newsRepository: FakeNewsRepository(articles: [])),
            settingsViewModel: SettingsViewModel(appearanceState: appearanceState)
        )
        let screen = UIHostingController(rootView: mainView.appearanceTheme(.defaultValue))
        let window = UIWindow(windowScene: try await AppScene.find())
        window.rootViewController = screen
        window.isHidden = false
        window.layoutIfNeeded()
        screen.rootView = mainView.appearanceTheme(settings)
        window.layoutIfNeeded()
        window.updateTraitsIfNeeded()
        window.layoutIfNeeded()
        window.isHidden = true
        return try #require(Self.tabBar(in: window))
    }

    /// Finds the tab bar in a view.
    ///
    /// - Parameter view: The view that contains it somewhere.
    /// - Returns: The tab bar; nil if there is none.
    private static func tabBar(in view: UIView) -> UITabBar? {
        view as? UITabBar ?? view.subviews.lazy.compactMap { tabBar(in: $0) }.first
    }
}
