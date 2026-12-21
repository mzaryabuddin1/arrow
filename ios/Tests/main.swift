import Foundation

precondition(Puzzle.records.count == 300)
var count = 0
for n in 1...300 {
    var game = Game(.load(n))
    precondition(!game.won)
    if let id = game.pieces.firstIndex(where: { !$0.blockers.isEmpty }) {
        var loss = game
        for _ in 1...3 { precondition(loss.tap(id) == .blocked) }
        precondition(loss.lives == 0 && loss.tap(game.hint!) == .ignored)
    }
    while let id = game.hint {
        precondition(game.tap(id) == .escaped && game.tap(id) == .ignored)
        count += 1
    }
    precondition(game.won && game.lives == 3, "Unsolvable level \(n)")
}
print("Solved 300 levels, \(count) arrows")
