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
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The playful "Mobilawy things" floating on the stories: fuel drop, coin, coupon,
 * wrench, star burst and check. Vectors, so they stay sharp and render in the share image.
 */
internal enum class StickerKind(val viewBox: Size, val defaultColor: Color) {
    Drop(Size(100f, 120f), WColor.Yellow),
    Coin(Size(100f, 100f), WColor.Yellow),
    Ticket(Size(120f, 80f), WColor.Red),
    Wrench(Size(100f, 100f), WColor.Yellow),
    Star(Size(100f, 100f), WColor.Red),
    Check(Size(100f, 100f), WColor.Green),
}

/** Draws a sticker fitted (aspect kept) and centred in the modifier's bounds. */
@Composable
internal fun Sticker(kind: StickerKind, modifier: Modifier, color: Color = kind.defaultColor, outline: Color = WColor.Navy) {
    Canvas(modifier) { drawSticker(kind, color, outline) }
}

internal fun DrawScope.drawSticker(kind: StickerKind, color: Color, outline: Color = WColor.Navy) {
    val box = kind.viewBox
    val s = min(size.width / box.width, size.height / box.height)
    translate((size.width - box.width * s) / 2f, (size.height - box.height * s) / 2f) {
        scale(s, s, pivot = Offset.Zero) {
            StickerArt.draw(this, kind, color, outline)
        }
    }
}

internal object StickerArt {
    private val line = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun draw(scope: DrawScope, kind: StickerKind, color: Color, outline: Color) = with(scope) {
        when (kind) {
            StickerKind.Drop -> {
                val drop = dropPath()
                drawPath(drop, color)
                drawPath(drop, outline, style = line)
                val shine = Path().apply {
                    moveTo(32f, 74f)
                    cubicTo(32f, 84f, 38f, 92f, 46f, 94f)
                }
                drawPath(shine, Color.White.copy(alpha = 0.8f), style = Stroke(7f, cap = StrokeCap.Round))
            }
            StickerKind.Coin -> {
                drawCircle(color, radius = 46f, center = Offset(50f, 50f))
                drawCircle(outline, radius = 46f, center = Offset(50f, 50f), style = line)
                drawCircle(outline, radius = 32f, center = Offset(50f, 50f),
                    style = Stroke(4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))))
                val m = Path().apply {
                    moveTo(36f, 64f); lineTo(36f, 38f); lineTo(50f, 54f); lineTo(64f, 38f); lineTo(64f, 64f)
                }
                drawPath(m, outline, style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            StickerKind.Ticket -> {
                val ticket = ticketPath()
                drawPath(ticket, color)
                drawPath(ticket, outline, style = line)
                drawLine(outline, Offset(80f, 10f), Offset(80f, 70f), strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                // "%" sign
                drawCircle(outline, radius = 4.5f, center = Offset(32f, 31f), style = Stroke(3.5f))
                drawCircle(outline, radius = 4.5f, center = Offset(48f, 49f), style = Stroke(3.5f))
                drawLine(outline, Offset(48f, 28f), Offset(32f, 52f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            StickerKind.Wrench -> {
                // Outline is a wide stroke under the fill so overlapping parts merge.
                val handle = Path().apply {
                    addRoundRect(RoundRect(Rect(-32f, -9f, 32f, 9f), CornerRadius(9f)))
                }
                rotateHandle(handle)
                drawPath(handle, outline, style = Stroke(10f))
                drawCircle(outline, radius = 24f, center = Offset(68f, 32f), style = Stroke(10f))
                drawPath(handle, color)
                drawCircle(color, radius = 24f, center = Offset(68f, 32f))
                drawCircle(outline, radius = 9f, center = Offset(68f, 32f))
            }
            StickerKind.Star -> {
                val star = starPath()
                drawPath(star, color)
                drawPath(star, outline, style = Stroke(4f, join = StrokeJoin.Round))
            }
            StickerKind.Check -> {
                drawCircle(color, radius = 46f, center = Offset(50f, 50f))
                drawCircle(outline, radius = 46f, center = Offset(50f, 50f), style = line)
                val tick = Path().apply { moveTo(30f, 52f); lineTo(44f, 66f); lineTo(70f, 36f) }
                drawPath(tick, Color.White, style = Stroke(10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }

    private fun DrawScope.rotateHandle(handle: Path) {
        val matrix = androidx.compose.ui.graphics.Matrix().apply {
            translate(36f, 64f)
            rotateZ(-45f)
        }
        handle.transform(matrix)
    }

    /** Fuel drop, viewBox 100 × 120. */
    fun dropPath() = Path().apply {
        moveTo(50f, 4f)
        cubicTo(50f, 4f, 12f, 52f, 12f, 78f)
        cubicTo(12f, 99f, 29f, 116f, 50f, 116f)
        cubicTo(71f, 116f, 88f, 99f, 88f, 78f)
        cubicTo(88f, 52f, 50f, 4f, 50f, 4f)
        close()
    }

    /** Coupon with rounded corners and a half-circle notch on each side, viewBox 120 × 80. */
    fun ticketPath() = Path().apply {
        val k = 7.73f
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
    fun starPath() = Path().apply {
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

/** Coupon outline with side notches, for the offer tickets. */
internal class CouponShape(private val notch: Float, private val corner: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val n = notch * density.density
        val c = corner * density.density
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(c)))
            addOval(Rect(Offset(-n, size.height / 2 - n), Size(n * 2, n * 2)))
            addOval(Rect(Offset(size.width - n, size.height / 2 - n), Size(n * 2, n * 2)))
        }
        return Outline.Generic(path)
    }
}

/** Rounded top (22) and tighter bottom (10) corners, for the loyalty columns. */
internal class ColumnShape(private val top: Float = 22f, private val bottom: Float = 10f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val t = top * density.density
        val b = bottom * density.density
        return Outline.Rounded(
            RoundRect(
                rect = Rect(Offset.Zero, size),
                topLeft = CornerRadius(t), topRight = CornerRadius(t),
                bottomRight = CornerRadius(b), bottomLeft = CornerRadius(b),
            ),
        )
    }
}

/** Draws [block] rotated by [degrees] around [pivot]. */
internal inline fun DrawScope.rotated(degrees: Float, pivot: Offset, block: DrawScope.() -> Unit) = rotate(degrees, pivot, block)
