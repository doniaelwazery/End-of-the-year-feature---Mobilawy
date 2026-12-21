package com.mobilawy.wrapped.stories

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mobilawy.wrapped.QuizBuilder
import com.mobilawy.wrapped.QuizOption
import com.mobilawy.wrapped.R
import com.mobilawy.wrapped.StoryContext
import com.mobilawy.wrapped.WrappedStoryKind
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
import com.mobilawy.wrapped.design.keyframes
import com.mobilawy.wrapped.design.place
import com.mobilawy.wrapped.design.posed
import com.mobilawy.wrapped.design.rise
import com.mobilawy.wrapped.player.tappable

/** [time] is the story time of the tap; the answer animations start from it. */
private class Answer(val picked: QuizOption, val time: Float)

/**
 * 4 and 6 · Quizzes: "Guess your Super 95 fills" (green) and "Guess your oil changes count" (blue).
 * Just for fun: the answer is revealed and the story moves on. Nothing is won.
 */
@Composable
internal fun QuizStory(ctx: StoryContext, kind: WrappedStoryKind) {
    val f = ctx.format
    val clock = LocalStoryClock.current
    val isOil = kind == WrappedStoryKind.OilQuiz
    val options = remember(ctx.data, kind) {
        if (isOil) {
            QuizBuilder.options(ctx.data.oil?.changes ?: 0, ctx.data.oil?.quizOptions)
        } else {
            QuizBuilder.options(ctx.data.fuel?.fills ?: 0, ctx.data.fuel?.quizOptions)
        }
    }
    val question = when {
        isOil -> f.string(R.string.wrapped_quiz_oil_question)
        ctx.data.fuel?.grade.isNullOrEmpty() -> f.string(R.string.wrapped_quiz_fuel_questionNoGrade)
        else -> f.string(R.string.wrapped_quiz_fuel_question, ctx.data.fuel?.grade.orEmpty())
    }
    val background = if (isOil) cssLinear(180f, listOf(WColor.Electric, WColor.Violet)) else cssLinear(143f, listOf(WColor.Leaf, WColor.DeepLeaf))
    var answer by remember { mutableStateOf<Answer?>(null) }

    StoryCanvas(background) {
        ArtView(
            ArtData.QuizDrop,
            Modifier.place(274f, 93f, 64f, 90f).posed { time ->
                val p = time.progress(0.2f, 1f)
                Pose(
                    y = keyframes(p, WEasing.Spring, 0f to -60f, 0.6f to 6f, 1f to 0f),
                    scale = keyframes(p, WEasing.Spring, 0f to 0.6f, 0.6f to 1.05f, 1f to 1f),
                    opacity = keyframes(p, WEasing.Spring, 0f to 0f, 0.6f to 1f, 1f to 1f),
                )
            },
        )

        WText(question, 30f, color = Color.White, tracking = -0.02f, lineHeight = 38f, modifier = Modifier.at(37, 196).width(300.dp).rise(0.15f))
        Column(Modifier.at(37, 314), verticalArrangement = Arrangement.spacedBy(17.dp)) {
            options.forEachIndexed { index, option ->
                val number = f.number(option.value)
                OptionButton(
                    ctx = ctx,
                    label = if (isOil) f.plural(R.plurals.wrapped_quiz_oil_option, option.value, number) else number,
                    option = option,
                    answer = answer,
                    rightInk = if (isOil) WColor.Blue else WColor.DeepLeaf,
                    delay = 0.3f + 0.12f * index,
                    onPick = {
                        if (answer == null) {
                            answer = Answer(option, clock.seconds)
                            ctx.quizAnswered(option.isCorrect)
                        }
                    },
                )
            }
        }
    }
}

private val checkMark by lazy { artPath("M3 12.5 L9 18.5 L21 6") }
private val crossMark by lazy { artPath("M5 5 L19 19 M19 5 L5 19") }

@Composable
private fun OptionButton(ctx: StoryContext, label: String, option: QuizOption, answer: Answer?, rightInk: Color, delay: Float, onPick: () -> Unit) {
    val showsRight = answer != null && option.isCorrect
    val showsWrong = answer?.picked == option && !option.isCorrect
    val isFaded = answer != null && !showsRight && !showsWrong
    val spec = tween<Color>(250, easing = WEasing.Ease)
    val ink by animateColorAsState(if (showsRight) rightInk else Color.White.copy(alpha = if (isFaded) 0.45f else 1f), spec, label = "ink")
    val fill by animateColorAsState(if (showsRight) Color.White else if (showsWrong) WColor.Red else Color.White.copy(alpha = 0f), spec, label = "fill")
    val border by animateColorAsState(if (showsWrong) WColor.Red else Color.White.copy(alpha = if (isFaded) 0.35f else 1f), spec, label = "border")
    val description = when {
        showsRight -> ctx.format.string(R.string.wrapped_quiz_a11y_right, label)
        showsWrong -> ctx.format.string(R.string.wrapped_quiz_a11y_wrong, label)
        else -> label
    }
    val shape = RoundedCornerShape(29.dp)

    Row(
        Modifier
            .size(301.dp, 58.dp)
            .posed { time ->
                when {
                    answer != null && showsWrong -> {
                        val p = time.since(answer.time).progress(0f, 0.35f)
                        Pose(x = keyframes(p, WEasing.Ease, 0f to 0f, 0.25f to -8f, 0.75f to 8f, 1f to 0f))
                    }
                    showsRight -> Pose()
                    else -> Pose(shiftX = 1.1f * (1f - WEasing.Spring.at(time.progress(delay, 0.6f))))
                }
            }
            .tappable(onClick = onPick)
            .clip(shape)
            .background(fill)
            .border(2.dp, border, shape)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                selected = answer?.picked == option
            }
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WText(label, 20f, color = ink, tracking = -0.02f, softWrap = false)
        Spacer(Modifier.weight(1f))
        if (answer != null && (showsRight || showsWrong)) {
            Canvas(
                Modifier.size(22.dp).posed { time ->
                    val v = WEasing.Spring.at(time.since(answer.time).progress(0f, 0.35f))
                    Pose(scale = 0.4f + 0.6f * v, opacity = v)
                },
            ) {
                scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
                    drawPath(if (showsRight) checkMark else crossMark, ink, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}
