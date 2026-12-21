package com.mobilawy.wrapped.design

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** Mobilawy brand colours used by the Wrap-up. */
internal object WColor {
    val Blue = Color(0xFF0C479D)
    val Electric = Color(0xFF1A5FC4)
    val Violet = Color(0xFF0A3878)
    val Navy = Color(0xFF001450)
    val Night = Color(0xFF001033)
    val Ink = Color(0xFF0B1A3C)
    val Red = Color(0xFFFE000C)
    val DarkRed = Color(0xFFB0000A)
    val Orange = Color(0xFFF05822)
    val Yellow = Color(0xFFF2AC33)
    val Green = Color(0xFF00A14D)
    val Leaf = Color(0xFF31A35D)
    val DeepLeaf = Color(0xFF22814A)
    val Gray = Color(0xFF6D6E71)
    val White = Color.White
}

/** The prototype's CSS timing functions. */
internal object WEasing {
    val Linear: Easing = LinearEasing
    /** CSS `ease`. */
    val Ease = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val EaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
    val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val InOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    /** `--out`: fast start, soft landing. */
    val Out = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    /** `--spring`: overshoot. */
    val Spring = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    /** One-off curves: rank star, fireworks, oil gauge, oil jug and stream, rising oil. */
    val Slam = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f)
    val Burst = CubicBezierEasing(0.15f, 0.7f, 0.3f, 1f)
    val Gauge = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)
    val Drop = CubicBezierEasing(0.5f, 0f, 0.75f, 0f)
    val Pour = CubicBezierEasing(0.3f, 0.1f, 0.35f, 1f)
}

internal val LocalWrappedFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

/** True when the user turned animations off in Developer options / Accessibility. */
@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * A linear gradient using CSS angles (0° points up, 90° points right), so values
 * can be copied 1:1 from the design. Stops are (position, colour).
 */
internal fun cssLinear(degrees: Float, vararg stops: Pair<Float, Color>): Brush = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val radians = Math.toRadians(degrees.toDouble())
        val dx = sin(radians).toFloat()
        val dy = -cos(radians).toFloat()
        // CSS gradient line length so corners get the end colours.
        val half = (kotlin.math.abs(size.width * dx) + kotlin.math.abs(size.height * dy)) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        return LinearGradientShader(
            from = Offset(center.x - dx * half, center.y - dy * half),
            to = Offset(center.x + dx * half, center.y + dy * half),
            colors = stops.map { it.second },
            colorStops = stops.map { it.first },
        )
    }
}

internal fun cssLinear(degrees: Float, colors: List<Color>): Brush =
    cssLinear(degrees, *colors.mapIndexed { i, c -> (if (colors.size == 1) 0f else i / (colors.size - 1f)) to c }.toTypedArray())

/** Absolute placement in design points (375 × 812 canvas). Not mirrored in RTL. */
internal fun Modifier.at(x: Number, y: Number): Modifier = absoluteOffset(x.toFloat().dp, y.toFloat().dp)

/**
 * A box at an exact place and size, also when it is larger than the canvas.
 * (`requiredSize` would centre it instead of keeping its top-left corner.)
 */
internal fun Modifier.place(x: Float, y: Float, width: Float, height: Float): Modifier =
    at(x, y).wrapContentSize(Alignment.TopStart, unbounded = true).size(width.dp, height.dp)

/**
 * Text in the brand font. Sizes are design points; the whole canvas scales,
 * so text does not follow the system font size (same as Instagram / Spotify stories).
 * `tracking` is in em, like CSS letter-spacing. `lineHeight` mirrors CSS line-height.
 */
@Composable
internal fun WText(
    text: String,
    size: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    weight: FontWeight = FontWeight.SemiBold,
    tracking: Float = 0f,
    lineHeight: Float? = null,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    drawStyle: DrawStyle? = null,
    softWrap: Boolean = true,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = wTextStyle(size, color, weight, tracking, lineHeight, align, drawStyle),
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = if (softWrap && maxLines != Int.MAX_VALUE) TextOverflow.Ellipsis else TextOverflow.Visible,
    )
}

@Composable
internal fun WText(
    text: AnnotatedString,
    size: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    weight: FontWeight = FontWeight.SemiBold,
    tracking: Float = 0f,
    lineHeight: Float? = null,
    align: TextAlign = TextAlign.Start,
) {
    BasicText(text = text, modifier = modifier, style = wTextStyle(size, color, weight, tracking, lineHeight, align, null))
}

@Composable
internal fun wTextStyle(
    size: Float,
    color: Color = Color.Unspecified,
    weight: FontWeight = FontWeight.SemiBold,
    tracking: Float = 0f,
    lineHeight: Float? = null,
    align: TextAlign = TextAlign.Start,
    drawStyle: DrawStyle? = null,
): TextStyle = TextStyle(
    color = color,
    fontSize = size.sp,
    fontWeight = weight,
    fontFamily = LocalWrappedFont.current,
    letterSpacing = tracking.em,
    lineHeight = (lineHeight ?: (size * 1.2f)).sp,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
    textAlign = align,
    drawStyle = drawStyle,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

/**
 * [size], or smaller when [text] would be wider than [maxWidth] design points.
 * For numbers that count up, pass the final text so the size does not change.
 */
@Composable
internal fun fittedSize(text: String, size: Float, maxWidth: Float, tracking: Float = 0f): Float {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = wTextStyle(size, tracking = tracking)
    return remember(text, style, density, maxWidth) {
        val width = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width / density.density
        if (width > maxWidth) size * maxWidth / width else size
    }
}

/** Hollow "outline" type from the design. [widthDp] is in design points. */
@Composable
internal fun outline(widthDp: Float): Stroke {
    val px = with(LocalDensity.current) { widthDp.dp.toPx() }
    return remember(px) { Stroke(width = px) }
}

/**
 * Copy where the part wrapped in `**…**` is emphasised (bold, or a colour).
 * Lets translators move the emphasis.
 */
internal fun highlighted(source: String, emphasis: Color? = null, bold: Boolean = false): AnnotatedString = buildAnnotatedString {
    source.split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(color = emphasis ?: Color.Unspecified, fontWeight = if (bold) FontWeight.SemiBold else null)) { append(part) }
        } else {
            append(part)
        }
    }
}

/** "WORD · WORD · " repeated, the unit used by every marquee row. */
internal fun marqueeText(word: String, times: Int = 2): String = "$word · ".repeat(times)
