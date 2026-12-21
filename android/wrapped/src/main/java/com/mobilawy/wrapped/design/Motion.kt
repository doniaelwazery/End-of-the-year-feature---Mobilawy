package com.mobilawy.wrapped.design

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * The time every animation in a story reads. The player moves it forward, and stops
 * while the story is paused, so holding a finger down freezes the whole picture,
 * like the prototype.
 */
@Stable
internal class StoryClock(
    /** Reduce motion: entrances are finished and loops do not run. */
    val isStill: Boolean = false,
) {
    var seconds by mutableFloatStateOf(0f)
        private set

    val now: StoryTime get() = StoryTime(seconds, isStill)

    fun tick(delta: Float) {
        seconds += delta
    }
}

internal val LocalStoryClock = staticCompositionLocalOf { StoryClock(isStill = true) }

/** A clock that runs by itself, for places without a player (the banner). */
@Composable
internal fun rememberRunningClock(isStill: Boolean): StoryClock {
    val clock = remember(isStill) { StoryClock(isStill) }
    LaunchedEffect(clock) {
        if (isStill) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            clock.tick((now - last) / 1_000_000_000f)
            last = now
        }
    }
    return clock
}

/** A moment in a story. */
internal class StoryTime(val seconds: Float, val isStill: Boolean) {
    /** 0…1 of a one-shot animation (`animation-fill-mode: both`). */
    fun progress(delay: Float, duration: Float): Float =
        if (isStill) 1f else ((seconds - delay) / duration).coerceIn(0f, 1f)

    /** 0…1 of an endless animation. null before it starts and with reduced motion. */
    fun phase(delay: Float, duration: Float): Float? {
        val t = seconds - delay
        if (isStill || t < 0f) return null
        return (t % duration) / duration
    }

    /** The same moment measured from [start] (e.g. from when the quiz was answered). */
    fun since(start: Float) = StoryTime(seconds - start, isStill)
}

/** The easing at [x], exact at both ends. */
internal fun Easing.at(x: Float): Float = when {
    x <= 0f -> 0f
    x >= 1f -> 1f
    else -> transform(x)
}

/**
 * CSS keyframes for one property: [progress] 0…1 through [stops] (position to value).
 * Like CSS, the curve is applied inside each segment.
 */
internal fun keyframes(progress: Float, ease: Easing, vararg stops: Pair<Float, Float>): Float {
    if (progress <= stops.first().first) return stops.first().second
    if (progress >= stops.last().first) return stops.last().second
    for (i in 1 until stops.size) {
        val (end, to) = stops[i]
        if (progress > end) continue
        val (start, from) = stops[i - 1]
        if (end <= start) return to
        return from + (to - from) * ease.at((progress - start) / (end - start))
    }
    return stops.last().second
}

/** CSS transform + opacity, applied like `transform: translate() rotate() scale()`. */
internal class Pose(
    val x: Float = 0f,
    val y: Float = 0f,
    /** Horizontal move as a fraction of the element's own width, like `translateX(110%)`. */
    val shiftX: Float = 0f,
    scale: Float = 1f,
    val scaleX: Float = scale,
    val scaleY: Float = scale,
    /** Degrees, clockwise. */
    val rotation: Float = 0f,
    val opacity: Float = 1f,
) {
    companion object {
        fun pop(progress: Float, rotation: Float): Pose {
            val v = WEasing.Spring.at(progress)
            return Pose(scale = 0.2f + 0.8f * v, rotation = -12f + (rotation + 12f) * v, opacity = v)
        }

        fun float(phase: Float, rotation: Float): Pose {
            val v = keyframes(phase, WEasing.InOut, 0f to 0f, 0.5f to 1f, 1f to 0f)
            return Pose(y = -14f * v, rotation = rotation + 8f * v)
        }

        /** Used by the stars and sparkles. [rest] is the opacity before it starts. */
        fun twinkle(phase: Float?, rest: Float): Pose {
            if (phase == null) return Pose(opacity = rest)
            val v = keyframes(phase, WEasing.InOut, 0f to 0f, 0.5f to 1f, 1f to 0f)
            return Pose(scale = 0.6f + 0.5f * v, rotation = 45f * v, opacity = 0.2f + 0.8f * v)
        }
    }
}

/**
 * Animates the element as a pure function of the story time. The clock is read while
 * drawing, so nothing recomposes per frame.
 */
@Composable
internal fun Modifier.posed(origin: TransformOrigin = TransformOrigin.Center, pose: (StoryTime) -> Pose): Modifier {
    val clock = LocalStoryClock.current
    return graphicsLayer {
        val p = pose(clock.now)
        transformOrigin = origin
        translationX = p.x.dp.toPx() + p.shiftX * size.width
        translationY = p.y.dp.toPx()
        scaleX = p.scaleX
        scaleY = p.scaleY
        rotationZ = p.rotation
        alpha = p.opacity.coerceIn(0f, 1f)
    }
}

/** `.rise`: fade in and move up 24pt. */
@Composable
internal fun Modifier.rise(delay: Float = 0f): Modifier = posed { time ->
    val v = WEasing.Out.at(time.progress(delay, 0.7f))
    Pose(y = 24f * (1f - v), opacity = v)
}

/** `.pop`: scale up from 0.2 with an overshoot, landing on [rotation] degrees. */
@Composable
internal fun Modifier.pop(delay: Float = 0f, rotation: Float = 0f, duration: Float = 0.8f): Modifier =
    posed { time -> Pose.pop(time.progress(delay, duration), rotation) }

/** Pops in, then floats up and down forever. */
@Composable
internal fun Modifier.sticker(delay: Float, rotation: Float): Modifier = posed { time ->
    val phase = time.phase(delay + 0.8f, 3.6f)
    if (phase != null) Pose.float(phase, rotation) else Pose.pop(time.progress(delay, 0.8f), rotation)
}

/** Counts from 0 to [value] with an ease-out, then holds. Recomposes only when the number changes. */
@Composable
internal fun rememberCountUp(value: Int, duration: Float = 1.5f, delay: Float = 0f): State<Int> {
    val clock = LocalStoryClock.current
    return remember(clock, value, duration, delay) {
        derivedStateOf {
            val left = 1f - clock.now.progress(delay, duration)
            (value * (1.0 - left.toDouble() * left * left)).roundToInt()
        }
    }
}
