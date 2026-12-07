package com.mobilawy.wrapped.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random

/** Confetti burst from the bottom centre (rank reveal). Physics from the prototype. */
@Composable
internal fun Confetti(modifier: Modifier, delaySeconds: Float = 0.7f) {
    if (LocalReduceMotion.current) return
    val clock = rememberClock()
    val pieces = remember {
        val colors = listOf(WColor.Red, WColor.Blue, WColor.Yellow, WColor.Orange, WColor.Green, WColor.White, WColor.Electric)
        List(140) {
            ConfettiPiece(
                vx = Random.nextFloat() * 780f - 390f,
                vy = -(420f + Random.nextFloat() * 480f),
                w = 4f + Random.nextFloat() * 5f,
                h = 2.5f + Random.nextFloat() * 3f,
                rotation = Random.nextFloat() * 6f,
                spin = Random.nextFloat() * 24f - 12f,
                color = colors.random(),
            )
        }
    }
    Canvas(modifier) {
        val t = clock.seconds - delaySeconds
        if (t <= 0f) return@Canvas
        val unit = size.width / DesignSize.WIDTH
        val origin = Offset(size.width / 2f, size.height * 0.94f)
        val gravity = 900f
        for (p in pieces) {
            val x = origin.x + p.vx * t * unit
            val y = origin.y + (p.vy * t + 0.5f * gravity * t * t) * unit
            if (y > size.height + 40f) continue
            translate(x, y) {
                rotate(Math.toDegrees((p.rotation + p.spin * t).toDouble()).toFloat(), pivot = Offset.Zero) {
                    drawRect(p.color, topLeft = Offset(-p.w * unit / 2, -p.h * unit / 2), size = Size(p.w * unit, p.h * unit))
                }
            }
        }
    }
}

private class ConfettiPiece(
    val vx: Float, val vy: Float, val w: Float, val h: Float,
    val rotation: Float, val spin: Float, val color: Color,
)

/** Coins falling behind the loyalty columns. */
@Composable
internal fun CoinRain(modifier: Modifier) {
    if (LocalReduceMotion.current) return
    val clock = rememberClock()
    val coins = remember {
        List(14) {
            FallingCoin(
                x = 8f + Random.nextFloat() * 340f,
                period = 3f + Random.nextFloat() * 3f,
                offset = Random.nextFloat() * 5f,
                alpha = 0.35f + Random.nextFloat() * 0.5f,
            )
        }
    }
    Canvas(modifier) {
        val unit = size.width / DesignSize.WIDTH
        val coin = 26f * unit
        val t = clock.seconds
        for (c in coins) {
            val progress = ((t + c.offset) % c.period) / c.period
            val y = -40f * unit + progress * (size.height + 80f * unit)
            translate(c.x * unit, y) {
                rotate(progress * 540f, pivot = Offset(coin / 2, coin / 2)) {
                    drawContext.canvas.saveLayer(androidx.compose.ui.geometry.Rect(0f, 0f, coin, coin),
                        androidx.compose.ui.graphics.Paint().apply { alpha = c.alpha })
                    scaleTo(coin) { drawSticker(StickerKind.Coin, WColor.Yellow) }
                    drawContext.canvas.restore()
                }
            }
        }
    }
}

private class FallingCoin(val x: Float, val period: Float, val offset: Float, val alpha: Float)

/** Runs [block] in a [size] × [size] box. */
private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.scaleTo(
    size: Float,
    crossinline block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
    drawContext.size.let { saved ->
        drawContext.size = Size(size, size)
        block()
        drawContext.size = saved
    }
}
