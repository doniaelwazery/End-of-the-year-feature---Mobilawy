package com.mobilawy.wrapped.player

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.mobilawy.wrapped.WrappedEvent
import com.mobilawy.wrapped.WrappedStoryKind
import com.mobilawy.wrapped.design.StoryClock

/**
 * Playback state: which story is showing, how far along it is, and why it is paused.
 * [run] moves the story clock forward every frame while the story is playing.
 */
@Stable
internal class StoryPlayerState(
    val kinds: List<WrappedStoryKind>,
    private val reduceMotion: Boolean = false,
    private val onEvent: (WrappedEvent) -> Unit,
) {
    enum class PauseReason { Hold, Background, Sharing }

    init {
        require(kinds.isNotEmpty()) { "The Wrap-up needs at least one story" }
    }

    var index by mutableIntStateOf(0)
        private set

    /** Bumps every time a story (re)starts; used as the story key so entrance animations replay. */
    var epoch by mutableIntStateOf(0)
        private set

    /** Drives every animation of the current story. A new one starts with each story. */
    var clock by mutableStateOf(StoryClock(reduceMotion))
        private set

    /** The story that is fading out keeps moving. */
    private var previousClock: StoryClock? = null

    /** Story time at which a waiting story moves on, set once a quiz is answered. */
    private var deadline: Float? = null
    private var pauseReasons by mutableStateOf(emptySet<PauseReason>())
    private var didComplete = false

    val isPaused: Boolean get() = pauseReasons.isNotEmpty()
    val isHeld: Boolean get() = PauseReason.Hold in pauseReasons
    val current: WrappedStoryKind get() = kinds[index]
    val isLast: Boolean get() = index == kinds.lastIndex

    /** 0…1 for the current story. Stories that wait for the user show a full bar. */
    val progress: Float
        get() {
            val duration = current.durationMillis ?: return 1f
            return (clock.seconds * 1000f / duration).coerceIn(0f, 1f)
        }

    /** [at] is the story to continue from, e.g. after the phone was rotated. */
    fun start(at: Int = 0) {
        if (at == 0) onEvent(WrappedEvent.Opened(kinds.size))
        show(at)
    }

    fun show(newIndex: Int) {
        previousClock = clock
        clock = StoryClock(reduceMotion)
        deadline = null
        index = newIndex.coerceIn(0, kinds.lastIndex)
        epoch++
        onEvent(WrappedEvent.StoryViewed(current, index))
        if (current == WrappedStoryKind.Summary && !didComplete) {
            didComplete = true
            onEvent(WrappedEvent.Completed)
        }
    }

    fun next() {
        if (!isLast) show(index + 1)
    }

    /** On the first story this restarts it, like Instagram. */
    fun previous() = show(index - 1)

    fun replay() {
        onEvent(WrappedEvent.Replayed)
        show(0)
    }

    /** Moves on [seconds] from now. Holding or sharing delays it, like everything else. */
    fun advance(seconds: Float) {
        deadline = clock.seconds + seconds
    }

    fun pause(reason: PauseReason) {
        pauseReasons = pauseReasons + reason
    }

    fun resume(reason: PauseReason) {
        pauseReasons = pauseReasons - reason
    }

    fun emit(event: WrappedEvent) = onEvent(event)

    /** Moves time forward by [delta] seconds, and on to the next story when this one is over. */
    fun tick(delta: Float) {
        if (isPaused) return
        previousClock?.tick(delta)
        clock.tick(delta)
        val end = current.durationMillis?.let { it / 1000f } ?: deadline ?: return
        if (clock.seconds >= end) next()
    }

    /** Restart it when [isPaused] changes. */
    suspend fun run() {
        if (isPaused) return
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            tick((now - last) / 1_000_000_000f)
            last = now
        }
    }
}
