package com.mobilawy.wrapped.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * 0 → 1 after [delayMs] when the composable enters, for entrance animations.
 * With reduced motion it starts at 1.
 */
@Composable
internal fun rememberAppear(delayMs: Int = 0, durationMs: Int = 700, easing: Easing = WEasing.Out): State<Float> {
    val reduce = LocalReduceMotion.current
    val progress = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduce) return@LaunchedEffect
        delay(delayMs.toLong())
        progress.animateTo(1f, tween(durationMs, easing = easing))
    }
    return progress.asState()
}

/** Fade + rise 24pt. Matches `.rise` in the prototype. */
@Composable
internal fun Modifier.rise(delayMs: Int = 0): Modifier {
    val p = rememberAppear(delayMs, 700, WEasing.Out)
    return graphicsLayer {
        alpha = p.value.coerceIn(0f, 1f)
        translationY = (1f - p.value) * 24.dp.toPx()
    }
}

/** Scale from 0.2 with an overshoot, landing on [rotation] degrees. */
@Composable
internal fun Modifier.pop(delayMs: Int = 0, rotation: Float = 0f, durationMs: Int = 800): Modifier {
    val p = rememberAppear(delayMs, durationMs, WEasing.Spring)
    return graphicsLayer {
        val v = p.value
        alpha = v.coerceIn(0f, 1f)
        scaleX = 0.2f + 0.8f * v
        scaleY = 0.2f + 0.8f * v
        rotationZ = -12f + (rotation + 12f) * v
    }
}

/** Pops in, then floats up and down forever. Used for stickers. */
@Composable
internal fun Modifier.sticker(delayMs: Int, rotation: Float): Modifier {
    val reduce = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "float")
    val bob = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMs + 800),
        ),
        label = "bob",
    )
    return this
        .pop(delayMs, rotation)
        .graphicsLayer {
            val v = if (reduce) 0f else bob.value
            translationY = -14.dp.toPx() * v
            rotationZ = 8f * v
        }
}

/** Counts from 0 to [value] with an ease-out, then holds. */
@Composable
internal fun rememberCountUp(value: Int, durationMs: Int = 1500, delayMs: Int = 0): Int {
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduce) value.toFloat() else 0f) }
    LaunchedEffect(value) {
        if (reduce) {
            anim.snapTo(value.toFloat())
            return@LaunchedEffect
        }
        delay(delayMs.toLong())
        anim.animateTo(value.toFloat(), tween(durationMs, easing = WEasing.Count))
    }
    return anim.value.roundToInt()
}

/** Seconds since the composable entered, ticking every frame. For looping effects. */
@Composable
internal fun rememberClock(): State<Long> {
    val nanos = remember { mutableLongStateOf(0L) }
    val reduce = LocalReduceMotion.current
    LaunchedEffect(Unit) {
        if (reduce) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { nanos.longValue = it - start }
        }
    }
    return nanos
}

internal val State<Long>.seconds: Float get() = value / 1_000_000_000f
