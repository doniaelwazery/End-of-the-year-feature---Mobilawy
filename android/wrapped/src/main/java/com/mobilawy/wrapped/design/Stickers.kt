package com.mobilawy.wrapped.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The playful "Mobilawy things" floating on the stories: fuel drop, coupon ticket,
 * star burst and the Mobilawy mark. Vectors, so they stay sharp at any size.
 */
internal enum class StickerKind(val viewBox: Size, val defaultColor: Color) {
    Drop(Size(100f, 120f), WColor.Yellow),
    Ticket(Size(120f, 80f), WColor.Red),
    Star(Size(100f, 100f), WColor.Red),
    Mark(ArtData.Mark.size, WColor.Red),
}

/** Draws a sticker fitted (aspect kept) and centred in the modifier's bounds. */
@Composable
internal fun Sticker(kind: StickerKind, modifier: Modifier, color: Color = kind.defaultColor, hasShadow: Boolean = false) {
    Canvas(modifier) {
        val box = kind.viewBox
        val s = min(size.width / box.width, size.height / box.height)
        translate((size.width - box.width * s) / 2f, (size.height - box.height * s) / 2f) {
            scale(s, s, pivot = Offset.Zero) {
                if (hasShadow) {
                    // drop-shadow(0 8px 12px rgba(0,0,0,.25)), in the drawing's units.
                    val unit = 1.dp.toPx() / s
                    drawShapeShadow(StickerArt.silhouette(kind), color, Color.Black.copy(alpha = 0.25f), 12f * unit, 8f * unit)
                }
                StickerArt.draw(this, kind, color)
            }
        }
    }
}

internal object StickerArt {
    private val line = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    private val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    private val drop by lazy { dropPath() }
    private val ticket by lazy { ticketPath() }
    private val star by lazy { starPath() }

    fun silhouette(kind: StickerKind): Path = when (kind) {
        StickerKind.Drop -> drop
        StickerKind.Ticket -> ticket
        StickerKind.Star -> star
        StickerKind.Mark -> ArtData.Mark.layers.first().path
    }

    fun draw(scope: DrawScope, kind: StickerKind, color: Color) = with(scope) {
        val outline = WColor.Navy
        when (kind) {
            StickerKind.Drop -> {
                drawPath(drop, color)
                drawPath(drop, outline, style = line)
                val shine = Path().apply {
                    moveTo(32f, 74f)
                    cubicTo(32f, 84f, 38f, 92f, 46f, 94f)
                }
                drawPath(shine, Color.White.copy(alpha = 0.8f), style = Stroke(7f, cap = StrokeCap.Round))
            }
            StickerKind.Ticket -> {
                drawPath(ticket, color)
                drawPath(ticket, outline, style = line)
                drawLine(outline, Offset(80f, 10f), Offset(80f, 70f), strokeWidth = 4f, pathEffect = dash)
                // "%" sign
                drawCircle(outline, radius = 4.5f, center = Offset(32f, 33f), style = Stroke(3.5f))
                drawCircle(outline, radius = 4.5f, center = Offset(48f, 48f), style = Stroke(3.5f))
                drawLine(outline, Offset(48f, 29f), Offset(32f, 52f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            StickerKind.Star -> {
                drawPath(star, color)
                drawPath(star, outline, style = Stroke(4f, join = StrokeJoin.Round))
            }
            StickerKind.Mark -> drawArt(ArtData.Mark)
        }
    }

    /** Fuel drop, viewBox 100 × 120. */
    private fun dropPath() = Path().apply {
        moveTo(50f, 4f)
        cubicTo(50f, 4f, 12f, 52f, 12f, 78f)
        cubicTo(12f, 99f, 29f, 116f, 50f, 116f)
        cubicTo(71f, 116f, 88f, 99f, 88f, 78f)
        cubicTo(88f, 52f, 50f, 4f, 50f, 4f)
        close()
    }

    /** Coupon with rounded corners and a half-circle notch on each side, viewBox 120 × 80. */
    private fun ticketPath() = Path().apply {
        val k = 7.73f // 14 × 0.552 (circle-to-bezier constant)
        moveTo(8f, 4f)
        lineTo(112f, 4f)
        quadraticTo(116f, 4f, 116f, 8f)
        lineTo(116f, 26f)
        cubicTo(116f - k, 26f, 102f, 40f - k, 102f, 40f)
        cubicTo(102f, 40f + k, 116f - k, 54f, 116f, 54f)
        lineTo(116f, 72f)
        quadraticTo(116f, 76f, 112f, 76f)
        lineTo(8f, 76f)
        quadraticTo(4f, 76f, 4f, 72f)
        lineTo(4f, 54f)
        cubicTo(4f + k, 54f, 18f, 40f + k, 18f, 40f)
        cubicTo(18f, 40f - k, 4f + k, 26f, 4f, 26f)
        lineTo(4f, 8f)
        quadraticTo(4f, 4f, 8f, 4f)
        close()
    }

    /** 12-point burst, viewBox 100 × 100. */
    private fun starPath() = Path().apply {
        for (i in 0 until 24) {
            val r = if (i % 2 == 0) 49f else 36f
            val a = i / 24f * 2f * Math.PI.toFloat() - Math.PI.toFloat() / 2f
            val x = 50f + r * cos(a)
            val y = 50f + r * sin(a)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** Rounded top (22) and tighter bottom (10) corners, for the loyalty columns. */
internal class ColumnShape(private val top: Float = 22f, private val bottom: Float = 10f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val t = CornerRadius(top * density.density)
        val b = CornerRadius(bottom * density.density)
        return Outline.Rounded(RoundRect(Rect(Offset.Zero, size), topLeft = t, topRight = t, bottomRight = b, bottomLeft = b))
    }
}
