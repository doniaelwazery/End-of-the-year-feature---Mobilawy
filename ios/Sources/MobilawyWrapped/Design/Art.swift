import SwiftUI

/// How a shape is painted. Gradient points are in the drawing's own coordinates.
enum ArtPaint {
    case solid(Color)
    case linear(CGPoint, CGPoint, [Gradient.Stop])
    case radial(CGPoint, CGFloat, [Gradient.Stop])

    var shading: GraphicsContext.Shading {
        switch self {
        case .solid(let color):
            return .color(color)
        case .linear(let start, let end, let stops):
            return .linearGradient(Gradient(stops: stops), startPoint: start, endPoint: end)
        case .radial(let center, let radius, let stops):
            return .radialGradient(Gradient(stops: stops), center: center, startRadius: 0, endRadius: radius)
        }
    }
}

/// One shape of a drawing. Filled, or stroked when `lineWidth` is set.
struct ArtLayer {
    let path: Path
    let paint: ArtPaint
    let lineWidth: CGFloat
    let roundCap: Bool
    let blur: CGFloat
    /// Vertical squeeze around `pivotY`, for elliptical gradients.
    let squash: CGFloat
    let pivotY: CGFloat
    let group: String

    init(_ data: String, _ paint: ArtPaint, lineWidth: CGFloat = 0, roundCap: Bool = false, blur: CGFloat = 0,
         squash: CGFloat = 1, pivotY: CGFloat = 0, group: String = "") {
        self.path = Path(artData: data)
        self.paint = paint
        self.lineWidth = lineWidth
        self.roundCap = roundCap
        self.blur = blur
        self.squash = squash
        self.pivotY = pivotY
        self.group = group
    }
}

/// A vector drawing generated from `shared/art/*.svg` (see `ArtData.swift`).
struct Art {
    let size: CGSize
    let layers: [ArtLayer]

    /// `flash` whitens a named group, 0…1, e.g. the headlights ("lamp").
    func draw(in context: GraphicsContext, flash: [String: Double] = [:]) {
        for layer in layers {
            var copy = context
            if layer.blur > 0 { copy.addFilter(.blur(radius: layer.blur)) }
            if layer.squash != 1 {
                copy.translateBy(x: 0, y: layer.pivotY)
                copy.scaleBy(x: 1, y: layer.squash)
                copy.translateBy(x: 0, y: -layer.pivotY)
            }
            if layer.lineWidth > 0 {
                let style = StrokeStyle(lineWidth: layer.lineWidth, lineCap: layer.roundCap ? .round : .butt, lineJoin: .round)
                copy.stroke(layer.path, with: layer.paint.shading, style: style)
            } else {
                copy.fill(layer.path, with: layer.paint.shading, style: FillStyle(eoFill: true))
                if let amount = flash[layer.group], amount > 0 {
                    copy.fill(layer.path, with: .color(.white.opacity(min(1, amount))), style: FillStyle(eoFill: true))
                }
            }
        }
    }
}

struct ArtView: View {
    let art: Art

    init(_ art: Art) {
        self.art = art
    }

    var body: some View {
        Canvas { context, size in
            var scaled = context
            scaled.scaleBy(x: size.width / art.size.width, y: size.height / art.size.height)
            art.draw(in: scaled)
        }
        .aspectRatio(art.size.width / art.size.height, contentMode: .fit)
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}

extension Path {
    /// Reads the absolute M / L / C / Z path data written by `scripts/gen_art.py`.
    init(artData: String) {
        self.init()
        var command: Character = "M"
        var numbers: [CGFloat] = []
        var token = ""
        for character in artData + " " {
            guard character == " " || character.isLetter else {
                token.append(character)
                continue
            }
            if let number = Double(token) { numbers.append(CGFloat(number)) }
            token = ""
            if command == "M", numbers.count == 2 {
                move(to: CGPoint(x: numbers[0], y: numbers[1]))
                numbers = []
            } else if command == "L", numbers.count == 2 {
                addLine(to: CGPoint(x: numbers[0], y: numbers[1]))
                numbers = []
            } else if command == "C", numbers.count == 6 {
                addCurve(to: CGPoint(x: numbers[4], y: numbers[5]),
                         control1: CGPoint(x: numbers[0], y: numbers[1]),
                         control2: CGPoint(x: numbers[2], y: numbers[3]))
                numbers = []
            }
            if character.isLetter {
                command = character
                if character == "Z" { closeSubpath() }
            }
        }
    }
}
