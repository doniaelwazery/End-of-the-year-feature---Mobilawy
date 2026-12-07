import SwiftUI

extension Animation {
    /// cubic-bezier(.22, 1, .36, 1): fast start, soft landing. Used for most entrances.
    static func wOut(_ duration: Double) -> Animation {
        .timingCurve(0.22, 1, 0.36, 1, duration: duration)
    }

    /// Springy overshoot for stickers, chips and columns.
    static func wSpring(_ duration: Double) -> Animation {
        .spring(response: duration * 0.75, dampingFraction: 0.62)
    }
}

/// Flips `isOn` to true after `delay` when the view appears, so content can
/// animate in. With Reduce Motion it starts in its final state.
struct Appear<Content: View>: View {
    var delay: Double = 0
    var animation: Animation = .wOut(0.7)
    @ViewBuilder var content: (_ isOn: Bool) -> Content

    @State private var isOn = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        content(isOn || reduceMotion)
            .onAppear {
                guard !reduceMotion else { return }
                withAnimation(animation.delay(delay)) { isOn = true }
            }
    }
}

private struct RiseModifier: ViewModifier {
    let delay: Double
    func body(content: Content) -> some View {
        Appear(delay: delay, animation: .wOut(0.7)) { on in
            content.opacity(on ? 1 : 0).offset(y: on ? 0 : 24)
        }
    }
}

private struct PopModifier: ViewModifier {
    let delay: Double
    let rotation: Double
    let duration: Double
    func body(content: Content) -> some View {
        Appear(delay: delay, animation: .wSpring(duration)) { on in
            content
                .scaleEffect(on ? 1 : 0.2)
                .rotationEffect(.degrees(on ? rotation : -12))
                .opacity(on ? 1 : 0)
        }
    }
}

/// Gentle bob used by stickers after they pop in.
private struct FloatModifier: ViewModifier {
    let delay: Double
    @State private var up = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content
            .offset(y: up ? -14 : 0)
            .rotationEffect(.degrees(up ? 8 : 0))
            .onAppear {
                guard !reduceMotion else { return }
                withAnimation(.easeInOut(duration: 1.8).repeatForever(autoreverses: true).delay(delay)) { up = true }
            }
    }
}

/// Horizontal shake used by a wrong quiz answer and the rank reveal.
struct ShakeEffect: GeometryEffect {
    var amount: CGFloat = 8
    var shakes: CGFloat = 2
    var animatableData: CGFloat

    func effectValue(size: CGSize) -> ProjectionTransform {
        ProjectionTransform(CGAffineTransform(translationX: amount * sin(animatableData * .pi * shakes * 2), y: 0))
    }
}

extension View {
    /// Fade + rise 24pt. Matches `.rise` in the prototype.
    func rise(_ delay: Double = 0) -> some View {
        modifier(RiseModifier(delay: delay))
    }

    /// Scale from 0.2 with a spring, landing on `rotation` degrees.
    func pop(_ delay: Double = 0, rotation: Double = 0, duration: Double = 0.8) -> some View {
        modifier(PopModifier(delay: delay, rotation: rotation, duration: duration))
    }

    /// Pops in, then floats forever. Used for stickers.
    func sticker(_ delay: Double, rotation: Double) -> some View {
        modifier(FloatModifier(delay: delay + 0.8))
            .pop(delay, rotation: rotation)
    }
}
