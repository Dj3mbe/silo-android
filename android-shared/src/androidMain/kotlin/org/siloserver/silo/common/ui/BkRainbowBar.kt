package org.siloserver.silo.common.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * The watched part of a progress bar as a rainbow, on cards and in the player.
 * A choice in the TV app's Theme Colors; the phone app never loads it, so it
 * stays off there.
 */
object BkRainbowBar {
    private const val PrefsName = "tv_appearance"
    private const val KeyEnabled = "rainbow_progress_bar"

    private val Colors = listOf(
        Color(0xFFFF3B30),
        Color(0xFFFF9500),
        Color(0xFFFFD60A),
        Color(0xFF30D158),
        Color(0xFF0A84FF),
        Color(0xFFAF52DE),
    )

    private var prefs: SharedPreferences? = null

    var enabled by mutableStateOf(false)
        private set

    /** Loads the saved choice. Call once from [android.app.Application.onCreate]. */
    fun init(context: Context) {
        val stored = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
        prefs = stored
        enabled = stored.getBoolean(KeyEnabled, false)
    }

    fun toggle() {
        enabled = !enabled
        prefs?.edit()?.putBoolean(KeyEnabled, enabled)?.apply()
    }

    /** All of the rainbow over the first [width] pixels, or null while it is off. */
    fun brush(width: Float): Brush? =
        if (enabled && width > 0f) Brush.horizontalGradient(Colors, startX = 0f, endX = width) else null
}
