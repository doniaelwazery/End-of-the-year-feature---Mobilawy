package com.mobilawy.wrapped.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt

/**
 * An endlessly scrolling row, like the big type behind the intro. The content is
 * repeated three times so the loop is seamless. [durationMs] is one full loop.
 */
@Composable
internal fun Marquee(
    durationMs: Int,
    modifier: Modifier = Modifier,
    reversed: Boolean = false,
    content: @Composable () -> Unit,
) {
    val reduce = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "marquee")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing)),
        label = "marqueeProgress",
    )
    Layout(
        content = {
            content()
            content()
            content()
        },
        modifier = modifier.clearAndSetSemantics { },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val unit = placeables.first().width
        val height = placeables.maxOf { it.height }
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else unit
        layout(width, height) {
            // Reading the animation here only re-places; no recomposition per frame.
            val p = if (reduce) 0f else progress.value
            val shift = if (reversed) (-unit + p * unit) else (-p * unit)
            placeables.forEachIndexed { index, placeable ->
                placeable.place(shift.roundToInt() + index * unit, 0)
            }
        }
    }
}
