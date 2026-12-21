package com.mobilawy.wrapped.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints

/**
 * An endlessly scrolling row, like the big type behind the intro. The content is
 * repeated three times so the loop is seamless. [duration] is one full loop in seconds.
 */
@Composable
internal fun Marquee(
    duration: Float,
    modifier: Modifier = Modifier,
    reversed: Boolean = false,
    content: @Composable () -> Unit,
) {
    val clock = LocalStoryClock.current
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
            placeables.forEachIndexed { index, placeable ->
                placeable.placeWithLayer(index * unit, 0) {
                    // Read while drawing: no recomposition or layout per frame.
                    val progress = clock.now.phase(0f, duration) ?: 0f
                    translationX = -unit * (if (reversed) 1f - progress else progress)
                }
            }
        }
    }
}
