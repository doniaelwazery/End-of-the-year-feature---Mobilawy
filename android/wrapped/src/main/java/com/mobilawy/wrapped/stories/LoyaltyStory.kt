package com.mobilawy.wrapped.stories

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.fittedSize
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.softShadow

private val NotePaper = Color(0xFFEAFBE9)
private val NoteInk = Color(0xFF00622D)
private val NoteDark = Color(0xFF00491F)

private val Fall = CubicBezierEasing(0.5f, 0f, 0.85f, 0.6f)
private val Pull = CubicBezierEasing(0.3f, 0f, 0.3f, 1f)
private val LastPull = CubicBezierEasing(0.34f, 1.4f, 0.64f, 1f)

/** Falling badges: start x, and the sideways move towards the middle of the slot. */
private val badges = listOf(
    44f to 52f, 331f to -60f, 72f to 34f, 303f to -30f, 40f to 86f,
    335f to -84f, 76f to 62f, 299f to -44f, 54f to 70f,
)

/**
 * 10 · Loyalty: point badges drop into a slot and a banknote prints out below,
 * so the points turn into money.
 */
@Composable
internal fun LoyaltyStory(ctx: StoryContext) {
    val f = ctx.format
    val loyalty = ctx.data.loyalty ?: return

    StoryCanvas(WColor.Violet) {
        // Blue for points, green for money. Larger than the canvas, so they fill any
        // screen and still meet exactly at the slot.
        Box(Modifier.place(-600f, -594f, 1575f, 990f).background(cssLinear(180f, 0.6f to WColor.Electric, 1f to WColor.Violet)))
        Box(Modifier.place(-600f, 396f, 1575f, 990f).background(cssLinear(180f, 0f to WColor.Green, 0.42f to Color(0xFF007A3A))))

        FallingBadges()

        Line(f.string(R.string.wrapped_loyalty_earned), Modifier.at(0, 118).width(375.dp).rise())
        val points by rememberCountUp(loyalty.pointsEarned, 1.3f)
        val total = f.number(loyalty.pointsEarned)
        Box(
            Modifier.place(0f, 164f, 375f, 114f).pop(0.15f).clearAndSetSemantics { contentDescription = total },
            contentAlignment = Alignment.Center,
        ) {
            WText(f.number(points), fittedSize(total, 132f, 335f, -0.05f), color = WColor.Yellow, tracking = -0.05f, lineHeight = 114f, softWrap = false)
        }
        Line(f.string(R.string.wrapped_loyalty_points), Modifier.at(0, 286).width(375.dp).rise(0.35f))

        // Clipped at the slot, so the note comes out of it.
        Box(Modifier.place(0f, 398f, 375f, 250f).clipToBounds()) {
            Banknote(ctx, loyalty.cashback, Modifier.place(40f, 34f, 295f, 156f).posed { printed(it.progress(2.75f, 1.5f)) })
        }
        Slot()

        WText(
            f.string(R.string.wrapped_loyalty_money_caption), 24f, color = Color.White, tracking = -0.02f, lineHeight = 30f,
            align = TextAlign.Center, modifier = Modifier.at(67.5f, 632f).width(240.dp).rise(4.2f),
        )
    }
}

@Composable
private fun Line(text: String, modifier: Modifier) {
    WText(text, 28f, color = Color.White, tracking = -0.02f, lineHeight = 34f, align = TextAlign.Center, modifier = modifier)
}

/** Clipped at the slot, so the badges disappear into it. */
@Composable
private fun FallingBadges() {
    Box(Modifier.place(0f, 200f, 375f, 196f).clipToBounds().clearAndSetSemantics { }) {
        badges.forEachIndexed { index, (x, drift) ->
            val turn = (if (index % 2 == 0) 1f else -1f) * (60f + index * 9f)
            Sticker(
                StickerKind.Star,
                Modifier.place(x - 18f, 0f, 36f, 36f).posed { time ->
                    val p = time.progress(1.6f + 0.15f * index, 0.85f)
                    Pose(
                        x = keyframes(p, Fall, 0f to 0f, 0.25f to 0f, 0.6f to drift * 0.25f, 1f to drift),
                        y = keyframes(p, Fall, 0f to 84f, 0.25f to 66f, 0.6f to 112f, 1f to 200f),
                        scale = keyframes(p, Fall, 0f to 0.3f, 0.25f to 1f, 0.6f to 1f, 1f to 0.9f),
                        rotation = keyframes(p, Fall, 0f to 0f, 0.25f to 0f, 0.6f to turn * 0.5f, 1f to turn),
                        opacity = keyframes(p, Fall, 0f to 0f, 0.25f to 1f, 1f to 1f),
                    )
                },
                color = WColor.Yellow,
            )
        }
    }
}

@Composable
private fun Slot() {
    val pill = RoundedCornerShape(50)
    Box(
        Modifier
            .place(26f, 383f, 323f, 26f)
            .posed { time ->
                val p = time.progress(2.4f, 1.6f)
                Pose(
                    y = keyframes(p, WEasing.InOut, 0f to 0f, 0.12f to 2f, 0.24f to -1f, 0.36f to 2f, 0.48f to -1f, 0.6f to 2f, 0.72f to -1f, 0.84f to 2f, 1f to 0f),
                    scaleX = keyframes(p, WEasing.InOut, 0f to 1f, 0.12f to 1.012f, 0.24f to 1f, 0.36f to 1.012f, 0.48f to 1f, 0.6f to 1.012f, 0.72f to 1f, 0.84f to 1.012f, 1f to 1f),
                )
            }
            .background(WColor.Navy, pill)
            .padding(3.dp)
            .border(2.dp, Color.White.copy(alpha = 0.22f), pill),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(291.dp, 6.dp).background(Color.Black, pill))
    }
}

/** Three pulls out of the slot; the last one overshoots and tilts the note. */
private fun printed(p: Float): Pose {
    if (p <= 0.62f) {
        return Pose(y = keyframes(p, Pull, 0f to -204f, 0.28f to -142f, 0.34f to -142f, 0.56f to -78f, 0.62f to -78f))
    }
    val v = LastPull.at((p - 0.62f) / 0.38f)
    return Pose(y = -78f * (1f - v), rotation = -3f * v)
}

@Composable
private fun Banknote(ctx: StoryContext, value: Int, modifier: Modifier) {
    val f = ctx.format
    val total = f.number(value)
    val amount = f.money(value)
    val shown by rememberCountUp(value, 1.1f, 3f)

    Box(
        modifier
            .softShadow(Color(0x73001E0E), blur = 18f, y = 12f, corner = 12f, fill = NotePaper)
            .clip(RoundedCornerShape(12.dp))
            .background(NotePaper)
            .clearAndSetSemantics { contentDescription = amount },
    ) {
        // The guilloche: 12 thin ellipses turned around the centre.
        Canvas(Modifier.fillMaxSize()) {
            val oval = Size(216.dp.toPx(), 78.dp.toPx())
            val corner = Offset(center.x - oval.width / 2f, center.y - oval.height / 2f)
            for (step in 0 until 12) {
                rotate(step * 15f) {
                    drawOval(WColor.Green.copy(alpha = 0.2f), topLeft = corner, size = oval, style = Stroke(2.dp.toPx()))
                }
            }
        }
        Box(Modifier.fillMaxSize().padding(9.dp).border(2.dp, WColor.Green, RoundedCornerShape(6.dp)))
        WText(total, 15f, color = NoteInk, modifier = Modifier.align(Alignment.TopStart).padding(start = 20.dp, top = 18.dp))
        WText(total, 15f, color = NoteInk, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 18.dp))
        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WText(ctx.data.currency, 26f, color = NoteInk, softWrap = false)
            WText(f.number(shown), fittedSize(total, 92f, 180f, -0.05f), color = NoteDark, tracking = -0.05f, lineHeight = 80f, softWrap = false)
        }
    }
}
