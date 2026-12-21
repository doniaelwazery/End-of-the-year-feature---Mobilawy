package com.mobilawy.wrapped.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.ArtData
import com.mobilawy.wrapped.design.ArtView
import com.mobilawy.wrapped.design.ColumnShape
import com.mobilawy.wrapped.design.LocalStoryClock
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.StoryTime
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.artPath
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.fittedSize
import com.mobilawy.wrapped.design.inPoints
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.softShadow
import kotlin.math.cos
import kotlin.math.sin

private val needlePath by lazy { artPath("M0 1.5 L96 5 L96 7 L0 10.5 Z") }

/** 8 · Kilometres: the latest odometer reading on a speedometer. */
@Composable
internal fun KilometresStory(ctx: StoryContext) {
    val f = ctx.format
    val km = ctx.data.odometer?.km ?: return
    val clock = LocalStoryClock.current

    StoryCanvas(cssLinear(143f, 0f to Color(0xFFF24A3F), 0.55f to Color(0xFFD72027), 1f to Color(0xFFB5161C))) {
        WText(f.string(R.string.wrapped_km_eyebrow), 16f, color = Color.White, modifier = Modifier.at(24, 116).rise())

        Canvas(Modifier.place(37.5f, 242f, 300f, 166f)) {
            val time = clock.now
            inPoints { drawDial(time) }
        }
        Canvas(
            Modifier.place(187.5f, 386f, 96f, 12f).posed(TransformOrigin(0f, 0.5f)) { time ->
                val p = time.progress(0.4f, 2.4f)
                Pose(rotation = keyframes(p, WEasing.Out, 0f to -180f, 0.7f to -44f, 0.85f to -55f, 1f to -52f))
            },
        ) { inPoints { drawPath(needlePath, Color.White) } }
        Box(
            Modifier
                .place(154.5f, 359f, 66f, 66f)
                .posed { time -> Pose(scaleX = cos(WEasing.Out.at(time.progress(2f, 1.2f)) * 2f * Math.PI.toFloat())) }
                .softShadow(Color(0xFF5A0000).copy(alpha = 0.45f), blur = 8f, y = 6f, corner = 33f, fill = WColor.DarkRed),
        ) { ArtView(ArtData.GaugeHub, Modifier.place(0f, 0f, 66f, 66f)) }

        val counted by rememberCountUp(km, 2f)
        val description = f.number(km)
        WText(f.number(counted), fittedSize(description, 72f, 327f, -0.03f), color = Color.White, tracking = -0.03f, lineHeight = 84f,
            align = TextAlign.Center, softWrap = false,
            modifier = Modifier.at(0, 442).width(375.dp).clearAndSetSemantics { contentDescription = description })

        WText(
            ctx.data.car?.let { f.string(R.string.wrapped_km_caption, it.name) } ?: f.string(R.string.wrapped_km_captionNoCar),
            18f, color = Color.White, tracking = -0.02f, lineHeight = 24f, align = TextAlign.Center,
            modifier = Modifier.at(24, 530).width(327.dp).rise(0.8f),
        )
    }
}

/** Drawn in a 300 × 166 box, centre at (150, 150). */
private fun DrawScope.drawDial(time: StoryTime) {
    val topLeft = Offset(12f, 12f)
    val size = Size(276f, 276f)
    val track = Stroke(12f, cap = StrokeCap.Round)
    drawArc(Color(0xFFA3131A), 180f, 180f, useCenter = false, topLeft = topLeft, size = size, style = track)
    val fill = 0.733f * WEasing.Out.at(time.progress(0.4f, 2.2f))
    if (fill > 0f) drawArc(Color(0xFFF2B33D), 180f, 180f * fill, useCenter = false, topLeft = topLeft, size = size, style = track)

    for (step in 0..30) {
        val isMajor = step % 5 == 0
        val angle = Math.PI.toFloat() * (1f + step / 30f)
        fun point(radius: Float) = Offset(150f + radius * cos(angle), 150f + radius * sin(angle))
        drawLine(
            Color.White.copy(alpha = if (isMajor) 1f else 0.55f), point(if (isMajor) 118f else 114f), point(if (isMajor) 100f else 108f),
            strokeWidth = if (isMajor) 4f else 2f, cap = StrokeCap.Round,
        )
    }
}

/** 9 · Roadside assistance: how many times Mobilawy came to the rescue. */
@Composable
internal fun RoadsideStory(ctx: StoryContext) {
    val f = ctx.format
    val roadside = ctx.data.roadside ?: return
    val top = roadside.top.orEmpty()

    StoryCanvas(Brush.verticalGradient(listOf(WColor.Leaf, WColor.DeepLeaf))) {
        StoryTitle(f.string(R.string.wrapped_roadside_eyebrow), f.string(R.string.wrapped_roadside_title), eyebrowColor = WColor.Navy)

        ArtView(
            ArtData.TowTruck,
            Modifier.place(258f, 176f, 96f, 64f).posed { time ->
                Pose(x = keyframes(time.progress(0.3f, 1f), WEasing.Out, 0f to 160f, 0.7f to -8f, 1f to 0f), rotation = 6f)
            },
        )

        val number = f.number(roadside.requests)
        val size = fittedSize(number, 240f, 128f, -0.05f)
        val stroke = outline(3f)
        Box(Modifier.place(20f, 170f, 130f, 240f).pop(0.3f).clearAndSetSemantics { contentDescription = number }) {
            WText(number, size, color = Color.White, tracking = -0.05f, lineHeight = 240f, softWrap = false)
            WText(number, size, color = WColor.Navy, tracking = -0.05f, lineHeight = 240f, softWrap = false, drawStyle = stroke)
        }
        WText(f.plural(R.plurals.wrapped_roadside_times, roadside.requests), 30f, color = Color.White, tracking = -0.02f, lineHeight = 34f,
            modifier = Modifier.at(150, 280).width(201.dp).rise(0.6f))

        top.firstOrNull()?.let { first ->
            WhiteCard(
                label = f.string(R.string.wrapped_roadside_most),
                title = first.name,
                caption = f.plural(R.plurals.wrapped_roadside_share, roadside.requests, f.number(first.count), f.number(roadside.requests)),
                labelColor = WColor.Red,
                modifier = Modifier.at(24, 460).rise(1f),
            )
        }
        top.getOrNull(1)?.let { second ->
            Chip(f.string(R.string.wrapped_roadside_other, second.name, f.number(second.count)), WColor.Navy, Color.White,
                Modifier.at(38, 612).pop(1.4f, -3f, 0.6f))
        }
        if (roadside.completed != null && roadside.completed > 0) {
            Chip(f.string(R.string.wrapped_roadside_completed, f.number(roadside.completed), f.number(roadside.requests)), Color(0xFFC8000A), Color.White,
                Modifier.at(if (top.size > 1) 160 else 38, 623).pop(1.55f, 3f, 0.6f))
        }
    }
}

/** 10 · Loyalty: points and money as two columns growing up. */
@Composable
internal fun LoyaltyStory(ctx: StoryContext) {
    val f = ctx.format
    val loyalty = ctx.data.loyalty ?: return
    val redeemed = loyalty.pointsRedeemed ?: 0

    StoryCanvas(background = {
        Box(
            Modifier.matchParentSize().background(WColor.Navy).drawBehind {
                drawRect(Brush.radialGradient(
                    listOf(WColor.Electric.copy(alpha = 0.53f), WColor.Electric.copy(alpha = 0f)),
                    center = Offset(size.width / 2f, 0f), radius = size.width * 0.853f,
                ))
            },
        )
    }) {
        StoryTitle(f.string(R.string.wrapped_loyalty_eyebrow), f.string(R.string.wrapped_loyalty_title))

        Row(Modifier.place(20f, 222f, 335f, 470f), horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.Bottom) {
            if (loyalty.pointsEarned > 0) {
                LoyaltyColumn(
                    430f, 0.3f, WColor.Electric, f.string(R.string.wrapped_loyalty_points),
                    if (redeemed > 0) f.string(R.string.wrapped_loyalty_points_caption, f.number(redeemed)) else f.string(R.string.wrapped_loyalty_points_captionNoRedeem),
                    loyalty.pointsEarned, 1.8f, f::number,
                )
            }
            if (loyalty.cashback > 0) {
                LoyaltyColumn(360f, 0.7f, WColor.Green, f.string(R.string.wrapped_loyalty_money), f.string(R.string.wrapped_loyalty_money_caption),
                    loyalty.cashback, 1.7f, f::money)
            }
        }
    }
}

@Composable
private fun LoyaltyColumn(height: Float, delay: Float, background: Color, label: String, caption: String, value: Int, duration: Float, format: (Int) -> String) {
    val counted by rememberCountUp(value, duration)
    Column(
        Modifier
            .width(161.dp)
            .height(height.dp)
            .posed(TransformOrigin(0.5f, 1f)) { time ->
                Pose(scaleY = keyframes(time.progress(delay, 1f), WEasing.Spring, 0f to 0f, 0.7f to 1.04f, 1f to 1f))
            }
            .clip(ColumnShape())
            .background(background)
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        WText(label.uppercase(), 12f, color = Color.White, tracking = 0.12f)
        WText(format(counted), fittedSize(format(value), 28f, 137f, -0.03f), color = Color.White, tracking = -0.03f, lineHeight = 30f, softWrap = false)
        WText(caption, 12f, color = Color.White, weight = FontWeight.Normal, lineHeight = 16f)
    }
}
