package com.mobilawy.wrapped.player

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.mobilawy.wrapped.WrappedEvent
import com.mobilawy.wrapped.WrappedStoryKind

/**
 * Playback state: which story is showing, how far along it is, and why it is paused.
 * [run] drives progress from frame time while the story is playing.
 */
@Stable
internal class StoryPlayerState(
    val kinds: List<WrappedStoryKind>,
    private val onEvent: (WrappedEvent) -> Unit,
) {
    enum class PauseReason { Hold, Background, Sharing }

    init {
        require(kinds.isNotEmpty()) { "Wrapped needs at least one story" }
    }

    var index by mutableIntStateOf(0)
        private set

    /** Bumps every time a story (re)starts; used as the story key so entrance animations replay. */
    var epoch by mutableIntStateOf(0)
        private set

    /** 0…1 for the current story. Stories that wait for the user show a full bar. */
    var progress by mutableFloatStateOf(0f)
        private set

    private var pauseReasons by mutableStateOf(emptySet<PauseReason>())
    private var elapsedMillis = 0.0
    private var didComplete = false

    val isPaused: Boolean get() = pauseReasons.isNotEmpty()
    val isHeld: Boolean get() = PauseReason.Hold in pauseReasons
    val current: WrappedStoryKind get() = kinds[index]
    val isLast: Boolean get() = index == kinds.lastIndex

    fun start() {
        onEvent(WrappedEvent.Opened(kinds.size))
        show(0)
    }

    fun show(newIndex: Int) {
        index = newIndex.coerceIn(0, kinds.lastIndex)
        epoch++
        elapsedMillis = 0.0
        progress = if (current.durationMillis == null) 1f else 0f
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

    fun pause(reason: PauseReason) {
        pauseReasons = pauseReasons + reason
    }

    fun resume(reason: PauseReason) {
        pauseReasons = pauseReasons - reason
    }

    fun emit(event: WrappedEvent) = onEvent(event)

    /** Advances the current story by frame time. Restart it when [epoch] or [isPaused] change. */
    suspend fun run() {
        val duration = current.durationMillis ?: return
        if (isPaused) return
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsedMillis += (now - last) / 1_000_000.0
            last = now
            progress = (elapsedMillis / duration).toFloat().coerceIn(0f, 1f)
            if (elapsedMillis >= duration) {
                next()
                return
            }
        }
    }
}
