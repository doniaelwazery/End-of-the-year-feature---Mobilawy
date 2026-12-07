import SwiftUI
import UIKit
import CoreText

/// Text drawn from its glyph outlines, so it can be stroked (hollow "outline"
/// type from the design) and still render inside `ImageRenderer` for sharing.
struct OutlinedText: View {
    let text: String
    let size: CGFloat
    var weight: WrappedFonts.Weight = .semibold
    var tracking: CGFloat = 0
    var stroke: Color = .white
    var lineWidth: CGFloat = 2
    var fill: Color = .clear
    /// Shrinks the glyphs to fit this width, if set.
    var maxWidth: CGFloat? = nil

    @Environment(\.wrappedFonts) private var fonts

    var body: some View {
        let glyphs = GlyphPath.make(text, font: fonts.uiFont(size, weight), tracking: tracking)
        let scale = maxWidth.map { glyphs.size.width > $0 && glyphs.size.width > 0 ? $0 / glyphs.size.width : 1 } ?? 1
        ZStack(alignment: .topLeading) {
            PathShape(path: glyphs.path).fill(fill)
            PathShape(path: glyphs.path).stroke(stroke, style: StrokeStyle(lineWidth: lineWidth / scale, lineJoin: .round))
        }
        .frame(width: glyphs.size.width, height: glyphs.size.height, alignment: .topLeading)
        .scaleEffect(scale, anchor: .topLeading)
        .frame(width: glyphs.size.width * scale, height: glyphs.size.height * scale, alignment: .topLeading)
        .accessibilityLabel(text)
    }
}

/// Oversized numbers ("1,320", "5%"). Sized to the visible ink, not the font's
/// line box, so huge type sits exactly where the design puts it whatever the
/// font metrics. Optional fill and stroke.
struct MegaText: View {
    let text: String
    let size: CGFloat
    var tracking: CGFloat = 0
    var fill: Color = .white
    var stroke: Color? = nil
    var lineWidth: CGFloat = 2
    /// Shrinks to fit this width, if set.
    var maxWidth: CGFloat? = nil

    @Environment(\.wrappedFonts) private var fonts

    var body: some View {
        let glyphs = GlyphPath.make(text, font: fonts.uiFont(size, .semibold), tracking: tracking)
        let ink = glyphs.path.boundingRect
        let rect = ink.isNull || ink.isInfinite ? .zero : ink
        let path = glyphs.path.offsetBy(dx: -rect.minX, dy: -rect.minY)
        let scale = maxWidth.map { rect.width > $0 && rect.width > 0 ? $0 / rect.width : 1 } ?? 1
        ZStack(alignment: .topLeading) {
            PathShape(path: path).fill(fill)
            if let stroke {
                PathShape(path: path).stroke(stroke, style: StrokeStyle(lineWidth: lineWidth / scale, lineJoin: .round))
            }
        }
        .frame(width: rect.width, height: rect.height, alignment: .topLeading)
        .scaleEffect(scale, anchor: .topLeading)
        .frame(width: rect.width * scale, height: rect.height * scale, alignment: .topLeading)
        .accessibilityLabel(text)
    }
}

struct PathShape: Shape {
    let path: Path
    func path(in rect: CGRect) -> Path { path }
}

enum GlyphPath {
    /// Builds a single path for `text` with the baseline at the font ascent,
    /// so (0, 0) is the top-left of the line box.
    static func make(_ text: String, font: UIFont, tracking: CGFloat) -> (path: Path, size: CGSize) {
        let attributed = NSAttributedString(string: text, attributes: [.font: font, .kern: tracking])
        let line = CTLineCreateWithAttributedString(attributed)
        var ascent: CGFloat = 0
        var descent: CGFloat = 0
        var leading: CGFloat = 0
        let width = CGFloat(CTLineGetTypographicBounds(line, &ascent, &descent, &leading))

        let result = CGMutablePath()
        let runs = (CTLineGetGlyphRuns(line) as? [CTRun]) ?? []
        for run in runs {
            let attributes = CTRunGetAttributes(run) as NSDictionary
            let runFont: CTFont
            if let value = attributes[kCTFontAttributeName as String] {
                runFont = value as! CTFont // swiftlint:disable:this force_cast
            } else {
                runFont = font as CTFont
            }
            let count = CTRunGetGlyphCount(run)
            var glyphs = [CGGlyph](repeating: 0, count: count)
            var positions = [CGPoint](repeating: .zero, count: count)
            CTRunGetGlyphs(run, CFRange(location: 0, length: count), &glyphs)
            CTRunGetPositions(run, CFRange(location: 0, length: count), &positions)
            for index in 0..<count {
                guard let glyph = CTFontCreatePathForGlyph(runFont, glyphs[index], nil) else { continue }
                // Core Text is y-up; flip into SwiftUI's y-down space.
                let transform = CGAffineTransform(a: 1, b: 0, c: 0, d: -1, tx: positions[index].x, ty: ascent - positions[index].y)
                result.addPath(glyph, transform: transform)
            }
        }
        return (Path(result), CGSize(width: ceil(max(0, width)), height: ceil(ascent + descent)))
    }
}
