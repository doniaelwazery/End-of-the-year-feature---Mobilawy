package com.mobilawy.wrapped.design

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

/** One shape of a drawing. Filled, or stroked when [strokeWidth] is set. */
internal class ArtLayer(
    data: String,
    val brush: Brush,
    val strokeWidth: Float = 0f,
    val roundCap: Boolean = false,
    val blur: Float = 0f,
    /** Vertical squeeze around [pivotY], for elliptical gradients. */
    val squash: Float = 1f,
    val pivotY: Float = 0f,
    val group: String = "",
) {
    val path: Path by lazy { artPath(data).apply { fillType = PathFillType.EvenOdd } }
}

/** A vector drawing generated from `shared/art` (see `ArtData.kt`). */
internal class Art(val size: Size, val layers: List<ArtLayer>)

/** Draws [art] in its own coordinates. [flash] whitens the headlights (group "lamp"), 0…1. */
internal fun DrawScope.drawArt(art: Art, flash: Float = 0f) {
    for (layer in art.layers) {
        scale(1f, layer.squash, pivot = Offset(0f, layer.pivotY)) {
            when {
                layer.strokeWidth > 0f -> drawPath(
                    layer.path, layer.brush,
                    style = Stroke(layer.strokeWidth, cap = if (layer.roundCap) StrokeCap.Round else StrokeCap.Butt, join = StrokeJoin.Round),
                )
                layer.blur > 0f -> drawBlurred(layer.path, layer.brush, art.size, layer.blur)
                else -> drawPath(layer.path, layer.brush)
            }
            if (flash > 0f && layer.group == "lamp") {
                drawPath(layer.path, Color.White.copy(alpha = flash.coerceAtMost(1f)))
            }
        }
    }
}

private fun DrawScope.drawBlurred(path: Path, brush: Brush, size: Size, blur: Float) {
    // Blurred shapes need Android 9 on the GPU. Older phones get the shape at half strength.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        drawPath(path, brush, alpha = 0.5f)
        return
    }
    val paint = Paint()
    brush.applyTo(size, paint, 1f)
    paint.asFrameworkPaint().maskFilter = BlurMaskFilter(maskRadius(blur), BlurMaskFilter.Blur.NORMAL)
    drawIntoCanvas { it.drawPath(path, paint) }
}

/** Android's blur radius for a CSS standard deviation. */
internal fun maskRadius(sigma: Float): Float = ((sigma - 0.5f) / 0.57735f).coerceAtLeast(0.5f)

@Composable
internal fun ArtView(art: Art, modifier: Modifier) {
    Canvas(modifier) {
        scale(size.width / art.size.width, size.height / art.size.height, pivot = Offset.Zero) { drawArt(art) }
    }
}

/** Runs [block] in design points instead of pixels. */
internal inline fun DrawScope.inPoints(crossinline block: DrawScope.() -> Unit) {
    val unit = 1.dp.toPx()
    scale(unit, unit, pivot = Offset.Zero) { block() }
}

/** Reads the absolute M / L / C / Z path data written by `scripts/gen_art.py`. */
internal fun artPath(data: String): Path {
    val path = Path()
    var command = 'M'
    val n = ArrayList<Float>(6)
    val token = StringBuilder()
    for (character in "$data ") {
        if (character != ' ' && !character.isLetter()) {
            token.append(character)
            continue
        }
        if (token.isNotEmpty()) {
            n += token.toString().toFloat()
            token.clear()
        }
        when {
            command == 'M' && n.size == 2 -> {
                path.moveTo(n[0], n[1])
                n.clear()
            }
            command == 'L' && n.size == 2 -> {
                path.lineTo(n[0], n[1])
                n.clear()
            }
            command == 'C' && n.size == 6 -> {
                path.cubicTo(n[0], n[1], n[2], n[3], n[4], n[5])
                n.clear()
            }
        }
        if (character.isLetter()) {
            command = character
            if (character == 'Z') path.close()
        }
    }
    return path
}
