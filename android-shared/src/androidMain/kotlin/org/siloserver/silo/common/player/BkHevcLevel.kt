package org.siloserver.silo.common.player

import android.content.Context

/**
 * BK: HEVC level override, like Plex's "ignore level". Files tagged above the
 * level a decoder advertises (6.2 on an NVIDIA Shield that reports 5.1) are
 * transcoded although the decoder plays most of them. With a level set, the
 * hardware HEVC decoders report every standard level up to it, so the server
 * direct plays those files. Device-wide; 0 = Auto, the decoder's own levels.
 * Adapted from edrock200/silo-android (AGPL-3.0).
 */
object BkHevcLevel {
    private const val PREFS = "bk_playback"
    private const val KEY = "hevc_level_override"

    /** Probe-normalized levels (level x 30): Auto, 5.0, 5.1, 5.2, 6.0, 6.1, 6.2. */
    val options = listOf(0, 150, 153, 156, 180, 183, 186)

    private val standardLevels = listOf(30, 60, 63, 90, 93, 120, 123, 150, 153, 156, 180, 183, 186)

    @Volatile
    var level = 0
        private set

    fun load(context: Context) {
        level = prefs(context).getInt(KEY, 0).takeIf { it in options } ?: 0
    }

    fun set(context: Context, value: Int) {
        if (value !in options) return
        level = value
        prefs(context).edit().putInt(KEY, value).apply()
    }

    /** "5.1" for 153; Auto has no number. */
    fun label(value: Int): String = "${value / 30}.${value % 30 / 3}"

    internal fun applyTo(result: MediaCodecCapabilitiesProbe.ProbeResult): MediaCodecCapabilitiesProbe.ProbeResult {
        val override = level
        if (override == 0) return result
        val forced = standardLevels.filter { it <= override }
        return result.copy(
            videoDecodeCapabilities = result.videoDecodeCapabilities.map { capability ->
                if (capability.codec == "hevc" && capability.hardware) {
                    capability.copy(levels = (capability.levels + forced).distinct().sorted())
                } else {
                    capability
                }
            },
        )
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
