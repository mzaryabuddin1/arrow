import XCTest

final class ArrowsUITests: XCTestCase {
    func testFirstBoard() {
        let app = XCUIApplication()
        app.launchEnvironment["ARROWS_TEST_SUITE"] = UUID().uuidString
        app.launch()
        app.buttons["LEVELS"].tap()
        XCTAssertFalse(app.buttons["Level 2"].isEnabled)
        app.buttons["Level 1"].tap()
        app.buttons["Hint"].tap()
        let board = app.otherElements["board"]
        XCTAssertTrue(board.waitForExistence(timeout: 3))
        let unit = min(board.frame.width / 4.6, board.frame.height / 5.6)
        func tap(_ x: CGFloat, _ y: CGFloat) {
            board.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5))
                .withOffset(CGVector(dx: (x-1.5)*unit, dy: (y-2)*unit)).tap()
        }
        for _ in 1...3 { tap(2, 2) }
        XCTAssertTrue(app.buttons["RETRY"].waitForExistence(timeout: 3))
        app.buttons["RETRY"].tap()
        tap(0, 4)
        tap(2, 2)
        tap(3, 0)
        tap(1, 4)
        XCTAssertTrue(app.buttons["NEXT LEVEL"].waitForExistence(timeout: 3))
        app.buttons["NEXT LEVEL"].tap()
        XCTAssertTrue(app.staticTexts["LEVEL 2"].exists)
        app.terminate()
        app.launch()
        app.buttons["LEVELS"].tap()
        XCTAssertTrue(app.buttons["Level 2"].isEnabled)
    }
}
