package com.mobilawy.wrapped.stories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.WrappedData
import com.mobilawy.wrapped.design.Marquee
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
import com.mobilawy.wrapped.design.marqueeText
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.pop
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.softShadow
import com.mobilawy.wrapped.design.sticker
import com.mobilawy.wrapped.player.tappable

/** 1 · Intro: tilted scrolling marquee rows, stickers, greeting and "Start the ride". */
@Composable
internal fun IntroStory(ctx: StoryContext) {
    val f = ctx.format
    StoryCanvas(cssLinear(160f, listOf(WColor.Electric, WColor.Blue, WColor.Violet))) {
        Column(
            Modifier.place(-110f, 108f, 595f, 304f).posed { time ->
                val v = WEasing.Out.at(time.progress(0f, 1f))
                Pose(scale = 1.4f - 0.4f * v, rotation = -9f, opacity = v)
            },
        ) {
            MarqueeRow(f.string(R.string.wrapped_marquee_wrapUp, ctx.year), 16f, false, null)
            MarqueeRow(f.string(R.string.wrapped_marquee_fullTank), 12f, true, WColor.Yellow)
            MarqueeRow(f.string(R.string.wrapped_marquee_brand), 18f, false, null)
            MarqueeRow(f.string(R.string.wrapped_marquee_onTheRoad), 14f, true, WColor.White)
        }

        Sticker(StickerKind.Drop, Modifier.at(22, 404).size(64.dp).sticker(0.6f, -14f), hasShadow = true)
        Sticker(StickerKind.Mark, Modifier.at(299, 402).size(62.dp).sticker(0.75f, 0f), hasShadow = true)
        Sticker(StickerKind.Ticket, Modifier.at(270, 110).size(80.dp).sticker(0.9f, -8f), hasShadow = true)

        Column(Modifier.at(24, 492).width(327.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WText(f.string(R.string.wrapped_intro_title, ctx.data.user.firstName, ctx.year), 34f,
                color = Color.White, tracking = -0.02f, lineHeight = 38f, modifier = Modifier.rise(0.5f))
            WText(f.string(R.string.wrapped_intro_body), 15f, color = Color.White, weight = FontWeight.Normal,
                lineHeight = 21f, modifier = Modifier.rise(0.7f))
        }

        Box(
            Modifier
                .at(24, 690)
                .size(327.dp, 52.dp)
                .rise(1f)
                .tappable(onClick = ctx.next)
                .softShadow(Color.Black.copy(alpha = 0.35f), blur = 20f, y = 8f, corner = 26f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            WText(f.string(R.string.wrapped_intro_cta), 16f, color = WColor.Blue)
        }
    }
}

@Composable
private fun MarqueeRow(word: String, duration: Float, reversed: Boolean, strokeColor: Color?) {
    val stroke = outline(2f)
    Marquee(duration, Modifier.height(76.dp), reversed) {
        WText(
            marqueeText(word), 72f, color = strokeColor ?: Color.White, tracking = -0.04f, lineHeight = 76f,
            maxLines = 1, softWrap = false, drawStyle = if (strokeColor != null) stroke else null,
        )
    }
}

/** 2 · Time on Mobilawy: "With Mobilawy since March 2023", or "You joined this year". */
@Composable
internal fun TimeStory(ctx: StoryContext) {
    val f = ctx.format
    val since = ctx.data.user.memberSince ?: WrappedData.MemberSince(ctx.data.year, 1)
    val years = ctx.data.year - since.year
    val joinedThisYear = years <= 0

    StoryCanvas(Brush.verticalGradient(listOf(WColor.Red, WColor.DarkRed))) {
        StoryTitle(
            f.string(R.string.wrapped_time_eyebrow),
            f.string(if (joinedThisYear) R.string.wrapped_time_joined else R.string.wrapped_time_since),
            eyebrowColor = Color(0xFFFFF3D9),
        )

        val counted by rememberCountUp(since.year, 0.9f)
        val yearSize = fittedSize(f.year(since.year), 150f, 330f, tracking = -0.05f)
        WText(f.year(counted), yearSize, color = WColor.Yellow, tracking = -0.05f, lineHeight = 150f, softWrap = false,
            modifier = Modifier.place(21f, 261f, 330f, 150f).pop(0.3f))

        WText(f.month(since.month), 56f, color = Color.White, tracking = -0.03f, lineHeight = 60f, softWrap = false,
            modifier = Modifier.at(24, 197).rise(0.6f))

        WhiteCard(
            label = f.string(if (joinedThisYear) R.string.wrapped_time_welcome else R.string.wrapped_time_makes),
            title = if (joinedThisYear) f.string(R.string.wrapped_time_firstYear) else f.plural(R.plurals.wrapped_time_years, years, f.number(years)),
            modifier = Modifier.at(24, 470).rise(1f),
        )

        // Above the white card.
        Sticker(StickerKind.Mark, Modifier.at(276, 420).size(84.dp).sticker(0.9f, 0f), hasShadow = true)

        WText(f.string(if (joinedThisYear) R.string.wrapped_time_footJoined else R.string.wrapped_time_foot), 15f, color = Color.White,
            weight = FontWeight.Normal, lineHeight = 21f, modifier = Modifier.at(24, 598).width(327.dp).rise(1.2f))
    }
}
