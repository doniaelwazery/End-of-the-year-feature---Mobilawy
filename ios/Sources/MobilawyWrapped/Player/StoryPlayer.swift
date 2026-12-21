import Foundation
import Combine

/// Playback state: which story is showing, how far along it is, and why it is paused.
/// Progress is computed from timestamps (not a ticking counter), so the
/// progress bars can draw at display refresh rate without publishing every frame.
@MainActor
final class StoryPlayer: ObservableObject {
    enum PauseReason: Hashable {
        case hold        // finger held on the screen
        case background  // app left the foreground
        case sharing     // share sheet is open
    }

    let kinds: [WrappedStoryKind]

    @Published private(set) var index = 0
    /// Bumps every time a story (re)starts. Used as the story view identity so
    /// its entrance animations replay.
    @Published private(set) var epoch = 0
    @Published private(set) var pauseReasons: Set<PauseReason> = []

    var isPaused: Bool { !pauseReasons.isEmpty }
    var current: WrappedStoryKind { kinds[index] }
    var isLast: Bool { index == kinds.count - 1 }

    /// Drives every animation of the current story. A new one starts with each story.
    private(set) var clock = StoryClock(isRunning: false)
    /// Story time at which a waiting story moves on, set once a quiz is answered.
    private var deadline: TimeInterval?
    private var advanceTask: Task<Void, Never>?
    private var didComplete = false
    private let onEvent: ((WrappedEvent) -> Void)?

    init(kinds: [WrappedStoryKind], onEvent: ((WrappedEvent) -> Void)?) {
        precondition(!kinds.isEmpty, "Wrapped needs at least one story")
        self.kinds = kinds
        self.onEvent = onEvent
    }

    func start() {
        onEvent?(.opened(storyCount: kinds.count))
        show(0)
    }

    func stop() {
        advanceTask?.cancel()
        advanceTask = nil
    }

    func show(_ newIndex: Int) {
        clock = StoryClock(isRunning: !isPaused)
        deadline = nil
        index = min(max(0, newIndex), kinds.count - 1)
        epoch += 1
        onEvent?(.storyViewed(current, index: index))
        if current == .summary, !didComplete {
            didComplete = true
            onEvent?(.completed)
        }
        scheduleAdvance()
    }

    func next() {
        guard !isLast else { return }
        show(index + 1)
    }

    /// Moves on `seconds` from now. Holding or sharing delays it, like everything else.
    func advance(after seconds: TimeInterval) {
        deadline = clock.elapsed() + seconds
        scheduleAdvance()
    }

    /// On the first story this restarts it, like Instagram.
    func previous() {
        show(index - 1)
    }

    func replay() {
        onEvent?(.replayed)
        show(0)
    }

    func pause(_ reason: PauseReason) {
        let wasPaused = isPaused
        pauseReasons.insert(reason)
        guard !wasPaused else { return }
        clock.pause()
        advanceTask?.cancel()
    }

    func resume(_ reason: PauseReason) {
        guard pauseReasons.contains(reason) else { return }
        pauseReasons.remove(reason)
        guard !isPaused else { return }
        clock.resume()
        scheduleAdvance()
    }

    func elapsed(at date: Date) -> TimeInterval {
        clock.elapsed(at: date)
    }

    /// 0…1 for the current story. Stories that wait for the user show a full bar.
    func progress(at date: Date) -> Double {
        guard let duration = current.defaultDuration, duration > 0 else { return 1 }
        return min(1, max(0, elapsed(at: date) / duration))
    }

    func emit(_ event: WrappedEvent) {
        onEvent?(event)
    }

    private func scheduleAdvance() {
        advanceTask?.cancel()
        guard let duration = current.defaultDuration ?? deadline, !isPaused else { return }
        let remaining = max(0, duration - elapsed(at: Date()))
        let expectedEpoch = epoch
        advanceTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: UInt64(remaining * 1_000_000_000))
            guard !Task.isCancelled, let self, self.epoch == expectedEpoch, !self.isPaused else { return }
            self.next()
        }
    }
}
