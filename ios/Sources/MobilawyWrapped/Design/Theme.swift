import SwiftUI
import UIKit

/// Mobilawy brand colours used by the Wrap-up.
enum WColor {
    static let blue = Color(hex: 0x0C479D)
    static let electric = Color(hex: 0x1A5FC4)
    static let violet = Color(hex: 0x0A3878)
    static let navy = Color(hex: 0x001450)
    static let night = Color(hex: 0x001033)
    static let ink = Color(hex: 0x0B1A3C)
    static let red = Color(hex: 0xFE000C)
    static let darkRed = Color(hex: 0xB0000A)
    static let orange = Color(hex: 0xF05822)
    static let yellow = Color(hex: 0xF2AC33)
    static let green = Color(hex: 0x00A14D)
    static let leaf = Color(hex: 0x31A35D)
    static let deepLeaf = Color(hex: 0x22814A)
    static let gray = Color(hex: 0x6D6E71)
    static let white = Color.white
}

extension Color {
    init(hex: UInt32, opacity: Double = 1) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: opacity
        )
    }
}

/// A linear gradient using CSS angles (0° points up, 90° points right),
/// so values can be copied 1:1 from the design.
func cssLinear(_ degrees: Double, _ stops: [Gradient.Stop]) -> LinearGradient {
    let radians = degrees * .pi / 180
    let dx = sin(radians) / 2
    let dy = -cos(radians) / 2
    return LinearGradient(
        stops: stops,
        startPoint: UnitPoint(x: 0.5 - dx, y: 0.5 - dy),
        endPoint: UnitPoint(x: 0.5 + dx, y: 0.5 + dy)
    )
}

func cssLinear(_ degrees: Double, _ colors: [Color]) -> LinearGradient {
    let stops = colors.enumerated().map { index, color in
        Gradient.Stop(color: color, location: colors.count == 1 ? 0 : Double(index) / Double(colors.count - 1))
    }
    return cssLinear(degrees, stops)
}

// MARK: - Fonts

private struct WrappedFontsKey: EnvironmentKey {
    static let defaultValue = WrappedFonts()
}

extension EnvironmentValues {
    var wrappedFonts: WrappedFonts {
        get { self[WrappedFontsKey.self] }
        set { self[WrappedFontsKey.self] = newValue }
    }
}

private struct WrappedFontModifier: ViewModifier {
    @Environment(\.wrappedFonts) private var fonts
    let size: CGFloat
    let weight: WrappedFonts.Weight
    let tracking: CGFloat
    let lineHeight: CGFloat?

    func body(content: Content) -> some View {
        let uiFont = fonts.uiFont(size, weight)
        content
            .font(Font(uiFont as CTFont))
            .tracking(tracking)
            .lineSpacing(lineHeight.map { max(0, $0 - uiFont.lineHeight) } ?? 0)
            // CSS shares the extra line height above and below the text.
            .padding(.vertical, lineHeight.map { ($0 - uiFont.lineHeight) / 2 } ?? 0)
    }
}

extension View {
    /// Brand font at a fixed size. The story canvas is scaled as a whole, so text
    /// does not follow Dynamic Type (same as Instagram / Spotify stories).
    /// `tracking` is in points; `lineHeight` mirrors CSS line-height.
    func wFont(_ size: CGFloat, _ weight: WrappedFonts.Weight = .semibold, tracking: CGFloat = 0, lineHeight: CGFloat? = nil) -> some View {
        modifier(WrappedFontModifier(size: size, weight: weight, tracking: tracking, lineHeight: lineHeight))
    }

    /// Absolute placement inside a top-leading `StoryCanvas`, in design points (375 × 812).
    func at(_ x: CGFloat, _ y: CGFloat) -> some View {
        offset(x: x, y: y)
    }
}

// MARK: - Logo

struct WrappedLogo: View {
    enum Style { case white, blue }
    var style: Style = .white
    var height: CGFloat = 24

    var body: some View {
        Image(style == .white ? "WrappedLogoWhite" : "WrappedLogoBlue", bundle: .module)
            .resizable()
            .scaledToFit()
            .frame(height: height)
            .accessibilityLabel("Mobilawy")
    }
}

// MARK: - Highlighted copy

/// Renders copy where the part wrapped in `**…**` is emphasised
/// (bold, or a different colour). Lets translators move the emphasis.
func highlighted(_ source: String, emphasis: Color? = nil, bold: Bool = false, fonts: WrappedFonts, size: CGFloat) -> Text {
    let parts = source.components(separatedBy: "**")
    var result = Text("")
    for (index, part) in parts.enumerated() {
        var piece = Text(part)
        if index % 2 == 1 {
            if let emphasis { piece = piece.foregroundColor(emphasis) }
            if bold { piece = piece.font(Font(fonts.uiFont(size, .semibold) as CTFont)) }
        }
        result = result + piece
    }
    return result
}
