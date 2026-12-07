import SwiftUI

/// The playful "Mobilawy things" floating on the stories: fuel drop, coin,
/// coupon ticket, wrench, star burst and check. Drawn as vectors so they stay
/// sharp at any size and render in the share image.
enum StickerKind {
    case drop, coin, ticket, wrench, star, check

    var viewBox: CGSize {
        switch self {
        case .drop: return CGSize(width: 100, height: 120)
        case .ticket: return CGSize(width: 120, height: 80)
        default: return CGSize(width: 100, height: 100)
        }
    }

    var defaultColor: Color {
        switch self {
        case .drop, .coin: return WColor.yellow
        case .ticket, .star: return WColor.red
        case .wrench: return WColor.yellow
        case .check: return WColor.green
        }
    }
}

struct Sticker: View {
    let kind: StickerKind
    var color: Color?
    var outline: Color = WColor.navy

    var body: some View {
        Canvas { context, size in
            let box = kind.viewBox
            context.scaleBy(x: size.width / box.width, y: size.height / box.height)
            StickerArt.draw(kind, color: color ?? kind.defaultColor, outline: outline, in: &context)
        }
        .aspectRatio(kind.viewBox.width / kind.viewBox.height, contentMode: .fit)
        .accessibilityHidden(true)
    }
}

enum StickerArt {
    static func draw(_ kind: StickerKind, color: Color, outline: Color, in context: inout GraphicsContext) {
        let line = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
        switch kind {
        case .drop:
            let drop = dropPath()
            context.fill(drop, with: .color(color))
            context.stroke(drop, with: .color(outline), style: line)
            var shine = Path()
            shine.move(to: CGPoint(x: 32, y: 74))
            shine.addCurve(to: CGPoint(x: 46, y: 94), control1: CGPoint(x: 32, y: 84), control2: CGPoint(x: 38, y: 92))
            context.stroke(shine, with: .color(.white.opacity(0.8)), style: StrokeStyle(lineWidth: 7, lineCap: .round))

        case .coin:
            let coin = Path(ellipseIn: CGRect(x: 4, y: 4, width: 92, height: 92))
            context.fill(coin, with: .color(color))
            context.stroke(coin, with: .color(outline), style: line)
            context.stroke(Path(ellipseIn: CGRect(x: 18, y: 18, width: 64, height: 64)), with: .color(outline),
                           style: StrokeStyle(lineWidth: 4, dash: [6, 6]))
            var letter = Path()
            letter.move(to: CGPoint(x: 36, y: 64))
            letter.addLine(to: CGPoint(x: 36, y: 38))
            letter.addLine(to: CGPoint(x: 50, y: 54))
            letter.addLine(to: CGPoint(x: 64, y: 38))
            letter.addLine(to: CGPoint(x: 64, y: 64))
            context.stroke(letter, with: .color(outline), style: StrokeStyle(lineWidth: 7, lineCap: .round, lineJoin: .round))

        case .ticket:
            let ticket = ticketPath()
            context.fill(ticket, with: .color(color))
            context.stroke(ticket, with: .color(outline), style: line)
            var perforation = Path()
            perforation.move(to: CGPoint(x: 80, y: 10))
            perforation.addLine(to: CGPoint(x: 80, y: 70))
            context.stroke(perforation, with: .color(outline), style: StrokeStyle(lineWidth: 4, dash: [6, 6]))
            context.draw(Text("%").font(.system(size: 26, weight: .bold)).foregroundColor(outline),
                         at: CGPoint(x: 40, y: 41), anchor: .center)

        case .wrench:
            // Outline is drawn as a wide stroke under the fill, so overlapping
            // parts merge into one clean silhouette.
            let handle = Path(roundedRect: CGRect(x: -32, y: -9, width: 64, height: 18), cornerRadius: 9)
                .applying(CGAffineTransform(rotationAngle: -.pi / 4).concatenating(CGAffineTransform(translationX: 36, y: 64)))
            let head = Path(ellipseIn: CGRect(x: 44, y: 8, width: 48, height: 48))
            let hole = Path(ellipseIn: CGRect(x: 59, y: 23, width: 18, height: 18))
            context.stroke(handle, with: .color(outline), lineWidth: 10)
            context.stroke(head, with: .color(outline), lineWidth: 10)
            context.fill(handle, with: .color(color))
            context.fill(head, with: .color(color))
            context.fill(hole, with: .color(outline))

        case .star:
            let star = starPath()
            context.fill(star, with: .color(color))
            context.stroke(star, with: .color(outline), style: StrokeStyle(lineWidth: 4, lineJoin: .round))

        case .check:
            let circle = Path(ellipseIn: CGRect(x: 4, y: 4, width: 92, height: 92))
            context.fill(circle, with: .color(color))
            context.stroke(circle, with: .color(outline), style: line)
            var tick = Path()
            tick.move(to: CGPoint(x: 30, y: 52))
            tick.addLine(to: CGPoint(x: 44, y: 66))
            tick.addLine(to: CGPoint(x: 70, y: 36))
            context.stroke(tick, with: .color(.white), style: StrokeStyle(lineWidth: 10, lineCap: .round, lineJoin: .round))
        }
    }

    /// Fuel drop, viewBox 100 × 120.
    static func dropPath() -> Path {
        var path = Path()
        path.move(to: CGPoint(x: 50, y: 4))
        path.addCurve(to: CGPoint(x: 12, y: 78), control1: CGPoint(x: 50, y: 4), control2: CGPoint(x: 12, y: 52))
        path.addCurve(to: CGPoint(x: 50, y: 116), control1: CGPoint(x: 12, y: 99), control2: CGPoint(x: 29, y: 116))
        path.addCurve(to: CGPoint(x: 88, y: 78), control1: CGPoint(x: 71, y: 116), control2: CGPoint(x: 88, y: 99))
        path.addCurve(to: CGPoint(x: 50, y: 4), control1: CGPoint(x: 88, y: 52), control2: CGPoint(x: 50, y: 4))
        path.closeSubpath()
        return path
    }

    /// Coupon with rounded corners and a half-circle notch on each side, viewBox 120 × 80.
    static func ticketPath() -> Path {
        let k: CGFloat = 7.73 // 14 × 0.552 (circle-to-bezier constant)
        var path = Path()
        path.move(to: CGPoint(x: 8, y: 4))
        path.addLine(to: CGPoint(x: 112, y: 4))
        path.addArc(tangent1End: CGPoint(x: 116, y: 4), tangent2End: CGPoint(x: 116, y: 8), radius: 4)
        path.addLine(to: CGPoint(x: 116, y: 26))
        path.addCurve(to: CGPoint(x: 102, y: 40), control1: CGPoint(x: 116 - k, y: 26), control2: CGPoint(x: 102, y: 40 - k))
        path.addCurve(to: CGPoint(x: 116, y: 54), control1: CGPoint(x: 102, y: 40 + k), control2: CGPoint(x: 116 - k, y: 54))
        path.addLine(to: CGPoint(x: 116, y: 72))
        path.addArc(tangent1End: CGPoint(x: 116, y: 76), tangent2End: CGPoint(x: 112, y: 76), radius: 4)
        path.addLine(to: CGPoint(x: 8, y: 76))
        path.addArc(tangent1End: CGPoint(x: 4, y: 76), tangent2End: CGPoint(x: 4, y: 72), radius: 4)
        path.addLine(to: CGPoint(x: 4, y: 54))
        path.addCurve(to: CGPoint(x: 18, y: 40), control1: CGPoint(x: 4 + k, y: 54), control2: CGPoint(x: 18, y: 40 + k))
        path.addCurve(to: CGPoint(x: 4, y: 26), control1: CGPoint(x: 18, y: 40 - k), control2: CGPoint(x: 4 + k, y: 26))
        path.addLine(to: CGPoint(x: 4, y: 8))
        path.addArc(tangent1End: CGPoint(x: 4, y: 4), tangent2End: CGPoint(x: 8, y: 4), radius: 4)
        path.closeSubpath()
        return path
    }

    /// 12-point burst, viewBox 100 × 100.
    static func starPath() -> Path {
        var path = Path()
        for index in 0..<24 {
            let radius: CGFloat = index.isMultiple(of: 2) ? 49 : 36
            let angle = CGFloat(index) / 24 * .pi * 2 - .pi / 2
            let point = CGPoint(x: 50 + radius * cos(angle), y: 50 + radius * sin(angle))
            if index == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
    }
}

/// Shape version of the burst, for clipping and backgrounds.
struct BurstShape: Shape {
    func path(in rect: CGRect) -> Path {
        StickerArt.starPath().applying(CGAffineTransform(scaleX: rect.width / 100, y: rect.height / 100))
    }
}

/// Ticket outline with side notches, used for the offer coupons.
struct CouponShape: Shape {
    var notchRadius: CGFloat = 12
    var cornerRadius: CGFloat = 16

    func path(in rect: CGRect) -> Path {
        var path = Path(roundedRect: rect, cornerRadius: cornerRadius)
        let r = notchRadius
        path.addEllipse(in: CGRect(x: rect.minX - r, y: rect.midY - r, width: r * 2, height: r * 2))
        path.addEllipse(in: CGRect(x: rect.maxX - r, y: rect.midY - r, width: r * 2, height: r * 2))
        return path
    }
}
