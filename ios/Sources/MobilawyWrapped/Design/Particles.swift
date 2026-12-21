import SwiftUI

/// Confetti that bursts from the star on the rank reveal. Same physics as the
/// prototype (per 1/60 s: gravity 0.25pt, 1% air drag), computed from the story time.
struct ConfettiView: View {
    var delay: Double = 0.7
    @State private var pieces: [Piece] = ConfettiView.makePieces()

    struct Piece {
        /// Points per 1/60 s.
        let vx, vy: Double
        let w, h: CGFloat
        let rotation, spin: Double
        let color: Color
    }

    var body: some View {
        Clocked { time in
            Canvas { context, _ in
                let frames = (time.seconds - delay) * 60
                guard !time.isStill, frames > 0, frames < 400 else { return }
                let drag = 0.99 * (1 - pow(0.99, frames)) / 0.01
                for piece in pieces {
                    let x = 187.5 + piece.vx * drag
                    let y = 380 + piece.vy * frames + 0.125 * frames * frames
                    guard y < 850 else { continue }
                    var copy = context
                    copy.translateBy(x: CGFloat(x), y: CGFloat(y))
                    copy.rotate(by: .radians(piece.rotation + piece.spin * frames))
                    copy.fill(Path(CGRect(x: -piece.w / 2, y: -piece.h / 2, width: piece.w, height: piece.h)), with: .color(piece.color))
                }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    static func makePieces() -> [Piece] {
        let colors = [WColor.red, WColor.blue, WColor.yellow, WColor.orange, WColor.green, WColor.white, WColor.electric]
        return (0..<140).map { _ in
            Piece(
                vx: .random(in: -6.5...6.5),
                vy: .random(in: -15 ... -7),
                w: .random(in: 4...9),
                h: .random(in: 2.5...5.5),
                rotation: .random(in: 0...6),
                spin: .random(in: -0.2...0.2),
                color: colors.randomElement() ?? WColor.yellow
            )
        }
    }
}

/// Six rockets on a 3.6 s loop. Each shoots up, flashes and bursts into
/// 14 streaks and 8 sparkling dots.
struct FireworksView: View {
    private struct Burst {
        let x, y: CGFloat
        let color: Color
        let delay: Double
        let radius: Double
    }

    private static let bursts: [Burst] = [
        .init(x: 95, y: 175, color: WColor.yellow, delay: 0, radius: 62),
        .init(x: 285, y: 150, color: WColor.red, delay: 0.6, radius: 70),
        .init(x: 190, y: 300, color: .white, delay: 1.2, radius: 56),
        .init(x: 70, y: 380, color: WColor.green, delay: 1.8, radius: 52),
        .init(x: 310, y: 360, color: WColor.yellow, delay: 2.4, radius: 58),
        .init(x: 185, y: 125, color: Color(hex: 0x7FC4FF), delay: 3, radius: 48)
    ]
    private static let ease = CubicBezier(0.15, 0.7, 0.3, 1)

    var body: some View {
        Clocked { time in
            Canvas { context, _ in
                for burst in Self.bursts {
                    guard let phase = time.phase(burst.delay, 3.6), phase < 0.65 else { continue }
                    var copy = context
                    copy.translateBy(x: burst.x, y: burst.y)
                    Self.drawRocket(burst, phase, in: copy)
                    Self.drawFlash(burst, phase, in: copy)
                    copy.drawLayer { layer in
                        layer.addFilter(.shadow(color: burst.color, radius: 4))
                        Self.drawSparks(burst, phase, in: layer)
                        Self.drawDots(burst, phase, in: layer)
                    }
                }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    private static func drawRocket(_ burst: Burst, _ phase: Double, in base: GraphicsContext) {
        let opacity = keyframes(phase, Ease.linear, [(0, 0), (0.02, 1), (0.16, 1), (0.17, 0), (1, 0)])
        guard opacity > 0 else { return }
        var context = base
        context.opacity = opacity
        context.translateBy(x: 0, y: (812 - burst.y) * CGFloat(max(0, 1 - phase / 0.16)))
        context.fill(
            Path(roundedRect: CGRect(x: -1.5, y: 0, width: 3, height: 18), cornerRadius: 1.5),
            with: .linearGradient(Gradient(colors: [burst.color, burst.color.opacity(0)]), startPoint: .zero, endPoint: CGPoint(x: 0, y: 18))
        )
    }

    private static func drawFlash(_ burst: Burst, _ phase: Double, in base: GraphicsContext) {
        let opacity = keyframes(phase, Ease.easeOut, [(0, 0), (0.16, 0), (0.18, 1), (0.28, 0), (1, 0)])
        guard opacity > 0 else { return }
        let scale = CGFloat(keyframes(phase, Ease.easeOut, [(0, 0.2), (0.16, 0.2), (0.18, 1), (0.28, 1.6), (1, 1.6)]))
        var context = base
        context.opacity = opacity
        context.scaleBy(x: scale, y: scale)
        context.fill(Path(ellipseIn: CGRect(x: -20, y: -20, width: 40, height: 40)), with: .radialGradient(
            Gradient(stops: [
                .init(color: .white, location: 0),
                .init(color: burst.color, location: 0.35),
                .init(color: burst.color.opacity(0), location: 0.7)
            ]),
            center: .zero, startRadius: 0, endRadius: 28.3
        ))
    }

    private static func drawSparks(_ burst: Burst, _ phase: Double, in base: GraphicsContext) {
        let opacity = keyframes(phase, ease, [(0, 0), (0.16, 0), (0.18, 1), (0.42, 1), (0.58, 0), (1, 0)])
        guard opacity > 0 else { return }
        let distance = CGFloat(keyframes(phase, ease, [(0, 0), (0.16, 0), (0.42, burst.radius), (0.58, burst.radius * 1.2)]))
        let stretch = CGFloat(keyframes(phase, ease, [(0, 0.3), (0.16, 0.3), (0.42, 1), (0.58, 0.3)]))
        let drop = CGFloat(keyframes(phase, ease, [(0, 0), (0.42, 0), (0.58, 8)]))
        let streak = Path(roundedRect: CGRect(x: distance, y: drop - 1.5, width: 14 * stretch, height: 3), cornerRadius: min(1.5, 7 * stretch))
        for index in 0..<14 {
            var context = base
            context.opacity = opacity
            context.rotate(by: .degrees(Double(index) * 360 / 14))
            context.fill(streak, with: .color(burst.color))
        }
    }

    private static func drawDots(_ burst: Burst, _ phase: Double, in base: GraphicsContext) {
        let opacity = keyframes(phase, ease, [(0, 0), (0.18, 0), (0.22, 1), (0.46, 1), (0.52, 0.3), (0.56, 1), (0.64, 0), (1, 0)])
        guard opacity > 0 else { return }
        let distance = CGFloat(keyframes(phase, ease, [(0, 0), (0.18, 0), (0.46, burst.radius * 0.6), (0.64, burst.radius * 0.7)]))
        let drop = CGFloat(keyframes(phase, ease, [(0, 0), (0.46, 0), (0.64, 10)]))
        let dot = Path(ellipseIn: CGRect(x: distance, y: drop - 2, width: 4, height: 4))
        for index in 0..<8 {
            var context = base
            context.opacity = opacity
            context.rotate(by: .degrees(22 + Double(index) * 45))
            context.fill(dot, with: .color(.white))
        }
    }
}
