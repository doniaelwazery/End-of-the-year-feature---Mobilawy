package com.mobilawy.wrapped.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.design.ArtData
import com.mobilawy.wrapped.design.ArtView
import com.mobilawy.wrapped.design.LocalStoryClock
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.StoryTime
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.artPath
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.drawArt
import com.mobilawy.wrapped.design.highlighted
import com.mobilawy.wrapped.design.inPoints
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.wTextStyle

/** 5 · Fuel: the number of fills echoed three times, the monthly average and two chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FuelStory(ctx: StoryContext) {
    val f = ctx.format
    val fuel = ctx.data.fuel ?: return

    StoryCanvas(Brush.verticalGradient(listOf(WColor.Red, WColor.DarkRed))) {
        EchoNumber(f.number(fuel.fills), 150f, countTo = fuel.fills, format = f::number)

        Column(Modifier.at(24, 502).width(327.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WText(
                if (fuel.grade.isNullOrEmpty()) f.string(R.string.wrapped_fuel_fillsNoGrade) else f.string(R.string.wrapped_fuel_fills, fuel.grade),
                30f, color = Color.White, tracking = -0.02f, lineHeight = 32f, align = TextAlign.Center, modifier = Modifier.rise(0.8f),
            )
            if (fuel.perMonth > 0) {
                WText(f.plural(R.plurals.wrapped_fuel_monthly, fuel.perMonth, f.number(fuel.perMonth)), 15f, color = Color.White,
                    weight = FontWeight.Normal, lineHeight = 21f, align = TextAlign.Center, modifier = Modifier.rise(1f))
            }
        }

        FlowRow(
            Modifier.at(20, 612).width(335.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!fuel.grade.isNullOrEmpty()) {
                Chip(f.string(R.string.wrapped_fuel_favoriteGrade, fuel.grade), WColor.Yellow, WColor.Navy, Modifier.pop(1.55f, 2f, 0.6f))
            }
            if (fuel.peakMonth != null && fuel.peakMonth in 1..12) {
                Chip(f.string(R.string.wrapped_fuel_peakMonth, f.month(fuel.peakMonth)), WColor.Navy, Color.White, Modifier.pop(1.7f, -2f, 0.6f))
            }
        }
    }
}

private class Sparkle(val x: Float, val y: Float, val size: Float, val delay: Float)

private val sparkles = listOf(
    Sparkle(308f, 96f, 28f, 1.6f), Sparkle(6f, 186f, 20f, 1.9f), Sparkle(338f, 408f, 18f, 2.2f),
    Sparkle(308f, 640f, 22f, 2.5f), Sparkle(27f, 587f, 18f, 2.8f),
)

/** 7 · Oil: a jug slides in, pours, and the oil rises while the gauge fills and the number counts. */
@Composable
internal fun OilStory(ctx: StoryContext) {
    val f = ctx.format
    val oil = ctx.data.oil ?: return

    StoryCanvas(WColor.Yellow) {
        Canvas(
            Modifier.place(22f, 176f, 330f, 548f).posed { time ->
                val v = WEasing.Out.at(time.progress(0f, 1f))
                Pose(scale = 0.6f + 0.4f * v, opacity = v)
            },
        ) { drawOval(Color(0xFFF7C25E)) }

        for (sparkle in sparkles) {
            ArtView(ArtData.Sparkle, Modifier.place(sparkle.x, sparkle.y, sparkle.size, sparkle.size)
                .posed { Pose.twinkle(it.phase(sparkle.delay, 1.8f), rest = 0f) })
        }

        val changes by rememberCountUp(oil.changes, 2f, 2.25f)
        WText(f.number(changes), 72f, color = WColor.Ink, tracking = -0.02f, lineHeight = 76f, align = TextAlign.Center, softWrap = false,
            modifier = Modifier.at(0, 104).width(375.dp).posed { time ->
                val v = WEasing.Spring.at(time.progress(2.2f, 0.35f))
                Pose(scale = 0.5f + 0.5f * v, opacity = v)
            })

        Column(Modifier.at(0, 190).width(375.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            WText(f.plural(R.plurals.wrapped_oil_caption, oil.changes), 20f, color = WColor.Ink, tracking = -0.02f, lineHeight = 25f,
                align = TextAlign.Center, modifier = Modifier.rise(0.3f))
            if (oil.pointsEarned != null && oil.pointsEarned > 0) {
                WText(
                    highlighted(f.string(R.string.wrapped_oil_points, f.number(oil.pointsEarned)), emphasis = WColor.Blue), 17f, color = WColor.Ink,
                    modifier = Modifier.rise(0.5f).clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }

        OilGauge(f.string(R.string.wrapped_oil_min), f.string(R.string.wrapped_oil_max))
        OilStream()
        OilJug()
        OilFill()
    }
}

/** MIN–MAX tube; the ticks turn green one by one while it fills. */
@Composable
private fun OilGauge(min: String, max: String) {
    val clock = LocalStoryClock.current
    Box(Modifier.at(28, 296).size(319.dp, 84.dp).clearAndSetSemantics { }) {
        Canvas(Modifier.size(319.dp, 60.dp)) {
            val time = clock.now
            inPoints { drawGauge(time) }
        }
        Row(Modifier.place(-6f, 64f, 331f, 20f), horizontalArrangement = Arrangement.SpaceBetween) {
            WText(min, 13f, color = WColor.Ink, tracking = 0.06f, softWrap = false)
            WText(max, 13f, color = WColor.Ink, tracking = 0.06f, softWrap = false)
        }
    }
}

private fun DrawScope.drawGauge(time: StoryTime) {
    drawRoundRect(Color.White, Offset.Zero, Size(319f, 32f), CornerRadius(16f))
    drawRoundRect(WColor.Ink, Offset(1.5f, 1.5f), Size(316f, 29f), CornerRadius(14.5f), style = Stroke(3f))
    val fill = WEasing.Gauge.at(time.progress(2.25f, 2f))
    if (fill > 0f) {
        drawRoundRect(WColor.Ink, Offset(6f, 6f), Size(250f * fill, 20f), CornerRadius(10f * fill.coerceAtMost(1f), 10f))
    }
    for (i in 0 until 22) {
        val isLit = i < 17
        val p = if (isLit) time.progress(2.25f + 0.1176f * i, 0.3f) else 0f
        val stretch = if (isLit) keyframes(p, WEasing.Ease, 0f to 0.6f, 0.6f to 1.35f, 1f to 1f) else 1f
        val green = if (isLit) WEasing.Ease.at(p) else 0f
        val height = 11f * stretch
        val topLeft = Offset(6f + 14.4f * i, 47.5f - height / 2f)
        drawRoundRect(Color(0xFF8B7F4E).copy(alpha = 0.45f * (1f - green)), topLeft, Size(6f, height), CornerRadius(3f))
        drawRoundRect(Color(0xFF2FA84F).copy(alpha = green), topLeft, Size(6f, height), CornerRadius(3f))
    }
}

private val streamPath by lazy { artPath("M169 523 C139 543 126 500 122 768") }

@Composable
private fun OilStream() {
    val clock = LocalStoryClock.current
    Canvas(Modifier.place(0f, 0f, 375f, 812f)) {
        val time = clock.now
        val down = WEasing.Drop.at(time.progress(1.75f, 0.3f))
        val end = WEasing.EaseIn.at(time.progress(3.35f, 0.35f))
        val top = 812f * end
        val bottom = 812f - 300f * (1f - down)
        if (bottom <= top) return@Canvas
        val alpha = 1f - end
        val flow = -22f * (time.phase(0f, 0.6f) ?: 0f)
        inPoints {
            clipRect(0f, top, 375f, bottom) {
                drawPath(streamPath, WColor.Ink, alpha = alpha, style = Stroke(12f, cap = StrokeCap.Round))
                drawPath(streamPath, Color(0xFFF2B33D), alpha = alpha, style = Stroke(7f, cap = StrokeCap.Round))
                drawPath(streamPath, Color(0xFFFFF1C4), alpha = alpha,
                    style = Stroke(1.6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), flow)))
            }
        }
    }
}

@Composable
private fun OilJug() {
    val measurer = rememberTextMeasurer()
    val style26 = wTextStyle(26f)
    val style13 = wTextStyle(13f, color = Color.White)
    val style18 = wTextStyle(18f, color = Color.White)
    // The label is part of the drawing, so it is not translated.
    val labels = remember(measurer, style26, style13, style18) {
        val brand = buildAnnotatedString {
            withStyle(SpanStyle(WColor.Blue)) { append("M") }
            withStyle(SpanStyle(WColor.Red)) { append("o") }
            withStyle(SpanStyle(WColor.Blue)) { append("bil") }
        }
        listOf(
            measurer.measure(brand, style26) to Offset(34f, 80f),
            measurer.measure(AnnotatedString("Super 3000"), style13) to Offset(32f, 117f),
            measurer.measure(AnnotatedString("5W-30"), style18) to Offset(32f, 137f),
        )
    }
    Canvas(
        Modifier.place(184.2f, 409.8f, 150f, 160f).posed { time ->
            val out = time.progress(3.4f, 0.7f)
            when {
                time.isStill -> Pose(opacity = 0f)
                out > 0f -> {
                    val v = WEasing.Drop.at(out)
                    Pose(x = 190f * v, y = -150f * v, rotation = -70f + 50f * v, opacity = 1f - v)
                }
                else -> {
                    val p = time.progress(0f, 1.75f)
                    val e = WEasing.Linear
                    Pose(
                        x = keyframes(p, e, 0f to 150f, 0.37f to 150f, 0.55f to 70f, 0.8f to 20f, 1f to 0f),
                        y = keyframes(p, e, 0f to -40f, 0.37f to -40f, 0.55f to -30f, 0.8f to -8f, 1f to 0f),
                        rotation = keyframes(p, e, 0f to 0f, 0.37f to 0f, 0.55f to -6f, 0.8f to -52f, 1f to -70f),
                        opacity = keyframes(p, e, 0f to 0f, 0.36f to 0f, 0.37f to 1f, 1f to 1f),
                    )
                }
            }
        },
    ) {
        inPoints { drawArt(ArtData.OilJug) }
        for ((text, baseline) in labels) drawBaselineText(text, baseline)
    }
}

/** Draws text with its baseline at [point] (design points), like an SVG `<text>`. */
private fun DrawScope.drawBaselineText(text: TextLayoutResult, point: Offset) {
    drawText(text, topLeft = Offset(point.x.dp.toPx(), point.y.dp.toPx() - text.firstBaseline))
}

private class Bubble(val x: Float, val y: Float, val size: Float, val delay: Float)

private val bubbles = listOf(
    Bubble(30f, 120f, 9f, 0f), Bubble(80f, 260f, 6f, 0.6f), Bubble(140f, 60f, 7f, 1.1f), Bubble(190f, 200f, 10f, 0.3f),
    Bubble(240f, 320f, 6f, 0.9f), Bubble(300f, 140f, 8f, 1.4f), Bubble(340f, 260f, 7f, 0.2f), Bubble(110f, 380f, 5f, 1.7f),
    Bubble(60f, 40f, 6f, 2.1f), Bubble(270f, 60f, 9f, 1.2f), Bubble(210f, 420f, 7f, 0.5f),
)
private const val WAVE = "M0 16 C47 4 94 28 141 16 C188 4 235 4 282 16 C329 28 376 28 423 16 C470 4 517 4 564 16 C611 28 658 28 750 16"
private val waveLine by lazy { artPath(WAVE) }
private val waveBody by lazy { artPath("$WAVE L750 34 L0 34 Z") }

/**
 * The rising oil with its wave and bubbles. Three design widths wide, so it also
 * reaches the edges of wider screens.
 */
@Composable
private fun OilFill() {
    val clock = LocalStoryClock.current
    Canvas(Modifier.place(-375f, 0f, 1125f, 1000f)) {
        val time = clock.now
        val rise = WEasing.Pour.at(time.progress(2.8f, 1.6f))
        inPoints {
            translate(0f, 812f - 376f * rise) {
                val slide = -375f * (time.phase(0f, 2.4f) ?: 0f)
                for (tile in 0..1) {
                    translate(slide + tile * 750f, 0f) {
                        drawPath(waveBody, Color(0xFFF7C04F))
                        drawPath(waveLine, WColor.Ink, style = Stroke(3f))
                        for (x in floatArrayOf(30f, 405f)) {
                            drawLine(Color.White.copy(alpha = 0.8f), Offset(x, 26f), Offset(x + 66f, 26f), strokeWidth = 2.5f, cap = StrokeCap.Round)
                        }
                    }
                }
                drawRect(
                    Brush.verticalGradient(0f to Color(0xFFF7C04F), 0.35f to Color(0xFFEFAE35), 1f to Color(0xFFE39A1C), startY = 33f, endY = 812f),
                    Offset(0f, 33f), Size(1125f, 960f),
                )
                for (bubble in bubbles) {
                    val phase = time.phase(bubble.delay + 3f, 2.6f) ?: continue
                    val opacity = keyframes(phase, WEasing.EaseIn, 0f to 0f, 0.2f to 1f, 1f to 0f)
                    val y = 33f + bubble.y + 40f - 100f * WEasing.EaseIn.at(phase)
                    val r = bubble.size / 2f
                    drawCircle(Color.White.copy(alpha = 0.75f * opacity), r - 0.75f, Offset(375f + bubble.x + r, y + r), style = Stroke(1.5f))
                }
            }
        }
    }
}
