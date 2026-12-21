import SwiftUI

/// Small capitals line above a headline.
struct Eyebrow: View {
    let text: String
    var color: Color = WColor.yellow

    var body: some View {
        Text(text.uppercased())
            .wFont(12, tracking: 1.92)
            .foregroundColor(color)
    }
}

/// Eyebrow + headline at the top of most stories.
struct StoryTitle: View {
    let eyebrow: String
    let title: String
    var eyebrowColor: Color = WColor.yellow
    var size: CGFloat = 28
    var lineHeight: CGFloat = 32

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Eyebrow(text: eyebrow, color: eyebrowColor).rise()
            Text(title)
                .wFont(size, tracking: -0.02 * size, lineHeight: lineHeight)
                .foregroundColor(.white)
                .rise(0.1)
        }
        .frame(width: 327, alignment: .leading)
        .fixedSize(horizontal: false, vertical: true)
    }
}

/// White card with a small label, a big line and an optional caption.
struct WhiteCard: View {
    let label: String
    let title: String
    var caption: String?
    var labelColor: Color = WColor.blue

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Eyebrow(text: label, color: labelColor)
            Text(title)
                .wFont(28, tracking: -0.56, lineHeight: 34)
                .foregroundColor(WColor.navy)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
                .padding(.top, 6)
            if let caption {
                Text(caption)
                    .wFont(14, .regular)
                    .foregroundColor(WColor.gray)
                    .padding(.top, 4)
            }
        }
        .padding(20)
        .frame(width: 327, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 20).fill(Color.white))
        .shadow(color: .black.opacity(0.22), radius: 10, y: 14)
        .accessibilityElement(children: .combine)
    }
}

/// Tilted pill, e.g. "Super 95 fan".
struct Chip: View {
    let text: String
    let background: Color
    let foreground: Color

    var body: some View {
        Text(text)
            .wFont(14)
            .foregroundColor(foreground)
            .lineLimit(1)
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Capsule().fill(background))
            .fixedSize()
    }
}

/// The same number three times: outline, solid, outline. Rows slide in from alternate sides.
struct EchoNumber: View {
    let text: String
    /// Counts the middle row up to this value. nil shows it still.
    var countTo: Int?
    var format: (Int) -> String = { String($0) }

    var body: some View {
        VStack(spacing: 0) {
            outline.posed { slide($0, delay: 0, from: -1.1) }.frame(width: 375, height: 112)
            middle.posed { slide($0, delay: 0.12, from: 1.1) }.frame(width: 375, height: 112)
            outline.posed { slide($0, delay: 0.24, from: -1.1) }.frame(width: 375, height: 112)
        }
        .accessibilityElement()
        .accessibilityLabel(text)
    }

    private func slide(_ time: StoryTime, delay: Double, from: Double) -> Pose {
        Pose(shiftX: from * (1 - Ease.out(time.progress(delay, 0.7))))
    }

    private var outline: some View {
        MegaText(text: text, size: 132, tracking: -6.6, fill: .clear, stroke: .white, lineWidth: 2.5, maxWidth: 345)
            .opacity(0.9)
    }

    @ViewBuilder
    private var middle: some View {
        if let countTo {
            CountUp(value: countTo, duration: 1.6) { value in
                solid(format(value))
            }
        } else {
            solid(text)
        }
    }

    private func solid(_ value: String) -> some View {
        MegaText(text: value, size: 132, tracking: -6.6, fill: WColor.yellow, maxWidth: 345)
    }
}

/// White and outline buttons on the last two stories.
struct StoryButton: View {
    let title: String
    var filled = true
    var height: CGFloat = 50
    var fontSize: CGFloat = 15
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .wFont(fontSize)
                .foregroundColor(filled ? WColor.blue : .white)
                .frame(width: 335, height: height)
                .background(Capsule().fill(filled ? Color.white : Color.clear))
                .overlay(Capsule().strokeBorder(Color.white, lineWidth: filled ? 0 : 1.5))
                .contentShape(Capsule())
        }
        .buttonStyle(PressableButtonStyle())
    }
}

/// Gives a `Text`-building closure access to the brand fonts from the environment.
struct WrappedFontsReader<Content: View>: View {
    @Environment(\.wrappedFonts) private var fonts
    @ViewBuilder var content: (WrappedFonts) -> Content
    var body: some View { content(fonts) }
}
