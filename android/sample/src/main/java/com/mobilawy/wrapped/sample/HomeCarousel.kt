package com.mobilawy.wrapped.sample

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val CarouselCardHeight = 117.dp
private val Blue = Color(0xFF0C479D)

/** The KM card's gradient, exactly as in Figma: brand blue fading over white. */
private val KmGradient = Brush.horizontalGradient(
    0.0313f to Blue,
    0.334f to Blue.copy(alpha = 0.75f),
    0.5855f to Blue.copy(alpha = 0.495f),
    0.8557f to Blue.copy(alpha = 0.271f),
    1f to Blue.copy(alpha = 0.1f),
)

/**
 * Stands in for the cards at the top of Mobilawy Home: the Wrap-up card and the
 * KM reading card, side by side. The next card peeks in so people know to swipe.
 * When the KM card is dismissed, show the banner alone (98dp, full width).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeCarousel(banner: @Composable () -> Unit, onDismissKm: () -> Unit) {
    val state = rememberLazyListState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // 303dp on a 375dp screen: 20 margin, 12 gap and 40 of the next card.
        val cardWidth = maxWidth - 72.dp
        val half = with(LocalDensity.current) { cardWidth.toPx() / 2f }
        val page by remember(state, half) {
            derivedStateOf { if (state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > half) 1 else 0 }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LazyRow(
                state = state,
                flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start),
                // Vertical padding leaves room for the ring and the shadow.
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Box(Modifier.width(cardWidth)) { banner() } }
                item { KmCard(Modifier.width(cardWidth), onDismissKm) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (index in 0..1) {
                    val isCurrent = index == page
                    Box(
                        Modifier
                            .size(if (isCurrent) 18.dp else 6.dp, 6.dp)
                            .background(if (isCurrent) Blue else Color(0xFFB9CBE6), CircleShape),
                    )
                }
            }
        }
    }
}

/** Placeholder. The real app keeps its own KM card here. */
@Composable
private fun KmCard(modifier: Modifier, onDismiss: () -> Unit) {
    Box(
        modifier
            .height(CarouselCardHeight)
            .background(Color.White, RoundedCornerShape(12.dp))
            .background(KmGradient, RoundedCornerShape(12.dp)),
    ) {
        Column(
            Modifier.align(Alignment.CenterStart).padding(start = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText("Update KM Reading!", style = TextStyle(Color.White, 18.sp, FontWeight.SemiBold))
            BasicText(
                "Get recommendations, reminders, and a tailored plan.",
                Modifier.widthIn(max = 180.dp),
                style = TextStyle(Color.White, 13.sp),
            )
            BasicText("Update Now >", style = TextStyle(Color.White, 16.sp, FontWeight.SemiBold))
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .clickable(onClick = onDismiss)
                .semantics { contentDescription = "Dismiss KM reading card" },
            contentAlignment = Alignment.Center,
        ) {
            BasicText("\u2715", style = TextStyle(Blue, 18.sp, FontWeight.Bold))
        }
    }
}
