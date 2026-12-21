import SwiftUI

/// CSS `cubic-bezier(x1, y1, x2, y2)`, so the prototype's curves can be used as they are.
struct CubicBezier {
    let x1: Double, y1: Double, x2: Double, y2: Double

    init(_ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double) {
        self.x1 = x1
        self.y1 = y1
        self.x2 = x2
        self.y2 = y2
    }

    func callAsFunction(_ x: Double) -> Double {
        if x <= 0 { return 0 }
        if x >= 1 { return 1 }
        var low = 0.0
        var high = 1.0
        var t = x
        for _ in 0..<22 {
            let value = Self.point(t, x1, x2)
            if abs(value - x) < 0.00001 { break }
            if value < x { low = t } else { high = t }
            t = (low + high) / 2
        }
        return Self.point(t, y1, y2)
    }

    private static func point(_ t: Double, _ a: Double, _ b: Double) -> Double {
        let u = 1 - t
        let first = 3 * u * u * t * a
        let second = 3 * u * t * t * b
        return first + second + t * t * t
    }
}

/// The curves used by the prototype.
enum Ease {
    static let linear = CubicBezier(0, 0, 1, 1)
    static let standard = CubicBezier(0.25, 0.1, 0.25, 1)
    static let easeIn = CubicBezier(0.42, 0, 1, 1)
    static let easeOut = CubicBezier(0, 0, 0.58, 1)
    static let inOut = CubicBezier(0.42, 0, 0.58, 1)
    /// Fast start, soft landing (`--out`).
    static let out = CubicBezier(0.22, 1, 0.36, 1)
    /// Overshoot (`--spring`).
    static let spring = CubicBezier(0.34, 1.56, 0.64, 1)
}

/// CSS keyframes for one property: `progress` 0…1 through `stops` (position, value).
/// Like CSS, the curve is applied inside each segment.
func keyframes(_ progress: Double, _ ease: CubicBezier, _ stops: [(at: Double, value: Double)]) -> Double {
    guard let first = stops.first, let last = stops.last else { return 0 }
    if progress <= first.at { return first.value }
    if progress >= last.at { return last.value }
    for index in 1..<stops.count where progress <= stops[index].at {
        let a = stops[index - 1]
        let b = stops[index]
        let span = b.at - a.at
        guard span > 0 else { return b.value }
        return a.value + (b.value - a.value) * ease((progress - a.at) / span)
    }
    return last.value
}

/// The time every animation in a story reads. It stops while the story is paused,
/// so holding a finger down freezes the whole picture, like the prototype.
final class StoryClock {
    private var accumulated: TimeInterval = 0
    private var resumedAt: Date?

    init(isRunning: Bool = true) {
        resumedAt = isRunning ? Date() : nil
    }

    func elapsed(at date: Date = Date()) -> TimeInterval {
        max(0, accumulated + (resumedAt.map { date.timeIntervalSince($0) } ?? 0))
    }

    func pause() {
        guard resumedAt != nil else { return }
        accumulated = elapsed()
        resumedAt = nil
    }

    func resume() {
        guard resumedAt == nil else { return }
        resumedAt = Date()
    }
}

/// A moment in a story.
struct StoryTime {
    let seconds: Double
    /// Reduce Motion: entrances are finished and loops do not run.
    let isStill: Bool

    /// 0…1 of a one-shot animation (`animation-fill-mode: both`).
    func progress(_ delay: Double, _ duration: Double) -> Double {
        if isStill { return 1 }
        return min(1, max(0, (seconds - delay) / duration))
    }

    /// 0…1 of an endless animation. nil before it starts and with Reduce Motion.
    func phase(_ delay: Double, _ duration: Double) -> Double? {
        let t = seconds - delay
        guard !isStill, t >= 0 else { return nil }
        return t.truncatingRemainder(dividingBy: duration) / duration
    }

    /// The same moment measured from `start` (e.g. from when the quiz was answered).
    func since(_ start: Double) -> StoryTime {
        StoryTime(seconds: seconds - start, isStill: isStill)
    }
}

private struct StoryClockKey: EnvironmentKey {
    static let defaultValue = StoryClock()
}

extension EnvironmentValues {
    var storyClock: StoryClock {
        get { self[StoryClockKey.self] }
        set { self[StoryClockKey.self] = newValue }
    }
}

/// Redraws its content every frame with the current story time.
struct Clocked<Content: View>: View {
    @ViewBuilder let content: (StoryTime) -> Content

    @Environment(\.storyClock) private var clock
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        TimelineView(.animation(paused: reduceMotion)) { timeline in
            content(StoryTime(seconds: clock.elapsed(at: timeline.date), isStill: reduceMotion))
        }
    }
}

/// CSS transform + opacity. Applied as scale, then rotate, then translate,
/// which is what `transform: translate() rotate() scale()` does.
struct Pose {
    var x: Double
    var y: Double
    /// Horizontal move as a fraction of the view's own width, like `translateX(110%)`.
    var shiftX: Double
    var scaleX: Double
    var scaleY: Double
    /// Degrees, clockwise.
    var rotation: Double
    var opacity: Double

    init(x: Double = 0, y: Double = 0, shiftX: Double = 0, scale: Double = 1, scaleX: Double? = nil, scaleY: Double? = nil,
         rotation: Double = 0, opacity: Double = 1) {
        self.x = x
        self.y = y
        self.shiftX = shiftX
        self.scaleX = scaleX ?? scale
        self.scaleY = scaleY ?? scale
        self.rotation = rotation
        self.opacity = opacity
    }

    static func pop(_ progress: Double, rotation: Double) -> Pose {
        let v = Ease.spring(progress)
        return Pose(scale: 0.2 + 0.8 * v, rotation: -12 + (rotation + 12) * v, opacity: v)
    }

    static func float(_ phase: Double, rotation: Double) -> Pose {
        let v = keyframes(phase, Ease.inOut, [(0, 0), (0.5, 1), (1, 0)])
        return Pose(y: -14 * v, rotation: rotation + 8 * v)
    }

    /// `twinkle`, used by the stars and sparkles. `rest` is the opacity before it starts.
    static func twinkle(_ phase: Double?, rest: Double) -> Pose {
        guard let phase else { return Pose(opacity: rest) }
        let v = keyframes(phase, Ease.inOut, [(0, 0), (0.5, 1), (1, 0)])
        return Pose(scale: 0.6 + 0.5 * v, rotation: 45 * v, opacity: 0.2 + 0.8 * v)
    }
}

/// Moves a view by a fraction of its own width.
private struct ShiftEffect: GeometryEffect {
    let fraction: Double

    func effectValue(size: CGSize) -> ProjectionTransform {
        ProjectionTransform(CGAffineTransform(translationX: size.width * CGFloat(fraction), y: 0))
    }
}

private struct PoseModifier: ViewModifier {
    let anchor: UnitPoint
    let pose: (StoryTime) -> Pose

    func body(content: Content) -> some View {
        Clocked { time in
            posed(content, pose(time))
        }
    }

    private func posed(_ content: Content, _ p: Pose) -> some View {
        content
            .scaleEffect(x: Self.visible(p.scaleX), y: Self.visible(p.scaleY), anchor: anchor)
            .rotationEffect(.degrees(p.rotation), anchor: anchor)
            .modifier(ShiftEffect(fraction: p.shiftX))
            .offset(x: CGFloat(p.x), y: CGFloat(p.y))
            .opacity(min(1, max(0, p.opacity)))
    }

    /// A scale of exactly 0 has no inverse, which SwiftUI logs as an error.
    private static func visible(_ scale: Double) -> CGFloat {
        abs(scale) < 0.0001 ? 0.0001 : CGFloat(scale)
    }
}

extension View {
    /// Animates the view as a pure function of the story time.
    func posed(anchor: UnitPoint = .center, _ pose: @escaping (StoryTime) -> Pose) -> some View {
        modifier(PoseModifier(anchor: anchor, pose: pose))
    }

    /// `.rise`: fade in and move up 24pt.
    func rise(_ delay: Double = 0) -> some View {
        posed { time in
            let v = Ease.out(time.progress(delay, 0.7))
            return Pose(y: 24 * (1 - v), opacity: v)
        }
    }

    /// `.pop`: scale up from 0.2 with an overshoot, landing on `rotation` degrees.
    func pop(_ delay: Double = 0, rotation: Double = 0, duration: Double = 0.8) -> some View {
        posed { time in Pose.pop(time.progress(delay, duration), rotation: rotation) }
    }

    /// Pops in, then floats up and down forever.
    func sticker(_ delay: Double, rotation: Double) -> some View {
        posed { time in
            if let phase = time.phase(delay + 0.8, 3.6) {
                return Pose.float(phase, rotation: rotation)
            }
            return Pose.pop(time.progress(delay, 0.8), rotation: rotation)
        }
    }
}

/// Counts from 0 to `value` with an ease-out, then holds. The closure styles the number.
struct CountUp<Content: View>: View {
    let value: Int
    var duration: Double = 1.5
    var delay: Double = 0
    @ViewBuilder var content: (Int) -> Content

    var body: some View {
        Clocked { time in
            content(shown(time))
        }
    }

    private func shown(_ time: StoryTime) -> Int {
        let eased = 1 - pow(1 - time.progress(delay, duration), 3)
        return Int((Double(value) * eased).rounded())
    }
}
