package org.siloserver.silo.tv.ui.theme

import android.util.LruCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.SweepGradientShader
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.siloserver.silo.common.ui.BkRainbow
import kotlin.math.floor

/** Where red is on a round rainbow, in turns clockwise from the right: the lower left. */
private const val RainbowStart = 0.375f

/** The colour at [turn] of a rainbow once around, in turns clockwise from the right. */
internal fun rainbowAt(turn: Float): Color {
    val colors = BkRainbow.Colors
    val place = (turn - RainbowStart).mod(1f) * colors.size
    val index = floor(place).toInt()
    return lerp(colors[index % colors.size], colors[(index + 1) % colors.size], place - index)
}

/** A rainbow once around what it outlines. Each size's shader is made once and kept. */
private object RainbowRing : ShaderBrush() {
    private const val Kept = 32

    /** A sweep starts at the right, which falls between two of the colours. */
    private val stops = listOf(0f) +
        List(BkRainbow.Colors.size) { (RainbowStart + it / BkRainbow.Colors.size.toFloat()).mod(1f) }.sorted() +
        1f
    private val colors = stops.map(::rainbowAt)
    private val shaders = LruCache<Size, Shader>(Kept)

    override fun createShader(size: Size): Shader =
        shaders.get(size) ?: SweepGradientShader(size.center, colors, stops).also { shaders.put(size, it) }
}

/** The accent's outline, around what has focus: [FocusAccent], or the rainbow while it is on. */
val FocusOutline: Brush
    get() = if (BkRainbow.on) RainbowRing else SolidColor(FocusAccent)

/** The outline of the top bar's open tab. */
val OpenTabOutline: Brush
    get() = if (BkRainbow.on) RainbowRing else SolidColor(ChromeSelectedBorder)

// The open tab is a rainbow too, so focus on the bar shows as a thicker one.
val OpenTabWidth: Dp get() = if (BkRainbow.on) 1.5.dp else 1.dp
val TopBarFocusWidth: Dp get() = if (BkRainbow.on) 3.dp else 2.dp
