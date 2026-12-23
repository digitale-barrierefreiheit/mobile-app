import XCTest

/// UI flow tests of the news section (FR-04, D-21).
///
/// The content comes from the association's RSS feed, so the list
/// loads over the network and the tests wait for the first row. They
/// address the rows by their stable accessibility hint instead of by
/// a concrete feed title, so the tests stay green when the
/// association publishes new items (D-21). They cover the loaded
/// list, the detail with the labeled external original link (D-02)
/// and the „not linked" note for items without an original.
final class NewsFlowUITests: XCTestCase {
    /// The application instance under test.
    private var application: XCUIApplication!

    /// The network load of the feed needs a generous window.
    private let feedLoadTimeout: TimeInterval = 30

    /// The label prefix of the labeled original link (D-02).
    private let originalLinkLabelPrefix = "Original öffnen: "

    /// The text of the note for items without an original (D-21).
    private let noLinkNoteText = "Der Originalartikel ist in dieser App nicht verlinkt."

    /// The navigation title of the detail screen (FR-04).
    private let detailTitleText = "Nachricht"

    /// Starts each test on the main screen (FR-02, FR-04).
    override func setUpWithError() throws {
        continueAfterFailure = false
        application = UITestSupport.launchIntoMainScreen()
    }

    /// Waits until at least one news row is visible and returns it.
    private func waitForFirstNewsRow() -> XCUIElement {
        let firstRow = UITestSupport.newsRows(in: application).firstMatch
        XCTAssertTrue(
            firstRow.waitForExistence(timeout: feedLoadTimeout),
            "the feed rows must load from the network"
        )
        return firstRow
    }

    /// The query for the labeled original link, matched by its label
    /// (FR-04, D-02).
    ///
    /// The match ignores the element type because the runtimes expose
    /// the SwiftUI link differently: iOS 26 and earlier report it as a
    /// button, iOS 27 as a dedicated link element.
    private func originalLinkQuery() -> XCUIElementQuery {
        application.descendants(matching: .any).matching(
            NSPredicate(format: "label BEGINSWITH %@", originalLinkLabelPrefix)
        )
    }

    /// The news list shows the feed items with title and German date
    /// (FR-04, D-21).
    func testNewsListShowsFeedItems() {
        let firstRow = waitForFirstNewsRow()
        let rowLabel = firstRow.label
        XCTAssertFalse(rowLabel.isEmpty, "the row must carry an accessibility label")
        let dateRange = rowLabel.range(
            of: "\\d{1,2}\\. \\w+ \\d{4}",
            options: .regularExpression
        )
        XCTAssertNotNil(
            dateRange,
            "the row label must contain the German date: \(rowLabel)"
        )
    }

    /// „Aktualisieren“ looks like the buttons of the system (FR-04, FR-07,
    /// AGENTS.md §4.1).
    ///
    /// Before iOS 26, only the color of links tells it apart from words
    /// that do nothing. Since then, it has a shape of its own, and its
    /// words have the color of texts.
    func testRefreshButtonLooksLikeAButton() {
        let button = application.buttons["Aktualisieren"]
        XCTAssertTrue(
            button.waitForExistence(timeout: feedLoadTimeout),
            "the button must appear together with the news"
        )
        if #available(iOS 26, *) {
            XCTAssertFalse(LinkColor.isVisible(in: button))
        } else {
            XCTAssertTrue(LinkColor.isVisible(in: button))
        }
    }

    /// The button „Aktualisieren“ refreshes the list without a gesture and
    /// says on the screen how that went, also for a person who has
    /// scrolled down and also the second time (FR-04, FR-07, D-47).
    func testRefreshButtonShowsTheOutcome() {
        _ = waitForFirstNewsRow()
        application.swipeUp()
        application.swipeUp()
        for attempt in 1 ... 2 {
            application.buttons["Aktualisieren"].tap()
            XCTAssertTrue(
                UITestSupport.waitUntilHittable(refreshOutcome, timeout: feedLoadTimeout),
                "refresh \(attempt) must say on the screen how it went"
            )
        }
    }

    /// The message about a finished refresh: the news are new, or the
    /// list shows the last known ones (D-24).
    private var refreshOutcome: XCUIElement {
        application.descendants(matching: .any).matching(
            NSPredicate(
                format: "label CONTAINS %@ OR label CONTAINS %@",
                "Nachrichten wurden aktualisiert",
                "zuletzt geladenen Nachrichten"
            )
        ).firstMatch
    }

    /// Opening a news item shows its detail with the full text and
    /// either the labeled original link or the „not linked" note
    /// (FR-04, D-02, D-21).
    func testOpeningANewsItemShowsTheDetail() {
        let firstRow = waitForFirstNewsRow()
        firstRow.tap()
        XCTAssertTrue(
            application.staticTexts[detailTitleText].waitForExistence(timeout: .patience),
            "the detail screen must be reachable from the row"
        )
        let originalLink = originalLinkQuery()
        let noLinkNote = application.staticTexts[noLinkNoteText]
        XCTAssertTrue(
            originalLink.firstMatch.waitForExistence(timeout: 5)
                || noLinkNote.waitForExistence(timeout: 2),
            "the detail must offer the original link or explain that it is not linked"
        )
    }

    /// A linked original is labeled with its destination, so the user
    /// knows where the link leads (FR-04, D-02).
    func testLinkedOriginalIsLabeledWithItsDestination() {
        let firstRow = waitForFirstNewsRow()
        firstRow.tap()
        XCTAssertTrue(
            application.staticTexts[detailTitleText].waitForExistence(timeout: .patience),
            "the detail screen must be reachable from the row"
        )
        let originalLink = originalLinkQuery()
        guard originalLink.firstMatch.waitForExistence(timeout: 15) else {
            // The item has no original; the other test covers that
            // path. Wait for the note and stop without failing.
            XCTAssertTrue(
                application.staticTexts[noLinkNoteText].waitForExistence(timeout: 2),
                "the detail must explain that the item is not linked"
            )
            return
        }
        let linkLabel = originalLink.firstMatch.label
        let destination = String(linkLabel.dropFirst(originalLinkLabelPrefix.count))
        XCTAssertFalse(
            destination.isEmpty,
            "the link label must name its destination"
        )
    }
}
