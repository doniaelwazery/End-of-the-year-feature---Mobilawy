import SwiftUI

/// Stands in for the cards at the top of Mobilawy Home: the Wrap-up card and the
/// KM reading card, side by side. The next card peeks in so people know to swipe.
/// When the KM card is dismissed, show the banner alone (98pt, full width).
struct HomeCarousel<Banner: View>: View {
    static var cardHeight: CGFloat { 117 }

    private let banner: Banner
    private let onDismissKM: () -> Void
    @State private var page = 0

    init(@ViewBuilder banner: () -> Banner, onDismissKM: @escaping () -> Void) {
        self.banner = banner()
        self.onDismissKM = onDismissKM
    }

    var body: some View {
        VStack(spacing: 0) {
            GeometryReader { geo in
                // 303pt on a 375pt screen: 20 margin, 12 gap and 40 of the next card.
                let width = max(0, geo.size.width - 72)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        banner.frame(width: width)
                        kmCard.frame(width: width)
                    }
                    .snapTargets()
                    .padding(.vertical, 14) // room for the ring and the shadow
                    .background(GeometryReader { row in
                        let offset = -row.frame(in: .named("carousel")).minX
                        Color.clear.onChange(of: offset > width / 2) { page = $0 ? 1 : 0 }
                    })
                }
                .coordinateSpace(name: "carousel")
                .snapsToCards()
            }
            .frame(height: Self.cardHeight + 28)

            HStack(spacing: 8) {
                ForEach(0..<2, id: \.self) { index in
                    Capsule()
                        .fill(index == page ? CarouselColor.blue : CarouselColor.dot)
                        .frame(width: index == page ? 18 : 6, height: 6)
                }
            }
            .animation(.easeOut(duration: 0.25), value: page)
            .accessibilityHidden(true)
        }
    }

    /// Placeholder. The real app keeps its own KM card here.
    private var kmCard: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Update KM Reading!").font(.headline)
            Text("Get recommendations, reminders, and a tailored plan.").font(.footnote).frame(maxWidth: 180, alignment: .leading)
            Text("Update Now >").font(.subheadline.weight(.semibold))
        }
        .foregroundColor(.white)
        .padding(.leading, 18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .frame(height: Self.cardHeight)
        .background(
            RoundedRectangle(cornerRadius: 12)
                .fill(CarouselColor.kmGradient)
                .background(RoundedRectangle(cornerRadius: 12).fill(Color.white))
        )
        .overlay(alignment: .topTrailing) {
            Button(action: onDismissKM) {
                Image(systemName: "xmark").foregroundColor(CarouselColor.blue).frame(width: 44, height: 44)
            }
            .accessibilityLabel("Dismiss KM reading card")
        }
    }
}

private enum CarouselColor {
    static let blue = Color(red: 12 / 255, green: 71 / 255, blue: 157 / 255)
    /// The KM card's gradient, exactly as in Figma: brand blue fading over white.
    static let kmGradient = LinearGradient(stops: [
        .init(color: blue, location: 0.0313),
        .init(color: blue.opacity(0.75), location: 0.334),
        .init(color: blue.opacity(0.495), location: 0.5855),
        .init(color: blue.opacity(0.271), location: 0.8557),
        .init(color: blue.opacity(0.1), location: 1)
    ], startPoint: .leading, endPoint: .trailing)
    static let dot = Color(red: 185 / 255, green: 203 / 255, blue: 230 / 255)
}

private extension View {
    /// Card-by-card snapping needs iOS 17. On iOS 16 the row scrolls freely.
    /// The 20pt side margin is a content margin on iOS 17, so snapped cards keep it.
    @ViewBuilder
    func snapsToCards() -> some View {
        if #available(iOS 17.0, *) {
            contentMargins(.horizontal, 20, for: .scrollContent).scrollTargetBehavior(.viewAligned)
        } else {
            self
        }
    }

    @ViewBuilder
    func snapTargets() -> some View {
        if #available(iOS 17.0, *) { scrollTargetLayout() } else { padding(.horizontal, 20) }
    }
}
