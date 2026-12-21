package com.mobilawy.wrapped.design

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.pow
import kotlin.random.Random

private class ConfettiPiece(
    /** Points per 1/60 s. */
    val vx: Float,
    val vy: Float,
    val size: Size,
    val rotation: Float,
    val spin: Float,
    val color: Color,
)

private fun confettiPieces(): List<ConfettiPiece> {
    val colors = listOf(WColor.Red, WColor.Blue, WColor.Yellow, WColor.Orange, WColor.Green, WColor.White, WColor.Electric)
    fun between(from: Float, to: Float) = from + Random.nextFloat() * (to - from)
    return List(140) {
        ConfettiPiece(
            vx = between(-6.5f, 6.5f),
            vy = between(-15f, -7f),
            size = Size(between(4f, 9f), between(2.5f, 5.5f)),
            rotation = between(0f, 6f),
            spin = between(-0.2f, 0.2f),
            color = colors.random(),
        )
    }
}

/**
 * Confetti that bursts from the star on the rank reveal. Same physics as the prototype
 * (per 1/60 s: gravity 0.25pt, 1% air drag), computed from the story time.
 */
@Composable
internal fun Confetti(modifier: Modifier, delay: Float = 0.7f) {
    val clock = LocalStoryClock.current
    val pieces = remember { confettiPieces() }
    Canvas(modifier) {
        val time = clock.now
        val frames = (time.seconds - delay) * 60f
        if (time.isStill || frames <= 0f || frames > 400f) return@Canvas
        val drag = 0.99f * (1f - 0.99f.pow(frames)) / 0.01f
        inPoints {
            for (piece in pieces) {
                val y = 380f + piece.vy * frames + 0.125f * frames * frames
                if (y > 850f) continue
                translate(187.5f + piece.vx * drag, y) {
                    rotate(Math.toDegrees((piece.rotation + piece.spin * frames).toDouble()).toFloat(), pivot = Offset.Zero) {
                        drawRect(piece.color, Offset(-piece.size.width / 2f, -piece.size.height / 2f), piece.size)
                    }
                }
            }
        }
    }
}

private class Burst(val x: Float, val y: Float, val color: Color, val delay: Float, val radius: Float)

private val bursts = listOf(
    Burst(95f, 175f, WColor.Yellow, 0f, 62f),
    Burst(285f, 150f, WColor.Red, 0.6f, 70f),
    Burst(190f, 300f, Color.White, 1.2f, 56f),
    Burst(70f, 380f, WColor.Green, 1.8f, 52f),
    Burst(310f, 360f, WColor.Yellow, 2.4f, 58f),
    Burst(185f, 125f, Color(0xFF7FC4FF), 3f, 48f),
)

/**
 * Six rockets on a 3.6 s loop. Each shoots up, flashes and bursts into 14 streaks
 * and 8 sparkling dots.
 */
@Composable
internal fun Fireworks(modifier: Modifier) {
    val clock = LocalStoryClock.current
    Canvas(modifier) {
        val time = clock.now
        inPoints {
            for (burst in bursts) {
                val phase = time.phase(burst.delay, 3.6f) ?: continue
                if (phase > 0.65f) continue
                translate(burst.x, burst.y) {
                    rocket(burst, phase)
                    flash(burst, phase)
                    sparks(burst, phase)
                    dots(phase, burst)
                }
            }
        }
    }
}

private fun DrawScope.rocket(burst: Burst, phase: Float) {
    val opacity = keyframes(phase, WEasing.Linear, 0f to 0f, 0.02f to 1f, 0.16f to 1f, 0.17f to 0f, 1f to 0f)
    if (opacity <= 0f) return
    translate(0f, (812f - burst.y) * (1f - phase / 0.16f).coerceAtLeast(0f)) {
        drawRoundRect(
            Brush.verticalGradient(listOf(burst.color, burst.color.copy(alpha = 0f)), startY = 0f, endY = 18f),
            topLeft = Offset(-1.5f, 0f), size = Size(3f, 18f), cornerRadius = CornerRadius(1.5f), alpha = opacity,
        )
    }
}

private fun DrawScope.flash(burst: Burst, phase: Float) {
    val opacity = keyframes(phase, WEasing.EaseOut, 0f to 0f, 0.16f to 0f, 0.18f to 1f, 0.28f to 0f, 1f to 0f)
    if (opacity <= 0f) return
    val s = keyframes(phase, WEasing.EaseOut, 0f to 0.2f, 0.16f to 0.2f, 0.18f to 1f, 0.28f to 1.6f, 1f to 1.6f)
    scale(s, s, pivot = Offset.Zero) {
        drawCircle(
            Brush.radialGradient(
                0f to Color.White, 0.35f to burst.color, 0.7f to burst.color.copy(alpha = 0f),
                center = Offset.Zero, radius = 28.3f,
            ),
            radius = 20f, center = Offset.Zero, alpha = opacity,
        )
    }
}

private fun DrawScope.sparks(burst: Burst, phase: Float) {
    val ease = WEasing.Burst
    val opacity = keyframes(phase, ease, 0f to 0f, 0.16f to 0f, 0.18f to 1f, 0.42f to 1f, 0.58f to 0f, 1f to 0f)
    if (opacity <= 0f) return
    val distance = keyframes(phase, ease, 0f to 0f, 0.16f to 0f, 0.42f to burst.radius, 0.58f to burst.radius * 1.2f)
    val stretch = keyframes(phase, ease, 0f to 0.3f, 0.16f to 0.3f, 0.42f to 1f, 0.58f to 0.3f)
    val drop = keyframes(phase, ease, 0f to 0f, 0.42f to 0f, 0.58f to 8f)
    for (i in 0 until 14) {
        rotate(i * 360f / 14f, pivot = Offset.Zero) {
            // Soft glow, then the streak.
            drawRoundRect(burst.color, Offset(distance - 2.5f, drop - 4f), Size(14f * stretch + 5f, 8f), CornerRadius(4f), alpha = opacity * 0.22f)
            drawRoundRect(burst.color, Offset(distance, drop - 1.5f), Size(14f * stretch, 3f), CornerRadius(1.5f), alpha = opacity)
        }
    }
}

private fun DrawScope.dots(phase: Float, burst: Burst) {
    val ease = WEasing.Burst
    val opacity = keyframes(phase, ease, 0f to 0f, 0.18f to 0f, 0.22f to 1f, 0.46f to 1f, 0.52f to 0.3f, 0.56f to 1f, 0.64f to 0f, 1f to 0f)
    if (opacity <= 0f) return
    val distance = keyframes(phase, ease, 0f to 0f, 0.18f to 0f, 0.46f to burst.radius * 0.6f, 0.64f to burst.radius * 0.7f)
    val drop = keyframes(phase, ease, 0f to 0f, 0.46f to 0f, 0.64f to 10f)
    for (i in 0 until 8) {
        rotate(22f + i * 45f, pivot = Offset.Zero) {
            drawCircle(burst.color, radius = 4.5f, center = Offset(distance + 2f, drop), alpha = opacity * 0.3f)
            drawCircle(Color.White, radius = 2f, center = Offset(distance + 2f, drop), alpha = opacity)
        }
    }
}
