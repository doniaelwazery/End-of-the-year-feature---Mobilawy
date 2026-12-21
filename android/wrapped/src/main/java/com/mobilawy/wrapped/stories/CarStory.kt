package com.mobilawy.wrapped.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.design.Art
import com.mobilawy.wrapped.design.ArtData
import com.mobilawy.wrapped.design.ArtView
import com.mobilawy.wrapped.design.LocalStoryClock
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.StoryCanvas
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.artPath
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.drawArt
import com.mobilawy.wrapped.design.fittedSize
import com.mobilawy.wrapped.design.inPoints
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.softShadow

/** 3 · Your car: a night drive towards the viewer, headlights flash, then the licence plate flips up. */
@Composable
internal fun CarStory(ctx: StoryContext) {
    val f = ctx.format
    val car = ctx.data.car ?: return

    StoryCanvas(cssLinear(180f, 0f to Color(0xFF000B33), 0.45f to Color(0xFF0A2A78), 1f to WColor.Blue)) {
        NightDrive()

        StoryTitle(f.string(R.string.wrapped_car_eyebrow), f.string(R.string.wrapped_car_title, ctx.year), y = 116f, size = 30f, lineHeight = 37f)

        val description = f.string(R.string.wrapped_car_a11y, car.make, car.model, car.year?.toString().orEmpty())
        val clock = LocalStoryClock.current
        fun plate() = WEasing.Spring.at(clock.now.progress(1.3f, 0.8f))
        // perspective(600px) rotateX(80deg) translateY(30px) → flat, around the bottom edge.
        Box(
            Modifier
                .place(32f, 462f, 311f, 118f)
                .graphicsLayer {
                    val v = plate()
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    cameraDistance = 8.33f
                    rotationX = 80f * (1f - v)
                    alpha = v.coerceIn(0f, 1f)
                }
                .graphicsLayer { translationY = 30.dp.toPx() * (1f - plate()) }
                .clearAndSetSemantics { contentDescription = description },
        ) {
            Plate(ctx, car)
        }

        if (car.isPrimary == true) {
            WText(
                f.string(R.string.wrapped_car_primary), 12f, color = WColor.Navy, softWrap = false,
                modifier = Modifier
                    .at(252, 442)
                    .pop(2f, 8f, 0.6f)
                    .clip(RoundedCornerShape(50))
                    .background(WColor.Yellow)
                    .border(2.dp, WColor.Navy, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        val garage = car.garageCount ?: 0
        if (garage > 0) {
            // The drawing has two cars; its first three layers are the first one.
            val art = if (garage > 1) ArtData.Garage else Art(ArtData.Garage.size, ArtData.Garage.layers.take(3))
            Tile(garage, { f.plural(R.plurals.wrapped_car_garage, garage, f.number(it)) }, f.string(R.string.wrapped_car_garage_caption), false,
                Modifier.at(32, 598).pop(2.2f, 2f, 0.6f)) { ArtView(art, Modifier.size(62.dp, 22.dp)) }
        }
        val drivers = car.driverCount ?: 0
        if (drivers > 0) {
            Tile(drivers, { f.plural(R.plurals.wrapped_car_drivers, drivers, f.number(it)) }, f.string(R.string.wrapped_car_drivers_caption), true,
                Modifier.at(188, 598).pop(2.35f, -2f, 0.6f)) { DriverCircles(car.driverInitials.orEmpty(), drivers) }
        }
    }
}

private val stars = listOf(40f to 200f, 96f to 236f, 300f to 190f, 340f to 250f, 250f to 226f, 60f to 270f, 180f to 184f)
private val roadDashes by lazy {
    artPath("M186.9 10.2 L188.1 10.2 L188.3 30.7 L186.7 30.7 Z M186.6 51.2 L188.4 51.2 L188.8 87 L186.2 87 Z M185.9 122.9 L189.1 122.9 L189.6 184.3 L185.4 184.3 Z M184.9 235.5 L190.1 235.5 L190.9 327.7 L184.1 327.7 Z M183.5 399.4 L191.5 399.4 L192.5 512 L182.5 512 Z")
}
private val speedLines by lazy { artPath("M10 20 L70 20 M0 60 L52 60 M18 100 L80 100 M305 30 L365 30 M320 72 L375 72 M296 112 L350 112") }
private val beams by lazy { artPath("M110 0 L132 0 L190 200 L10 200 Z M244 0 L266 0 L365 200 L186 200 Z") }

@Composable
private fun NightDrive() {
    val clock = LocalStoryClock.current
    stars.forEachIndexed { index, (x, y) ->
        Box(
            Modifier
                .place(x, y, 3f, 3f)
                .posed { Pose.twinkle(it.phase(index * 0.3f, 2.4f), rest = 0.6f) }
                .clip(CircleShape)
                .background(Color.White),
        )
    }

    // A yellow ellipse blurred by 60pt behind the car.
    Canvas(Modifier.place(-23f, 172f, 420f, 260f)) {
        inPoints {
            scale(1f, 0.62f, pivot = Offset(210f, 130f)) {
                drawCircle(
                    Brush.radialGradient(
                        0f to WColor.Yellow.copy(alpha = 0.30f), 0.4f to WColor.Yellow.copy(alpha = 0.21f),
                        0.75f to WColor.Yellow.copy(alpha = 0.05f), 1f to WColor.Yellow.copy(alpha = 0f),
                        center = Offset(210f, 130f), radius = 210f,
                    ),
                    radius = 210f, center = Offset(210f, 130f),
                )
            }
        }
    }

    // Wider and taller than the design so the road also fills other screen shapes.
    Canvas(Modifier.place(-500f, 300f, 1375f, 700f)) {
        val dash = 40f * (clock.now.phase(0f, 0.7f) ?: 0f)
        inPoints { translate(500f, 0f) { drawRoad(dash) } }
    }

    Canvas(Modifier.place(0f, 316f, 375f, 140f)) {
        val phase = clock.now.phase(0f, 0.5f)
        inPoints {
            translate(if (phase == null) 0f else 14f - 28f * phase, 0f) {
                drawPath(speedLines, Color.White.copy(alpha = 0.35f * (if (phase == null) 1f else 0.5f + 0.5f * phase)),
                    style = Stroke(3f, cap = StrokeCap.Round))
            }
        }
    }

    Canvas(Modifier.place(0f, 362f, 375f, 200f)) {
        val opacity = keyframes(clock.now.progress(1.1f, 1.4f), WEasing.EaseOut, 0f to 0f, 0.15f to 1f, 0.3f to 0.2f, 0.45f to 1f, 1f to 1f)
        val light = Color(0xFFFFF1C4)
        inPoints {
            drawPath(beams, Brush.verticalGradient(listOf(light.copy(alpha = 0.55f), light.copy(alpha = 0f)), startY = 0f, endY = 200f), alpha = opacity)
        }
    }

    Canvas(
        Modifier.place(72f, 282f, 230f, 160f).posed(TransformOrigin(0.5f, 1f)) { time ->
            val p = time.progress(0.2f, 1.1f)
            Pose(
                y = keyframes(p, WEasing.Out, 0f to -40f, 0.7f to 4f, 0.85f to -3f, 1f to 0f),
                scale = keyframes(p, WEasing.Out, 0f to 0.25f, 0.7f to 1.04f, 0.85f to 1f, 1f to 1f),
                opacity = keyframes(p, WEasing.Out, 0f to 0f, 0.7f to 1f, 1f to 1f),
            )
        },
    ) {
        val flash = keyframes(clock.now.progress(1.1f, 1.4f), WEasing.Ease, 0f to 0f, 0.15f to 1f, 0.3f to 0f, 0.45f to 1f, 1f to 0f)
        inPoints { drawArt(ArtData.Car, flash) }
    }
}

private fun DrawScope.drawRoad(dash: Float) {
    // The road edges leave (176, 0) and (199, 0) and pass (-95, 512) and (470, 512).
    val depth = 700f
    val spread = 271f * depth / 512f
    val road = Path().apply {
        moveTo(176f, 0f)
        lineTo(199f, 0f)
        lineTo(199f + spread, depth)
        lineTo(176f - spread, depth)
        close()
    }
    drawPath(road, Color(0xFF0A1A4A))
    val edge = Color.White.copy(alpha = 0.55f)
    drawLine(edge, Offset(176f, 0f), Offset(176f - spread, depth), strokeWidth = 3f)
    drawLine(edge, Offset(199f, 0f), Offset(199f + spread, depth), strokeWidth = 3f)
    translate(0f, dash) { drawPath(roadDashes, WColor.Yellow) }
}

/** The licence plate: strip on top, make and model, model year. */
@Composable
private fun Plate(ctx: StoryContext, car: WrappedData.Car) {
    val f = ctx.format
    Box(
        Modifier
            .size(311.dp, 118.dp)
            .softShadow(Color(0xFF00001A).copy(alpha = 0.45f), blur = 18f, y = 12f, corner = 16f, fill = WColor.Navy)
            .clip(RoundedCornerShape(16.dp))
            .background(WColor.Navy)
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White),
    ) {
        Row(
            Modifier.size(303.dp, 26.dp).background(WColor.Blue).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WText(f.string(R.string.wrapped_car_strip), 11f, color = Color.White, tracking = 0.12f, softWrap = false)
            WText(ctx.year, 11f, color = Color.White, tracking = 0.12f, softWrap = false)
        }

        val make = car.make.uppercase()
        val model = car.model.uppercase()
        val width = if (car.year == null) 279f else 164f
        Column(Modifier.at(12, 36)) {
            WText(make, fittedSize(make, 26f, width, 0.02f), color = WColor.Navy, tracking = 0.02f, lineHeight = 28f, softWrap = false)
            WText(model, fittedSize(model, 26f, width, 0.02f), color = WColor.Blue, tracking = 0.02f, lineHeight = 28f, softWrap = false)
        }

        if (car.year != null) {
            Box(Modifier.at(182, 38).size(3.dp, 62.dp).background(WColor.Navy.copy(alpha = 0.2f)))
            Column(Modifier.at(196, 40)) {
                WText(car.year.toString(), 40f, color = WColor.Navy, lineHeight = 44f, softWrap = false)
                WText(f.string(R.string.wrapped_car_modelYear), 9f, color = WColor.Gray, tracking = 0.14f, softWrap = false)
            }
        }
    }
}

/** [value] makes the text for the counting number ("2 cars"). */
@Composable
private fun Tile(count: Int, value: (Int) -> String, caption: String, highlighted: Boolean, modifier: Modifier, icon: @Composable () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val ink = if (highlighted) WColor.Navy else Color.White
    val shown by rememberCountUp(count, 0.7f)
    Column(
        modifier
            .width(155.dp)
            .clip(shape)
            .background(if (highlighted) WColor.Yellow else Color.White.copy(alpha = 0.12f))
            .border(1.5.dp, Color.White.copy(alpha = if (highlighted) 0f else 0.25f), shape)
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(Modifier.padding(bottom = 4.dp).height(22.dp)) { icon() }
        WText(value(shown), fittedSize(value(count), 24f, 127f), color = ink, lineHeight = 30f, softWrap = false)
        WText(caption, 13f, color = ink.copy(alpha = 0.8f), maxLines = 1)
    }
}

/** Up to three overlapping circles with the drivers' initials. */
@Composable
private fun DriverCircles(initials: List<String>, count: Int) {
    Box(Modifier.size(62.dp, 22.dp).clearAndSetSemantics { }) {
        listOf(WColor.Blue, WColor.Red, WColor.Green).take(count).forEachIndexed { index, color ->
            Box(
                Modifier.at(index * 16, 0).size(22.dp).clip(CircleShape).background(WColor.Yellow).padding(1.dp).clip(CircleShape).background(color),
                contentAlignment = Alignment.Center,
            ) {
                WText(initials.getOrNull(index)?.take(1).orEmpty(), 10f, color = Color.White, softWrap = false)
            }
        }
    }
}
