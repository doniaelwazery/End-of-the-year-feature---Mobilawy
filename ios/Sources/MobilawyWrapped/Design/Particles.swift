import SwiftUI

/// Confetti burst from the bottom centre, used on the rank reveal.
/// Physics match the prototype (gravity, spin), computed from elapsed time.
struct ConfettiView: View {
    var delay: Double = 0.7
    @State private var start = Date()
    @State private var pieces: [Piece] = ConfettiView.makePieces()
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    struct Piece {
        let vx, vy, w, h, rotation, spin: CGFloat
        let color: Color
    }

    var body: some View {
        if reduceMotion {
            Color.clear
        } else {
            TimelineView(.animation) { timeline in
                Canvas { context, size in
                    let t = CGFloat(timeline.date.timeIntervalSince(start) - delay)
                    guard t > 0 else { return }
                    let origin = CGPoint(x: size.width / 2, y: size.height * 0.94)
                    let gravity: CGFloat = 900
                    for piece in pieces {
                        let x = origin.x + piece.vx * t
                        let y = origin.y + piece.vy * t + 0.5 * gravity * t * t
                        guard y < size.height + 40 else { continue }
                        var copy = context
                        copy.translateBy(x: x, y: y)
                        copy.rotate(by: .radians(Double(piece.rotation + piece.spin * t)))
                        copy.fill(Path(CGRect(x: -piece.w / 2, y: -piece.h / 2, width: piece.w, height: piece.h)), with: .color(piece.color))
                    }
                }
            }
            .allowsHitTesting(false)
            .onAppear { start = Date() }
        }
    }

    static func makePieces() -> [Piece] {
        let colors = [WColor.red, WColor.blue, WColor.yellow, WColor.orange, WColor.green, WColor.white, WColor.electric]
        return (0..<140).map { _ in
            Piece(
                vx: .random(in: -390...390),
                vy: .random(in: -900 ... -420),
                w: .random(in: 4...9),
                h: .random(in: 2.5...5.5),
                rotation: .random(in: 0...6),
                spin: .random(in: -12...12),
                color: colors.randomElement() ?? WColor.yellow
            )
        }
    }
}

/// Coins falling behind the loyalty columns.
struct CoinRain: View {
    @State private var coins: [Coin] = (0..<14).map { _ in
        Coin(x: .random(in: 8...348), period: .random(in: 3...6), offset: .random(in: 0...5), opacity: .random(in: 0.35...0.85))
    }
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    struct Coin {
        let x: CGFloat
        let period: Double
        let offset: Double
        let opacity: Double
    }

    var body: some View {
        if reduceMotion {
            Color.clear
        } else {
            TimelineView(.animation) { timeline in
                Canvas { context, size in
                    guard let coin = context.resolveSymbol(id: 0) else { return }
                    let time = timeline.date.timeIntervalSinceReferenceDate
                    for item in coins {
                        let progress = ((time + item.offset).truncatingRemainder(dividingBy: item.period)) / item.period
                        var copy = context
                        copy.opacity = item.opacity
                        copy.translateBy(x: item.x + 13, y: -40 + CGFloat(progress) * (size.height + 80))
                        copy.rotate(by: .degrees(progress * 540))
                        copy.draw(coin, at: .zero, anchor: .center)
                    }
                } symbols: {
                    Sticker(kind: .coin).frame(width: 26, height: 26).tag(0)
                }
            }
            .allowsHitTesting(false)
        }
    }
}
