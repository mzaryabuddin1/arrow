import SwiftUI

extension Color {
    init(hex: Int) {
        self.init(red: Double(hex >> 16) / 255, green: Double(hex >> 8 & 255) / 255, blue: Double(hex & 255) / 255)
    }
}

let navy = Color(hex: 0x141B34)
let pink = Color(hex: 0xFF387F)
let panel = Color(hex: 0xF5F6FB)
let candy = LinearGradient(colors: [pink, Color(hex: 0xFF903D)], startPoint: .leading, endPoint: .trailing)
let total = Puzzle.records.count
private let progressStore: UserDefaults = {
    #if DEBUG
    if let suite = ProcessInfo.processInfo.environment["ARROWS_TEST_SUITE"] {
        return UserDefaults(suiteName: suite)!
    }
    #endif
    return .standard
}()

@main
struct ArrowsApp: App {
    var body: some Scene { WindowGroup { RootView().preferredColorScheme(.light) } }
}

enum Screen: Equatable { case home, levels, play(Int) }

struct RootView: View {
    @AppStorage("cleared", store: progressStore) private var cleared = 0
    @State private var screen = Screen.home
    private var next: Int { min(total, cleared + 1) }

    var body: some View {
        Group {
            switch screen {
            case .home:
                Home(next: next, screen: $screen)
            case .levels:
                VStack {
                    ZStack {
                        Text("LEVELS   \(cleared)/\(total)").font(.title3.bold())
                        HStack {
                            circle("chevron.left", "Home") { screen = .home }
                            Spacer()
                        }
                    }.padding(.top, 8)
                    ScrollViewReader { reader in
                        ScrollView {
                            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: 5), spacing: 10) {
                                ForEach(1...total, id: \.self) { n in
                                    let locked = n > next
                                    let extreme = n.isMultiple(of: 4)
                                    Button { screen = .play(n) } label: {
                                        Circle().fill(n <= cleared ? Color(hex: 0xD0D5F5) : panel)
                                            .overlay { if n == cleared + 1 { Circle().fill(candy) } }
                                            .overlay { if extreme { Circle().strokeBorder(pink, lineWidth: 3) } }
                                            .overlay {
                                                if locked {
                                                    Image(systemName: extreme ? "flame.fill" : "lock.fill")
                                                        .foregroundStyle(extreme ? pink : navy.opacity(0.35))
                                                } else {
                                                    Text("\(n)").bold().foregroundStyle(n == cleared + 1 ? .white : navy)
                                                }
                                            }
                                    }.disabled(locked).id(n).accessibilityLabel("Level \(n)")
                                }
                            }.padding(.vertical)
                        }.onAppear { reader.scrollTo(next, anchor: .center) }
                    }
                }.padding(.horizontal)
            case .play(let n):
                Play(number: n, screen: $screen, cleared: $cleared).id(n)
            }
        }
        .foregroundStyle(navy)
        .buttonStyle(.plain)
        .fontDesign(.rounded)
    }
}

func circle(_ symbol: String, _ label: String, action: @escaping () -> Void) -> some View {
    Button(action: action) {
        Image(systemName: symbol).font(.title3.bold()).foregroundStyle(Color(hex: 0x4A5390))
            .frame(width: 46, height: 46).background(Color(hex: 0xDCE0FC), in: Circle())
    }.accessibilityLabel(label)
}

func pill(_ title: String, filled: Bool = true, action: @escaping () -> Void) -> some View {
    Button(action: action) {
        Text(title).font(.title3.weight(.heavy)).foregroundStyle(filled ? .white : navy)
            .frame(maxWidth: .infinity).frame(height: 60)
            .background {
                if filled { Capsule().fill(candy).shadow(color: pink.opacity(0.28), radius: 9, y: 6) }
                else { Capsule().strokeBorder(navy, lineWidth: 2) }
            }
    }
}

func drops(_ lives: Int) -> some View {
    HStack(spacing: 9) {
        ForEach(0..<3) { i in
            Image(systemName: "drop.fill").font(.system(size: 32))
                .foregroundStyle(i < lives ? Color(hex: 0x26BAFF) : Color(hex: 0xDCE0EF))
                .overlay {
                    if i < lives { Capsule().fill(.white.opacity(0.85)).frame(width: 3, height: 8).rotationEffect(.degrees(22)).offset(x: -6, y: 1) }
                }
        }
    }.accessibilityElement(children: .ignore).accessibilityLabel("\(lives) drops left")
}

struct Home: View {
    let next: Int
    @Binding var screen: Screen
    @State private var bob = false
    @Environment(\.accessibilityReduceMotion) private var reduce
    private static let preview = Game(.load(7))

    var body: some View {
        VStack(spacing: 14) {
            Text("ARROWS").font(.system(size: 56, weight: .black, design: .rounded))
                .foregroundStyle(LinearGradient(colors: [.orange, pink, .cyan], startPoint: .leading, endPoint: .trailing))
                .scaleEffect(bob ? 1.04 : 0.97)
                .onAppear {
                    if !reduce { withAnimation(.easeInOut(duration: 1.1).repeatForever()) { bob = true } }
                }
            Text("SLIDE · ESCAPE · DON'T CRASH").tracking(1.7).font(.footnote.bold())
                .foregroundStyle(navy.opacity(0.65)).lineLimit(1).minimumScaleFactor(0.7)
            drops(3)
            Board(game: Self.preview).allowsHitTesting(false).padding(.vertical, 10)
            pill("▶  PLAY · LEVEL \(next)") { screen = .play(next) }
            pill("LEVELS", filled: false) { screen = .levels }
        }.padding(28)
    }
}

struct Play: View {
    let number: Int
    @Binding var screen: Screen
    @Binding var cleared: Int
    @State private var game: Game
    @State private var attempt = 0
    @State private var effects: [Int: Date] = [:]
    @State private var hint: (id: Int, start: Date)?
    @State private var finished = false

    init(number: Int, screen: Binding<Screen>, cleared: Binding<Int>) {
        self.number = number
        _screen = screen
        _cleared = cleared
        _game = State(initialValue: Game(.load(number)))
    }

    func restart() {
        attempt += 1
        game = Game(game.puzzle)
        effects = [:]
        hint = nil
        finished = false
    }

    func tap(_ id: Int) {
        let result = game.tap(id)
        guard result != .ignored else { return }
        hint = nil
        let start = Date()
        effects[id] = start
        if result == .blocked { UINotificationFeedbackGenerator().notificationOccurred(.error) }
        else { UIImpactFeedbackGenerator(style: .light).impactOccurred() }
        if game.won { cleared = max(cleared, number) }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.46) {
            if effects[id] == start { effects[id] = nil }
        }
    }

    var body: some View {
        VStack(spacing: 10) {
            HStack {
                circle("chevron.left", "Home") { screen = .home }
                circle("arrow.clockwise", "Restart", action: restart)
                Spacer()
                Text("LEVEL \(number)").font(.headline.bold()).foregroundStyle(.white)
                    .padding(.horizontal, 18).padding(.vertical, 8).background(candy, in: Capsule())
                Spacer()
                circle("lightbulb.fill", "Hint") {
                    if let id = game.hint { hint = (id, Date()) }
                }
            }.padding(.horizontal, 6)
            drops(game.lives)
            Divider()
            if number % 4 == 0 {
                Text("🔥 EXTREME · \(game.puzzle.name.uppercased()) · Pinch to zoom")
                    .font(.footnote.bold()).foregroundStyle(pink)
            } else if number <= 2 {
                Text("Tap an arrow to slide it out. If something is in its way, you lose a drop!")
                    .font(.subheadline).multilineTextAlignment(.center).foregroundStyle(navy.opacity(0.7)).padding(.horizontal)
            }
            Board(game: game, effects: effects, hint: hint, onTap: tap)
                .accessibilityElement(children: .ignore).accessibilityIdentifier("board").id(attempt).padding(6).background(panel).clipShape(RoundedRectangle(cornerRadius: 26))
        }
        .padding(10)
        .task(id: hint?.start) {
            guard hint != nil else { return }
            try? await Task.sleep(for: .seconds(1.8))
            if !Task.isCancelled { hint = nil }
        }
        .task(id: game.won || game.lives == 0) {
            guard game.won || game.lives == 0 else { return }
            try? await Task.sleep(for: .seconds(game.won ? 0.38 : 0.6))
            guard !Task.isCancelled else { return }
            if game.won { UINotificationFeedbackGenerator().notificationOccurred(.success) }
            finished = true
        }
        .overlay {
            if finished {
                ZStack {
                    navy.opacity(0.65).ignoresSafeArea().onTapGesture {}
                    VStack(spacing: 16) {
                        Text(game.won ? "LEVEL CLEARED!" : "OUT OF DROPS")
                            .font(.title.weight(.black)).foregroundStyle(candy).lineLimit(1).minimumScaleFactor(0.7)
                        Text(game.won ? "Awesome! 🎉" : "Don't give up!")
                        pill(game.won ? (number == total ? "LEVELS" : "NEXT LEVEL") : "RETRY") {
                            if game.won { screen = number == total ? .levels : .play(number + 1) }
                            else { restart() }
                        }
                        pill("MENU", filled: false) { screen = .home }
                    }.padding(26).background(.white, in: RoundedRectangle(cornerRadius: 32)).padding(28)
                    if game.won { Confetti().allowsHitTesting(false) }
                }
            }
        }
    }
}

struct Confetti: View {
    @State private var falling = false
    var body: some View {
        GeometryReader { size in
            ForEach(0..<90) { i in
                Capsule().fill([pink, .yellow, .cyan, .purple, .green][i % 5])
                    .frame(width: 8, height: 14)
                    .rotationEffect(.degrees(falling ? Double(i * 37) : 0))
                    .position(x: size.size.width * CGFloat(i * 43 % 91) / 91, y: falling ? size.size.height + 100 : -100)
                    .animation(.easeIn(duration: 1.8).delay(Double(i % 13) / 16), value: falling)
            }
        }.onAppear { falling = true }
    }
}
