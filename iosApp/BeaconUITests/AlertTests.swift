import XCTest

final class AlertTests: XCTestCase {
    func testAcknowledgementSurvivesRelaunch() {
        let app = XCUIApplication()
        app.launch()
        let row = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS %@", "Underpass flooded")).firstMatch
        XCTAssertTrue(row.waitForExistence(timeout: 12))
        row.tap()
        let undo = app.buttons["Undo acknowledgement"]
        let acknowledge = app.buttons["Acknowledge"]
        XCTAssertTrue(app.navigationBars["Demo alert"].waitForExistence(timeout: 6))
        let wasAcknowledged = undo.exists
        let action = wasAcknowledged ? undo : acknowledge
        action.tap()
        XCTAssertTrue(action.waitForNonExistence(timeout: 5))
        app.terminate()
        app.launch()
        XCTAssertTrue(row.waitForExistence(timeout: 12))
        row.tap()
        let restore = wasAcknowledged ? acknowledge : undo
        XCTAssertTrue(restore.waitForExistence(timeout: 6))
        restore.tap()
        XCTAssertTrue(restore.waitForNonExistence(timeout: 5))
    }
}
