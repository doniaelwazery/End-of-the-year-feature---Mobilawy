import SwiftUI
import UIKit

/// 2 · Quiz: "How many litres did you pump this year?" Three answers,
/// reveal on tap, then auto-advance to the fuel story.
struct QuizStory: View {
    let ctx: StoryContext

    @State private var picked: Int?
    @State private var shake: CGFloat = 0
    @State private var advanceTask: Task<Void, Never>?

    private var options: [QuizOption] {
        ctx.data.fuel.map(QuizBuilder.options(for:)) ?? []
    }

    var body: some View {
        StoryCanvas {
            ZStack {
                WColor.yellow
                RadialGradient(colors: [WColor.orange, WColor.orange.opacity(0)], center: .bottomTrailing, startRadius: 0, endRadius: 520)
            }
        } content: {
            VStack(alignment: .leading, spacing: 0) {
                Text(L10n.string("quiz.eyebrow").uppercased())
                    .wFont(12, tracking: 1.92)
                    .padding(.bottom, 8)
                    .rise()
                Text(L10n.string("quiz.question"))
                    .wFont(34, tracking: -0.68, lineHeight: 38)
                    .rise(0.15)
            }
            .foregroundColor(WColor.navy)
            .frame(width: 327, alignment: .leading)
            .fixedSize(horizontal: false, vertical: true)
            .at(24, 124)

            Sticker(kind: .drop, color: .white).frame(width: 86, height: 86).sticker(0.4, rotation: 14).at(268, 262)

            VStack(spacing: 14) {
                ForEach(Array(options.enumerated()), id: \.element.id) { index, option in
                    Appear(delay: 0.3 + Double(index) * 0.12, animation: .wSpring(0.6)) { on in
                        optionButton(option)
                            .offset(x: on ? 0 : 420)
                    }
                }
            }
            .frame(width: 327)
            .at(24, 380)

            Text(L10n.string("quiz.hint"))
                .wFont(13)
                .foregroundColor(WColor.navy)
                .opacity(picked == nil ? 0.7 : 0)
                .frame(width: 375)
                .rise(0.9)
                .at(0, 640)
        }
        .onDisappear { advanceTask?.cancel() }
    }

    private func optionButton(_ option: QuizOption) -> some View {
        let answered = picked != nil
        let isPicked = picked == option.litres
        let style = OptionStyle(answered: answered, picked: isPicked, correct: option.isCorrect)

        return Button {
            choose(option)
        } label: {
            HStack {
                Text(L10n.format("quiz.option", ctx.format.number(option.litres)))
                    .wFont(24, tracking: -0.48)
                Spacer(minLength: 8)
                Text(L10n.string(option.isCorrect ? "quiz.right" : "quiz.wrong"))
                    .wFont(14)
                    .opacity(answered && (option.isCorrect || isPicked) ? 1 : 0)
            }
            .padding(.horizontal, 26)
            .frame(width: 327, height: 64)
            .foregroundColor(style.foreground)
            .background(Capsule().fill(style.background))
            .overlay(Capsule().strokeBorder(style.border, lineWidth: 2.5))
            .contentShape(Capsule())
        }
        .buttonStyle(PressableButtonStyle())
        .scaleEffect(answered && option.isCorrect ? 1.04 : 1)
        .modifier(ShakeEffect(amount: 8, shakes: 2, animatableData: isPicked && !option.isCorrect ? shake : 0))
        .animation(.wSpring(0.35), value: picked)
        .accessibilityAddTraits(isPicked ? .isSelected : [])
    }

    private func choose(_ option: QuizOption) {
        guard picked == nil else { return }
        picked = option.litres
        ctx.quizAnswered(option.isCorrect)
        UINotificationFeedbackGenerator().notificationOccurred(option.isCorrect ? .success : .error)
        if !option.isCorrect {
            withAnimation(.linear(duration: 0.35)) { shake = 1 }
        }
        let next = ctx.next
        advanceTask = Task { @MainActor in
            try? await Task.sleep(nanoseconds: 1_500_000_000)
            guard !Task.isCancelled else { return }
            next()
        }
    }
}

private struct OptionStyle {
    let foreground: Color
    let background: Color
    let border: Color

    init(answered: Bool, picked: Bool, correct: Bool) {
        switch (answered, picked, correct) {
        case (true, _, true):
            foreground = WColor.yellow; background = WColor.navy; border = WColor.navy
        case (true, true, false):
            foreground = .white; background = WColor.red; border = WColor.red
        case (true, false, false):
            foreground = WColor.navy.opacity(0.35); background = .clear; border = WColor.navy.opacity(0.3)
        default:
            foreground = WColor.navy; background = .clear; border = WColor.navy
        }
    }
}
