package org.siloserver.silo.tv.ui.screens.player

// Adapted from edrock200/silo-android, AGPL-3.0.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.siloserver.silo.common.ui.withSubtitleBrightness
import org.siloserver.silo.model.settings.SubtitleAppearance
import org.siloserver.silo.model.settings.SubtitleBackgroundStylePreset
import org.siloserver.silo.model.settings.SubtitleFontSizePreset
import org.siloserver.silo.model.settings.pointSize
import org.siloserver.silo.playback.LiveSubtitleTrack

private const val LIVE_SUBTITLE_TICK_MS = 120L

/**
 * Fork: draws a running AI translation's streamed lines over the picture.
 *
 * The server sends translated cues playhead-first while the job runs, long
 * before the finished subtitle file exists. Media3's own subtitle view is
 * hidden meanwhile (the caller does that), so the viewer sees one set of lines;
 * once the finished track is loaded and selected, the caller drops this
 * overlay and Media3 takes over again. Lines follow the viewer's subtitle
 * appearance and brightness, so they look like the regular subtitles.
 *
 * @param positionSourceSeconds the playhead in source (file) seconds, the clock
 *   the server's cue times use.
 * @param bottomLiftPx extra lift so lines clear the transport controls.
 * @param brightnessPercent the player's effective subtitle brightness for this
 *   video's dynamic range.
 */
@Composable
internal fun TvLiveSubtitleOverlay(
    track: LiveSubtitleTrack,
    positionSourceSeconds: () -> Double,
    bottomLiftPx: Int,
    hidden: Boolean,
    appearance: SubtitleAppearance,
    brightnessPercent: Int,
) {
    val latestTrack by rememberUpdatedState(track)
    val latestPosition by rememberUpdatedState(positionSourceSeconds)
    var lines by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            val next = latestTrack.textAt(latestPosition())
            if (next != lines) lines = next
            delay(LIVE_SUBTITLE_TICK_MS)
        }
    }
    val look = remember(appearance, brightnessPercent) { LiveSubtitleLook.of(appearance, brightnessPercent) }
    if (hidden) return
    val text = when {
        lines.isNotEmpty() -> lines.joinToString("\n")
        // Nothing has arrived yet: say so instead of showing nothing.
        track.cues.isEmpty() -> "Translating subtitles…"
        else -> return
    }
    val liftDp = with(LocalDensity.current) { bottomLiftPx.toDp() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 48.dp, end = 48.dp, bottom = 40.dp + liftDp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = look.text,
                fontSize = 26.sp * look.scale,
                lineHeight = 34.sp * look.scale,
                fontFamily = look.fontFamily,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                shadow = look.shadow,
            ),
            modifier = Modifier
                .widthIn(max = 1100.dp)
                .then(look.box?.let { Modifier.background(it, RoundedCornerShape(6.dp)) } ?: Modifier)
                .padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}

/** The viewer's subtitle settings turned into colours and sizes, dimmed like the player's own cues. */
private class LiveSubtitleLook(
    val text: Color,
    val box: Color?,
    val shadow: Shadow?,
    val fontFamily: FontFamily,
    val scale: Float,
) {
    companion object {
        fun of(raw: SubtitleAppearance, brightnessPercent: Int): LiveSubtitleLook {
            val appearance = raw.sanitized()
            val background = hexColor(appearance.backgroundColor, Color.Black)
                .copy(alpha = appearance.backgroundOpacity / 100f)
                .withSubtitleBrightness(brightnessPercent)
            val outline = hexColor(appearance.textOutlineColor, Color.Black).withSubtitleBrightness(brightnessPercent)
            return LiveSubtitleLook(
                text = hexColor(appearance.fontColor, Color.White)
                    .copy(alpha = appearance.textOpacity / 100f)
                    .withSubtitleBrightness(brightnessPercent),
                box = background.takeIf { appearance.backgroundStyle == SubtitleBackgroundStylePreset.Box },
                shadow = when {
                    appearance.textOutline || appearance.backgroundStyle == SubtitleBackgroundStylePreset.Outline ->
                        Shadow(color = outline, offset = Offset.Zero, blurRadius = 4f)
                    appearance.backgroundStyle == SubtitleBackgroundStylePreset.Shadow ->
                        Shadow(color = background.copy(alpha = 1f), offset = Offset(2f, 2f), blurRadius = 6f)
                    else -> null
                },
                fontFamily = when (appearance.fontFamily) {
                    SubtitleAppearance.SERIF -> FontFamily.Serif
                    SubtitleAppearance.MONOSPACE -> FontFamily.Monospace
                    else -> FontFamily.SansSerif
                },
                scale = (appearance.fontSize.pointSize / SubtitleFontSizePreset.Large.pointSize).toFloat(),
            )
        }

        private fun hexColor(hex: String, fallback: Color): Color =
            runCatching { Color(android.graphics.Color.parseColor(if (hex.startsWith("#")) hex else "#$hex")) }
                .getOrDefault(fallback)
    }
}
