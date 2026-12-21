package com.mobilawy.wrapped.stories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.design.Pose
import com.mobilawy.wrapped.design.StoryTime
import com.mobilawy.wrapped.design.WColor
import com.mobilawy.wrapped.design.WEasing
import com.mobilawy.wrapped.design.WText
import com.mobilawy.wrapped.design.at
import com.mobilawy.wrapped.design.fittedSize
import com.mobilawy.wrapped.design.outline
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rememberCountUp
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.design.softShadow
import com.mobilawy.wrapped.player.tappable

/** Small capitals line above a headline. */
@Composable
internal fun Eyebrow(text: String, color: Color, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    WText(text.uppercase(), 12f, color = color, tracking = 0.16f, align = align, modifier = modifier)
}

/** Eyebrow + headline at the top of most stories. */
@Composable
internal fun StoryTitle(eyebrow: String, title: String, y: Float = 118f, eyebrowColor: Color = WColor.Yellow, size: Float = 28f, lineHeight: Float = 32f) {
    Column(Modifier.at(24, y).width(327.dp)) {
        Eyebrow(eyebrow, eyebrowColor, Modifier.padding(bottom = 8.dp).rise())
        WText(title, size, color = Color.White, tracking = -0.02f, lineHeight = lineHeight, modifier = Modifier.rise(0.1f))
    }
}

/** White card with a small label, a big line and an optional caption. */
@Composable
internal fun WhiteCard(label: String, title: String, modifier: Modifier, caption: String? = null, labelColor: Color = WColor.Blue) {
    Column(
        modifier
            .width(327.dp)
            .softShadow(Color.Black.copy(alpha = 0.22f), blur = 20f, y = 14f, corner = 20f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .semantics(mergeDescendants = true) { }
            .padding(20.dp),
    ) {
        Eyebrow(label, labelColor)
        WText(title, fittedSize(title, 28f, 287f, tracking = -0.02f), color = WColor.Navy, tracking = -0.02f, lineHeight = 34f,
            softWrap = false, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
        if (caption != null) {
            WText(caption, 14f, color = WColor.Gray, weight = FontWeight.Normal, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** Tilted pill, e.g. "Super 95 fan". */
@Composable
internal fun Chip(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    WText(
        text, 14f, color = foreground, maxLines = 1, softWrap = false,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

/**
 * The same number three times: outline, solid, outline. Rows slide in from alternate sides.
 * [countTo] counts the middle row up to a value; null shows it still.
 */
@Composable
internal fun EchoNumber(text: String, y: Float, countTo: Int? = null, format: (Int) -> String = { it.toString() }) {
    fun slide(time: StoryTime, delay: Float, from: Float) =
        Pose(shiftX = from * (1f - WEasing.Out.at(time.progress(delay, 0.7f))))

    val size = fittedSize(text, 132f, 345f, tracking = -0.05f)
    val stroke = outline(2.5f)
    Box(Modifier.place(0f, y, 375f, 336f).clearAndSetSemantics { contentDescription = text }) {
        for (row in 0..1) {
            Box(Modifier.place(0f, row * 224f, 375f, 112f).posed { slide(it, row * 0.24f, -1.1f) }, contentAlignment = Alignment.Center) {
                WText(text, size, color = Color.White.copy(alpha = 0.9f), tracking = -0.05f, lineHeight = 112f, softWrap = false, drawStyle = stroke)
            }
        }
        Box(Modifier.place(0f, 112f, 375f, 112f).posed { slide(it, 0.12f, 1.1f) }, contentAlignment = Alignment.Center) {
            val shown = if (countTo != null) {
                val counted by rememberCountUp(countTo, 1.6f)
                format(counted)
            } else {
                text
            }
            WText(shown, size, color = WColor.Yellow, tracking = -0.05f, lineHeight = 112f, softWrap = false)
        }
    }
}

/** White and outline buttons on the last two stories. */
@Composable
internal fun StoryButton(title: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = true, height: Float = 50f, fontSize: Float = 15f) {
    val shape = RoundedCornerShape(50)
    val look = if (filled) Modifier.background(Color.White, shape) else Modifier.border(1.5.dp, Color.White, shape)
    Box(modifier.size(335.dp, height.dp).tappable(onClick = onClick).then(look), contentAlignment = Alignment.Center) {
        WText(title, fontSize, color = if (filled) WColor.Blue else Color.White)
    }
}
