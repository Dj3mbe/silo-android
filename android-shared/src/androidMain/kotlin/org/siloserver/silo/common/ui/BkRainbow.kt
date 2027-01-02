package org.siloserver.silo.common.ui

import android.content.Context
import android.content.SharedPreferences
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import kotlin.math.ceil

/**
 * The Rainbow switch in the TV app's Theme Colors. While it is [on], the accent's
 * outlines, loading spinners and progress bars are a rainbow; the accent itself
 * stays as it is. The phone app never loads it and keeps Silo's own colours.
 */
object BkRainbow {
    /** Whether viewers can turn it on. Off until the focus highlight suits a rainbow outline. */
    const val IsOffered = false

    val Colors = listOf(
        Color(0xFFFF3B30),
        Color(0xFFFF9500),
        Color(0xFFFFD60A),
        Color(0xFF30D158),
        Color(0xFF0A84FF),
        Color(0xFFAF52DE),
    )

    private const val PrefsName = "tv_appearance"
    private const val KeyOn = "rainbow"
    private const val BarsKept = 32

    private var prefs: SharedPreferences? = null
    private var accent: () -> Color? = { null }
    private val bars = LruCache<Int, Brush>(BarsKept)

    var on by mutableStateOf(false)
        private set

    /** Loads the saved choice. Call once from [android.app.Application.onCreate]. */
    fun init(context: Context, accent: () -> Color) {
        val stored = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
        prefs = stored
        this.accent = accent
        on = IsOffered && stored.getBoolean(KeyOn, false)
    }

    fun toggle() {
        on = !on
        prefs?.edit()?.putBoolean(KeyOn, on)?.apply()
    }

    /**
     * What fills the first [width] pixels of a progress bar, or null for Silo's
     * own colour. A rainbow is kept per whole pixel, so a playing bar reuses it.
     */
    fun bar(width: Float): Brush? = when {
        !on -> accent()?.let { SolidColor(it) }
        width > 0f -> {
            val pixels = ceil(width).toInt()
            bars.get(pixels) ?: Brush.horizontalGradient(Colors, startX = 0f, endX = pixels.toFloat())
                .also { bars.put(pixels, it) }
        }
        else -> null
    }
}
