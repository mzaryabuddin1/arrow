import Foundation

struct Puzzle: Decodable {
    let name: String
    let cols, rows: Int
    let pieces: [[Int]]

    static let records = try! String(contentsOf: Bundle.main.url(forResource: "Levels", withExtension: "jsonl")!,
                                     encoding: .utf8).split(separator: "\n")
    static func load(_ number: Int) -> Puzzle {
        try! JSONDecoder().decode(Puzzle.self, from: Data(records[number - 1].utf8))
    }
}

struct Piece {
    let color, dx, dy: Int
    let cells: [Int]
    let distance: Int
    let blockers: Set<Int>
}

struct Game {
    let puzzle: Puzzle
    let pieces: [Piece]
    private(set) var removed = Set<Int>()
    private(set) var lives = 3
    var won: Bool { removed.count == pieces.count }
    var hint: Int? { pieces.indices.first { !removed.contains($0) && pieces[$0].blockers.isSubset(of: removed) } }

    init(_ p: Puzzle) {
        puzzle = p
        var owner = [Int](repeating: -1, count: p.rows * p.cols)
        for (id, data) in p.pieces.enumerated() {
            for cell in data.dropFirst(3) { owner[cell] = id }
        }
        pieces = p.pieces.enumerated().map { id, data in
            let cells = Array(data.dropFirst(3))
            let dx = data[1], dy = data[2], head = cells.last!
            var x = head % p.cols + dx, y = head / p.cols + dy
            var blockers = Set<Int>()
            var distance = cells.count + 1
            while (0..<p.cols).contains(x) && (0..<p.rows).contains(y) {
                let other = owner[y * p.cols + x]
                if other >= 0 && other != id { blockers.insert(other) }
                distance += 1
                x += dx
                y += dy
            }
            return Piece(color: data[0], dx: dx, dy: dy, cells: cells, distance: distance, blockers: blockers)
        }
    }

    enum Move { case ignored, blocked, escaped }
    mutating func tap(_ id: Int) -> Move {
        guard lives > 0, !removed.contains(id) else { return .ignored }
        guard pieces[id].blockers.isSubset(of: removed) else {
            lives -= 1
            return .blocked
        }
        removed.insert(id)
        return .escaped
    }
}
