import SwiftUI
import UIKit

/// The full-screen "Your 2026 Wrap-up" experience.
///
/// Usually opened from the banner with `.wrappedCover(isPresented:data:)`. It can
/// also be presented on its own, e.g. from a push notification:
///
/// ```swift
/// .fullScreenCover(isPresented: $showWrapUp) {
///     WrappedView(data: wrapUp) { showWrapUp = false }
/// }
/// ```
///
/// Controls: tap the right side for the next story, the left 30% to go back,
/// hold to pause, swipe down to close.
public struct WrappedView: View {
    private let data: WrappedData
    private let configuration: WrappedConfiguration
    private let onClose: () -> Void
    private let format: WrappedFormatter
    private let showsRank: Bool

    @StateObject private var player: StoryPlayer
    @Environment(\.scenePhase) private var scenePhase
    @State private var holdTask: Task<Void, Never>?
    @State private var isHolding = false
    @State private var ignoreNextTap = false

    public init(data: WrappedData, configuration: WrappedConfiguration = WrappedConfiguration(), onClose: @escaping () -> Void) {
        self.data = data
        self.configuration = configuration
        self.onClose = onClose
        self.format = WrappedFormatter(currency: data.currency)
        self.showsRank = StoryBuilder.showsRank(data, configuration: configuration)
        _player = StateObject(wrappedValue: StoryPlayer(
            kinds: StoryBuilder.stories(for: data, configuration: configuration),
            onEvent: configuration.onEvent
        ))
    }

    public var body: some View {
        ZStack {
            WColor.night.ignoresSafeArea()

            GeometryReader { geo in
                story(player.current)
                    .environment(\.storyClock, player.clock)
                    .id(player.epoch)
                    .transition(.opacity.animation(.easeInOut(duration: 0.25)))
                    .contentShape(Rectangle())
                    .onTapGesture(coordinateSpace: .local) { location in
                        handleTap(x: location.x, width: geo.size.width)
                    }
                    .onLongPressGesture(minimumDuration: .infinity, maximumDistance: 40, perform: {}, onPressingChanged: handlePressing)
                    .simultaneousGesture(swipeDownToClose)
            }
            .ignoresSafeArea()

            GeometryReader { geo in
                VStack(spacing: 0) {
                    StoryChrome(player: player, year: format.year(data.year), onClose: close)
                    Spacer()
                    if player.current.showsSharePill {
                        SharePill(darkInk: player.current.usesDarkInk) { share(from: player.current) }
                            // 30pt from the bottom of the screen in the design.
                            .padding(.bottom, max(0, 30 - geo.safeAreaInsets.bottom))
                            .transition(.opacity)
                    }
                }
                .frame(width: geo.size.width, height: geo.size.height)
            }

            if player.isPaused && isHolding {
                Text(L10n.string("a11y.paused"))
                    .wFont(12)
                    .foregroundColor(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(Color.black.opacity(0.45)))
                    .frame(maxHeight: .infinity, alignment: .top)
                    .padding(.top, 70)
                    .allowsHitTesting(false)
            }
        }
        .environment(\.wrappedFonts, configuration.fonts)
        // The design has fixed positions and is not mirrored on Arabic phones.
        .environment(\.layoutDirection, .leftToRight)
        .statusBarHidden(true)
        .animation(.easeInOut(duration: 0.25), value: player.epoch)
        .onAppear { player.start() }
        .onDisappear { player.stop() }
        .onChange(of: scenePhase) { phase in
            if phase == .active { player.resume(.background) } else { player.pause(.background) }
        }
        .accessibilityAction(named: Text(L10n.string("a11y.next"))) { player.next() }
        .accessibilityAction(named: Text(L10n.string("a11y.previous"))) { player.previous() }
    }

    // MARK: - Stories

    @ViewBuilder
    private func story(_ kind: WrappedStoryKind) -> some View {
        let ctx = StoryContext(
            data: data,
            format: format,
            showsRank: showsRank,
            next: { player.next() },
            replay: { player.replay() },
            share: { share(from: kind) },
            quizAnswered: { correct in
                player.emit(.quizAnswered(kind, correct: correct))
                player.advance(after: 2.2)
            }
        )
        switch kind {
        case .intro: IntroStory(ctx: ctx)
        case .time: TimeStory(ctx: ctx)
        case .car: CarStory(ctx: ctx)
        case .fuelQuiz, .oilQuiz: QuizStory(ctx: ctx, kind: kind)
        case .fuel: FuelStory(ctx: ctx)
        case .oil: OilStory(ctx: ctx)
        case .kilometres: KilometresStory(ctx: ctx)
        case .roadside: RoadsideStory(ctx: ctx)
        case .loyalty: LoyaltyStory(ctx: ctx)
        case .suspense: SuspenseStory(ctx: ctx)
        case .rank: RankStory(ctx: ctx)
        case .summary: SummaryStory(ctx: ctx)
        case .newYear: NewYearStory(ctx: ctx)
        }
    }

    // MARK: - Gestures

    private func handleTap(x: CGFloat, width: CGFloat) {
        if ignoreNextTap { ignoreNextTap = false; return }
        let goesBack = x < width * 0.3
        // Quizzes need an answer and the wish is the end, so only "back" works there.
        if !goesBack, player.current.isQuiz || player.isLast { return }
        goesBack ? player.previous() : player.next()
    }

    private func handlePressing(_ pressing: Bool) {
        if pressing {
            ignoreNextTap = false
            holdTask?.cancel()
            holdTask = Task { @MainActor in
                try? await Task.sleep(nanoseconds: 260_000_000)
                guard !Task.isCancelled else { return }
                isHolding = true
                player.pause(.hold)
            }
        } else {
            holdTask?.cancel()
            if isHolding {
                isHolding = false
                ignoreNextTap = true
                player.resume(.hold)
            }
        }
    }

    private var swipeDownToClose: some Gesture {
        DragGesture(minimumDistance: 30)
            .onEnded { value in
                if value.translation.height > 120, abs(value.translation.width) < 100 { close() }
            }
    }

    // MARK: - Actions

    private func close() {
        player.emit(.closed(at: player.current))
        player.stop()
        onClose()
    }

    private func share(from kind: WrappedStoryKind) {
        player.emit(.shareTapped(from: kind))
        guard let image = WrappedShareImage.render(data: data, configuration: configuration) else { return }
        player.pause(.sharing)
        WrappedShareSheet.present(image: image, data: data) { activity, completed in
            player.emit(.shareFinished(activity: activity, completed: completed))
            player.resume(.sharing)
        }
    }
}

/// What every story view gets: the data, formatting and the actions it can trigger.
struct StoryContext {
    let data: WrappedData
    let format: WrappedFormatter
    let showsRank: Bool
    let next: () -> Void
    let replay: () -> Void
    let share: () -> Void
    let quizAnswered: (Bool) -> Void

    var year: String { format.year(data.year) }
    var nextYear: String { format.year(data.year + 1) }
}

#if DEBUG
struct WrappedView_Previews: PreviewProvider {
    static var previews: some View {
        WrappedView(data: .sample) {}
            .previewDisplayName("Full year")
        WrappedView(data: .sampleMinimal) {}
            .previewDisplayName("Light user")
    }
}
#endif
