package com.mobilawy.wrapped

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.rememberReduceMotion

/**
 * Opens the Wrap-up the way the prototype does: the blue gradient grows out of
 * [WrappedBanner] until it fills the screen, then the stories start.
 *
 * Put it last in the root `Box` of the activity (outside any `Scaffold`), so it can
 * cover the whole screen:
 *
 * ```kotlin
 * Box {
 *     AppScaffold()
 *     WrappedCover(isPresented = showWrapUp, data = wrapUp, onClose = { showWrapUp = false })
 * }
 * ```
 */
@Composable
fun WrappedCover(
    isPresented: Boolean,
    data: WrappedData?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    config: WrappedConfig = WrappedConfig(),
) {
    if (!isPresented || data == null) return

    val reduceMotion = rememberReduceMotion()
    val progress = remember { Animatable(0f) }
    var showsStories by rememberSaveable { mutableStateOf(reduceMotion) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(Unit) {
        if (showsStories) return@LaunchedEffect
        progress.animateTo(1f, tween(550, easing = WEasing.Out))
        showsStories = true
    }

    Box(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInWindow() },
    ) {
        if (showsStories) {
            WrappedScreen(data, onClose, config = config)
        } else {
            val gradient = remember { cssLinear(160f, listOf(WColor.Electric, WColor.Blue, WColor.Violet)) }
            // Nothing under the cover can be tapped while it opens.
            val blockTaps = Modifier.pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            }
            Canvas(Modifier.fillMaxSize().then(blockTaps)) {
                val from = WrappedBannerFrame.last?.translate(-origin)
                    ?: Rect(center - Offset(168.dp.toPx(), 49.dp.toPx()), Size(336.dp.toPx(), 98.dp.toPx()))
                val p = progress.value
                fun mix(a: Float, b: Float) = a + (b - a) * p
                val frame = Rect(mix(from.left, 0f), mix(from.top, 0f), mix(from.right, size.width), mix(from.bottom, size.height))
                val shape = Path().apply { addRoundRect(RoundRect(frame, CornerRadius(mix(12.dp.toPx(), 0f).coerceAtLeast(0f)))) }
                clipPath(shape) { drawRect(gradient) }
            }
        }
    }
}
