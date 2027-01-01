package org.siloserver.silo.tv.ui.screens.settings

import androidx.compose.ui.graphics.Color
import org.siloserver.silo.tv.ui.theme.AccentPreset

/** A named entry in the custom colour grid. */
internal data class NamedColor(val name: String, val color: Color)

/**
 * The custom colour grid: two rows of bright hues, which suit the outlines, a
 * row of deep ones, which suit the fills, then BK's classic colours, white and
 * silver.
 */
internal object TvColorPalette {
    const val Columns = 12

    val colors: List<NamedColor> = listOf(
        NamedColor("Red", Color(0xFFFE052C)),
        NamedColor("Orange", Color(0xFFFE7801)),
        NamedColor("Amber", Color(0xFFFEA701)),
        NamedColor("Yellow", Color(0xFFFFDE11)),
        NamedColor("Lime", Color(0xFFC3FF04)),
        NamedColor("Green", Color(0xFF00FD49)),
        NamedColor("Mint", Color(0xFF0EFFB4)),
        NamedColor("Aqua", Color(0xFF1BFFEB)),
        NamedColor("Sky", Color(0xFF00C6FA)),
        NamedColor("Blue", Color(0xFF0083FC)),
        NamedColor("Violet", Color(0xFF8558FE)),
        NamedColor("Magenta", Color(0xFFF007FF)),
        NamedColor("Vermilion", Color(0xFFFD5204)),
        NamedColor("Tangerine", Color(0xFFFF9203)),
        NamedColor("Sunshine", Color(0xFFFCC100)),
        NamedColor("Citron", Color(0xFFEDF400)),
        NamedColor("Spring", Color(0xFF87FE00)),
        NamedColor("Emerald", Color(0xFF06FE8F)),
        NamedColor("Seafoam", Color(0xFF10FED2)),
        NamedColor("Cyan", Color(0xFF00EAFD)),
        NamedColor("Azure", Color(0xFF0EABFF)),
        NamedColor("Indigo", Color(0xFF5D6AFF)),
        NamedColor("Purple", Color(0xFFAD2BFF)),
        NamedColor("Rose", Color(0xFFFF038E)),
        NamedColor("Deep Red", Color(0xFFE40033)),
        NamedColor("Raspberry", Color(0xFFDF0160)),
        NamedColor("Deep Pink", Color(0xFFDA0081)),
        NamedColor("Fuchsia", Color(0xFFD000A7)),
        NamedColor("Orchid", Color(0xFFBF00D7)),
        NamedColor("Deep Purple", Color(0xFFAB01FC)),
        NamedColor("Grape", Color(0xFF913CFF)),
        NamedColor("Deep Violet", Color(0xFF7752FF)),
        NamedColor("Royal Blue", Color(0xFF5163FE)),
        NamedColor("Deep Blue", Color(0xFF0173F5)),
        NamedColor("Petrol", Color(0xFF0584B8)),
        NamedColor("Deep Green", Color(0xFF009342)),
    ) + AccentPreset.entries.filter { it.isClassic }.map { NamedColor("Classic ${it.label}", it.color) } + listOf(
        NamedColor("White", Color(0xFFFFFFFF)),
        NamedColor("Silver", Color(0xFFCDD2DB)),
    )

    val Rows: Int = (colors.size + Columns - 1) / Columns

    fun nameOf(color: Color): String? = colors.firstOrNull { it.color == color }?.name
}
