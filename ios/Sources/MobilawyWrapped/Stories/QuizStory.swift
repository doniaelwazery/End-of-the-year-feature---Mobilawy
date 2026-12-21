import SwiftUI

/// 4 and 6 · Quizzes: "Guess your Super 95 fills" (green) and "Guess your oil changes count" (blue).
/// Just for fun: the answer is revealed and the story moves on. Nothing is won.
struct QuizStory: View {
    let ctx: StoryContext
    let kind: WrappedStoryKind

    @Environment(\.storyClock) private var clock
    @State private var answer: Answer?

    private struct Answer {
        let picked: QuizOption
        /// Story time of the tap; the answer animations start from it.
        let time: Double
    }

    private var isOil: Bool { kind == .oilQuiz }

    var body: some View {
        StoryCanvas {
            if isOil {
                cssLinear(180, [WColor.electric, WColor.violet])
            } else {
                cssLinear(143, [WColor.leaf, WColor.deepLeaf])
            }
        } content: {
            ArtView(ArtData.quizDrop)
                .frame(width: 64, height: 90)
                .posed { time in
                    let p = time.progress(0.2, 1)
                    return Pose(
                        y: keyframes(p, Ease.spring, [(0, -60), (0.6, 6), (1, 0)]),
                        scale: keyframes(p, Ease.spring, [(0, 0.6), (0.6, 1.05), (1, 1)]),
                        opacity: keyframes(p, Ease.spring, [(0, 0), (0.6, 1), (1, 1)])
                    )
                }
                .at(274, 93)

            Text(question)
                .wFont(30, tracking: -0.6, lineHeight: 38)
                .foregroundColor(.white)
                .frame(width: 300, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
                .rise(0.15)
                .at(37, 196)

            VStack(spacing: 17) {
                ForEach(Array(options.enumerated()), id: \.element.id) { index, option in
                    optionButton(option, delay: 0.3 + 0.12 * Double(index))
                }
            }
            .at(37, 314)
        }
    }

    // MARK: - Content

    private var question: String {
        if isOil { return L10n.string("quiz.oil.question") }
        guard let grade = ctx.data.fuel?.grade, !grade.isEmpty else { return L10n.string("quiz.fuel.questionNoGrade") }
        return L10n.format("quiz.fuel.question", grade)
    }

    private var options: [QuizOption] {
        if isOil {
            return QuizBuilder.options(actual: ctx.data.oil?.changes ?? 0, provided: ctx.data.oil?.quizOptions)
        }
        return QuizBuilder.options(actual: ctx.data.fuel?.fills ?? 0, provided: ctx.data.fuel?.quizOptions)
    }

    private func label(_ option: QuizOption) -> String {
        let number = ctx.format.number(option.value)
        return isOil ? L10n.plural("quiz.oil.option", count: option.value, number) : number
    }

    private func pick(_ option: QuizOption) {
        guard answer == nil else { return }
        let time = clock.elapsed()
        withAnimation(.easeOut(duration: 0.25)) {
            answer = Answer(picked: option, time: time)
        }
        ctx.quizAnswered(option.isCorrect)
    }

    // MARK: - Options

    private func optionButton(_ option: QuizOption, delay: Double) -> some View {
        let answered = answer
        let isPicked = answered?.picked == option
        let showsRight = answered != nil && option.isCorrect
        let showsWrong = isPicked && !option.isCorrect
        let isFaded = answered != nil && !showsRight && !showsWrong
        let rightInk = isOil ? WColor.blue : WColor.deepLeaf

        let ink: Color = showsRight ? rightInk : .white.opacity(isFaded ? 0.45 : 1)
        let fill: Color = showsRight ? .white : (showsWrong ? WColor.red : .clear)
        let border: Color = showsWrong ? WColor.red : .white.opacity(isFaded ? 0.35 : 1)

        return Button { pick(option) } label: {
            HStack {
                Text(label(option)).wFont(20, tracking: -0.4)
                Spacer()
                if let answered, showsRight || showsWrong {
                    AnswerMark(isRight: showsRight)
                        .stroke(ink, style: StrokeStyle(lineWidth: 2.4, lineCap: .round, lineJoin: .round))
                        .frame(width: 22, height: 22)
                        .posed { time in
                            let v = Ease.spring(time.since(answered.time).progress(0, 0.35))
                            return Pose(scale: 0.4 + 0.6 * v, opacity: v)
                        }
                }
            }
            .foregroundColor(ink)
            .padding(.horizontal, 26)
            .frame(width: 301, height: 58)
            .background(Capsule().fill(fill))
            .overlay(Capsule().strokeBorder(border, lineWidth: 2))
            .contentShape(Capsule())
        }
        .buttonStyle(PressableButtonStyle())
        .allowsHitTesting(answered == nil)
        .accessibilityLabel(accessibilityLabel(option, showsRight: showsRight, showsWrong: showsWrong))
        .posed { time in
            if let answered, showsWrong {
                let p = time.since(answered.time).progress(0, 0.35)
                return Pose(x: keyframes(p, Ease.standard, [(0, 0), (0.25, -8), (0.75, 8), (1, 0)]))
            }
            if showsRight { return Pose() }
            return Pose(shiftX: 1.1 * (1 - Ease.spring(time.progress(delay, 0.6))))
        }
    }

    private func accessibilityLabel(_ option: QuizOption, showsRight: Bool, showsWrong: Bool) -> String {
        if showsRight { return L10n.format("quiz.a11y.right", label(option)) }
        if showsWrong { return L10n.format("quiz.a11y.wrong", label(option)) }
        return label(option)
    }
}

/// Check or X, drawn in a 24 × 24 box.
private struct AnswerMark: Shape {
    let isRight: Bool

    func path(in rect: CGRect) -> Path {
        let data = isRight ? "M3 12.5 L9 18.5 L21 6" : "M5 5 L19 19 M19 5 L5 19"
        return Path(artData: data).applying(CGAffineTransform(scaleX: rect.width / 24, y: rect.height / 24))
    }
}
