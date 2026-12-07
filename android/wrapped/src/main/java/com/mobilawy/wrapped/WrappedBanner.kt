package com.mobilawy.wrapped

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.design.LocalReduceMotion
import com.mobilawy.wrapped.design.LocalWrappedFont
import com.mobilawy.wrapped.design.Marquee
import com.mobilawy.wrapped.design.Sticker
import com.mobilawy.wrapped.design.StickerKind
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.cssLinear
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.rememberReduceMotion
import com.mobilawy.wrapped.design.sticker
import com.mobilawy.wrapped.player.tappable

/**
 * The Home-screen entry card ("Your 2026 Wrapped is here"). Height is 98dp;
 * width follows the container (335dp in the design). Open [WrappedScreen] from [onClick].
 */
@Composable
fun WrappedBanner(
    year: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = FontFamily.Default,
) {
    val yearText = year.toString()
    val label = stringResource(R.string.wrapped_banner_a11y, yearText)
    val reduce = rememberReduceMotion()
    val ring = rememberInfiniteTransition(label = "ring").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Restart, StartOffset(1000)), label = "ringValue",
    )

    CompositionLocalProvider(LocalWrappedFont provides fontFamily, LocalReduceMotion provides reduce) {
        Box(
            modifier
                .fillMaxWidth()
                .height(98.dp)
                .drawBehind {
                    // Pulsing yellow ring that invites the tap.
                    if (reduce) return@drawBehind
                    val p = (ring.value / 0.7f).coerceAtMost(1f)
                    val grow = 4.dp.toPx() * (0.5f + p)
                    drawRoundRect(
                        WColor.Yellow.copy(alpha = 0.9f * (1f - p)),
                        topLeft = androidx.compose.ui.geometry.Offset(-grow, -grow),
                        size = androidx.compose.ui.geometry.Size(size.width + grow * 2, size.height + grow * 2),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(2.dp.toPx()),
                    )
                }
                .tappable(label = label, onClick = onClick)
                .semantics { contentDescription = label }
                .shadow(9.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(cssLinear(120f, 0f to WColor.Violet, 0.55f to WColor.Blue, 1f to WColor.Electric)),
        ) {
            val stroke = outline(1.2f)
            Marquee(12_000, Modifier.padding(top = 2.dp).height(38.dp)) {
                WText(stringResource(R.string.wrapped_banner_marquee, yearText) + " ", 34f, color = Color.White.copy(alpha = 0.4f),
                    tracking = -0.03f, lineHeight = 38f, maxLines = 1, softWrap = false, drawStyle = stroke)
            }
            WText(
                stringResource(R.string.wrapped_banner_new), 10f, color = WColor.Navy,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WColor.Yellow)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Column(Modifier.padding(start = 14.dp, end = 70.dp, top = 44.dp)) {
                WText(stringResource(R.string.wrapped_banner_title, yearText), 16f, color = Color.White, lineHeight = 20f)
                WText(stringResource(R.string.wrapped_banner_cta), 12f, color = WColor.Yellow, modifier = Modifier.padding(top = 3.dp))
            }
            Sticker(
                StickerKind.Coin,
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 10.dp)
                    .size(44.dp)
                    .sticker(0, 12f),
            )
        }
    }
}

@Preview(widthDp = 375)
@Composable
private fun WrappedBannerPreview() {
    Box(Modifier.background(Color(0xFFF1F2F2)).padding(20.dp)) {
        WrappedBanner(year = 2026, onClick = {})
    }
}
