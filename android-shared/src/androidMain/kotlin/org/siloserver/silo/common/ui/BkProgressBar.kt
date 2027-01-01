package org.siloserver.silo.common.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/**
 * The watched part of a progress bar, on cards and in the player: a rainbow
 * unless the viewer turns it off in the TV app's Theme Colors, and then the
 * accent colour. The phone app never loads it and keeps Silo's own colour.
 */
object BkProgressBar {
    private const val PrefsName = "tv_appearance"
    private const val KeyRainbow = "rainbow_bar"

    private val Rainbow = listOf(
        Color(0xFFFF3B30),
        Color(0xFFFF9500),
        Color(0xFFFFD60A),
        Color(0xFF30D158),
        Color(0xFF0A84FF),
        Color(0xFFAF52DE),
    )

    private var prefs: SharedPreferences? = null
    private var accent: () -> Color? = { null }

    var rainbow by mutableStateOf(false)
        private set

    /** Loads the saved choice. Call once from [android.app.Application.onCreate]. */
    fun init(context: Context, accent: () -> Color) {
        val stored = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
        prefs = stored
        this.accent = accent
        rainbow = stored.getBoolean(KeyRainbow, true)
    }

    fun toggleRainbow() {
        rainbow = !rainbow
        prefs?.edit()?.putBoolean(KeyRainbow, rainbow)?.apply()
    }

    /** What fills the first [width] pixels, or null for Silo's own colour. */
    fun brush(width: Float): Brush? = when {
        !rainbow -> accent()?.let { SolidColor(it) }
        width > 0f -> Brush.horizontalGradient(Rainbow, startX = 0f, endX = width)
        else -> null
    }
}
