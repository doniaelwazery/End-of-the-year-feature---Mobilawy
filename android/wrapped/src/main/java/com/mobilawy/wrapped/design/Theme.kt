package com.mobilawy.wrapped.design

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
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
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** Mobilawy brand colours used by the Wrapped. */
internal object WColor {
    val Blue = Color(0xFF0C479D)
    val Electric = Color(0xFF1A5FC4)
    val Violet = Color(0xFF0A3878)
    val Navy = Color(0xFF001450)
    val Night = Color(0xFF001033)
    val Red = Color(0xFFFE000C)
    val DarkRed = Color(0xFFB0000A)
    val Orange = Color(0xFFF05822)
    val LightOrange = Color(0xFFF47B2C)
    val Yellow = Color(0xFFF2AC33)
    val Green = Color(0xFF00A14D)
    val Mint = Color(0xFF1FD47A)
    val DeepGreen = Color(0xFF00351B)
    val White = Color.White
}

/** Easing curves from the prototype. */
internal object WEasing {
    /** cubic-bezier(.22, 1, .36, 1): fast start, soft landing. */
    val Out = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    /** cubic-bezier(.34, 1.56, .64, 1): overshoot. */
    val Spring = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    /** Ease-out cubic, for counting numbers. */
    val Count = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
}

internal val LocalWrappedFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }
internal val LocalReduceMotion = staticCompositionLocalOf { false }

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
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Visible else TextOverflow.Ellipsis,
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
