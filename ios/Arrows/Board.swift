import SwiftUI

private struct GridGeometry {
    let cols: Int
    let unit: CGFloat
    let origin: CGPoint

    init(_ puzzle: Puzzle, _ size: CGSize) {
        cols = puzzle.cols
        let scale = min(size.width / (CGFloat(cols) + 0.6), size.height / (CGFloat(puzzle.rows) + 0.6))
        unit = scale
        origin = CGPoint(x: (size.width - CGFloat(cols - 1) * scale) / 2,
                         y: (size.height - CGFloat(puzzle.rows - 1) * scale) / 2)
    }

    func point(_ cell: Int) -> CGPoint {
        CGPoint(x: origin.x + CGFloat(cell % cols) * unit, y: origin.y + CGFloat(cell / cols) * unit)
    }
}

struct Board: View {
    let game: Game
    var effects: [Int: Date] = [:]
    var hint: (id: Int, start: Date)?
    var onTap: ((Int) -> Void)?
    @State private var zoom: CGFloat = 1
    @State private var offset = CGSize.zero
    @GestureState private var pinch: MagnifyGesture.Value?
    @GestureState private var drag = CGSize.zero
    private static let colors = [Color(hex: 0x7F8BB0), navy, Color(hex: 0xFF6B81), Color(hex: 0xF29A27)]

    private func transform(_ size: CGSize, _ gesture: MagnifyGesture.Value?, _ translation: CGSize) -> (CGFloat, CGSize) {
        let scale = min(max(6, CGFloat(game.puzzle.cols) / 5), max(1, zoom * (gesture?.magnification ?? 1)))
        let anchor = gesture?.startAnchor ?? .center
        func axis(_ old: CGFloat, _ length: CGFloat, _ fraction: CGFloat, _ delta: CGFloat) -> CGFloat {
            let new = old * scale / zoom + length * fraction * (1 - scale / zoom) + delta
            return min(0, max(length * (1 - scale), new))
        }
        return (scale, CGSize(width: axis(offset.width, size.width, anchor.x, translation.width),
                              height: axis(offset.height, size.height, anchor.y, translation.height)))
    }

    var body: some View {
        GeometryReader { proxy in
            let size = proxy.size
            let grid = GridGeometry(game.puzzle, size)
            let (scale, pan) = transform(size, pinch, drag)
            TimelineView(.animation(paused: effects.isEmpty && hint == nil)) { frame in
                Canvas { context, _ in
                    context.translateBy(x: pan.width, y: pan.height)
                    context.scaleBy(x: scale, y: scale)
                    if onTap != nil {
                        let radius = grid.unit * 0.06
                        var dots = Path()
                        for piece in game.pieces {
                            for cell in piece.cells {
                                let p = grid.point(cell)
                                dots.addEllipse(in: CGRect(x: p.x-radius, y: p.y-radius, width: 2*radius, height: 2*radius))
                            }
                        }
                        context.fill(dots, with: .color(navy.opacity(0.2)))
                    }
                    for id in game.pieces.indices where !game.removed.contains(id) {
                        var ink = Self.colors[game.pieces[id].color]
                        var shift = 0.0
                        if let start = effects[id] {
                            let t = min(1, max(0, frame.date.timeIntervalSince(start) / 0.45))
                            shift = sin(t * 6 * .pi) * 0.09 * (1-t)
                            if t < 0.85 { ink = .red }
                        }
                        if let hint, hint.id == id {
                            let t = frame.date.timeIntervalSince(hint.start)
                            ink = .cyan.opacity(0.78 + 0.22 * cos(t * 9))
                        }
                        draw(game.pieces[id], grid, &context, ink, shift: shift)
                    }
                    for (id, start) in effects where game.removed.contains(id) {
                        let piece = game.pieces[id]
                        let distance = Double(piece.distance)
                        let duration = min(0.36, max(0.14, distance * 0.022))
                        let t = max(0, frame.date.timeIntervalSince(start) / duration)
                        if t < 1 {
                            draw(piece, grid, &context, Self.colors[piece.color], slide: distance*t*t)
                        }
                    }
                }
            }
            .contentShape(Rectangle())
            .onTapGesture { location in
                let x = (location.x - pan.width) / scale
                let y = (location.y - pan.height) / scale
                var best: Int?
                var distance = grid.unit * 0.62
                for id in game.pieces.indices where !game.removed.contains(id) {
                    for cell in game.pieces[id].cells {
                        let p = grid.point(cell)
                        let d = hypot(x - p.x, y - p.y)
                        if d < distance { best = id; distance = d }
                    }
                }
                if let best { onTap?(best) }
            }
            .gesture(MagnifyGesture().updating($pinch) { value, state, _ in state = value }
                .onEnded { (zoom, offset) = transform(size, $0, .zero) })
            .simultaneousGesture(DragGesture().updating($drag) { value, state, _ in state = value.translation }
                .onEnded { offset = transform(size, nil, $0.translation).1 })
            .clipped()
        }
    }

    private func draw(_ piece: Piece, _ grid: GridGeometry, _ context: inout GraphicsContext,
                      _ ink: Color, shift: CGFloat = 0, slide: CGFloat = 0) {
        let u = grid.unit, dx = CGFloat(piece.dx), dy = CGFloat(piece.dy)
        let points = piece.cells.map(grid.point)
        let last = points.count - 1
        func along(_ p: CGPoint, _ forward: CGFloat, _ side: CGFloat = 0) -> CGPoint {
            CGPoint(x: p.x + u * (dx * (forward + shift) - dy * side),
                    y: p.y + u * (dy * (forward + shift) + dx * side))
        }
        // The tail follows the original bends until it reaches the straight exit ray.
        let index = Int(slide)
        var line = Path()
        if index < last {
            let a = points[index], b = points[index+1], t = slide - CGFloat(index)
            line.move(to: along(CGPoint(x: a.x + (b.x-a.x)*t, y: a.y + (b.y-a.y)*t), 0))
            for p in points.dropFirst(index+1) { line.addLine(to: along(p, 0)) }
        } else {
            line.move(to: along(points[last], slide - CGFloat(last)))
        }
        line.addLine(to: along(points[last], slide))
        context.stroke(line, with: .color(ink), style: StrokeStyle(lineWidth: u*0.17, lineCap: .round, lineJoin: .round))
        var head = Path()
        head.move(to: along(points[last], slide+0.42))
        head.addLine(to: along(points[last], slide-0.02, 0.25))
        head.addLine(to: along(points[last], slide-0.02, -0.25))
        head.closeSubpath()
        context.fill(head, with: .color(ink))
    }
}
