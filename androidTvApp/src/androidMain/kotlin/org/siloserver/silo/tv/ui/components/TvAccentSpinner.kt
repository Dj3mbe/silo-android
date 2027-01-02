package org.siloserver.silo.tv.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import org.siloserver.silo.common.ui.BkRainbow
import org.siloserver.silo.tv.ui.theme.FocusAccent
import org.siloserver.silo.tv.ui.theme.rainbowAt
import kotlin.math.ceil
import kotlin.math.floor

/** A loading spinner in the accent, or a rainbow while that is on. */
@Composable
internal fun TvAccentSpinner(
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 4.dp,
    trackColor: Color = Color.Transparent,
) {
    if (BkRainbow.on) {
        RainbowSpinner(modifier, strokeWidth, trackColor)
    } else {
        CircularProgressIndicator(
            modifier = modifier,
            color = FocusAccent,
            strokeWidth = strokeWidth,
            trackColor = trackColor,
        )
    }
}

private const val CycleMillis = 6000
private const val ShortestArc = 0.1f
private const val LongestArc = 0.87f

/** How much of each quarter of a cycle its quick turn takes. */
private const val KickShare = 0.2f
private val Shrink = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** The pieces a whole turn is drawn in, and the shades they pick from. */
private const val Pieces = 36
private val Shades = List(Pieces * 2) { rainbowAt((it + 0.5f) / (Pieces * 2)) }

/**
 * Material's spinner in rainbow: three turns a cycle, the arc growing and
 * shrinking once. Drawn in short pieces of one colour each, because a gradient
 * redrawn every frame is too much for weak graphics chips. Only the drawing
 * follows the animation, never the composition.
 */
@Composable
private fun RainbowSpinner(modifier: Modifier, strokeWidth: Dp, trackColor: Color) {
    val cycle = rememberInfiniteTransition(label = "rainbowSpinner").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(CycleMillis, easing = LinearEasing)),
        label = "rainbowSpinnerCycle",
    )
    Spacer(
        modifier = modifier
            .progressSemantics()
            .size(40.dp)
            .drawWithCache {
                val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                val side = size.minDimension - stroke.width
                val corner = Offset((size.width - side) / 2f, (size.height - side) / 2f)
                val arcSize = Size(side, side)
                onDrawBehind {
                    if (side <= 0f) return@onDrawBehind
                    if (trackColor.alpha > 0f) drawCircle(trackColor, radius = side / 2f, style = stroke)
                    val progress = cycle.value
                    val start = arcStart(progress)
                    val sweep = arcSweep(progress)
                    val count = ceil(sweep * Pieces).toInt()
                    val piece = sweep / count
                    for (i in 0 until count) {
                        val from = start + i * piece
                        drawArc(
                            color = Shades[((from + piece / 2f).mod(1f) * Shades.size).toInt().coerceAtMost(Shades.lastIndex)],
                            startAngle = from.mod(1f) * 360f,
                            sweepAngle = piece * 360f,
                            useCenter = false,
                            topLeft = corner,
                            size = arcSize,
                            style = stroke,
                        )
                    }
                }
            },
    )
}

/** Where the arc starts, in turns: three steady ones, and a quick quarter at the start of each quarter. */
private fun arcStart(progress: Float): Float {
    val quarters = progress * 4f
    val done = floor(quarters)
    return progress * 3f + (done + ((quarters - done) / KickShare).coerceAtMost(1f)) / 4f
}

/** How long the arc is, in turns: it grows evenly, then eases back. */
private fun arcSweep(progress: Float): Float =
    if (progress < 0.5f) lerp(ShortestArc, LongestArc, progress * 2f)
    else lerp(LongestArc, ShortestArc, Shrink.transform(progress * 2f - 1f))
