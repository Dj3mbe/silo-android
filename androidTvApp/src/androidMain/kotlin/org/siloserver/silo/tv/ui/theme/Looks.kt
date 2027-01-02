package org.siloserver.silo.tv.ui.theme

import android.content.Context

/**
 * A ready-made accent and selected colour that look good together. A null
 * [selected] makes the selected colour follow the accent.
 */
class TvThemeLook(
    val label: String,
    val accent: AccentPreset,
    val selected: AccentPreset? = null,
) {
    /** Whether the colours in use are exactly this look. */
    val isCurrent: Boolean
        get() = TvAccent.selectedId == accent.id &&
            TvSelected.selectedId == (selected?.id ?: TvSelected.MatchId)

    fun select() {
        TvAccent.select(accent)
        if (selected == null) TvSelected.matchAccent() else TvSelected.select(selected)
    }
}

/** The looks offered at the top of the Theme Colors panel. */
object TvThemeLooks {
    val all: List<TvThemeLook> = listOf(
        TvThemeLook("Gold & Grey", AccentPreset.Gold, AccentPreset.Graphite),
        TvThemeLook("Aurora", AccentPreset.FreshMint, AccentPreset.Purple),
        TvThemeLook("Neon", AccentPreset.Cyan, AccentPreset.HotPink),
        TvThemeLook("Volt", AccentPreset.Lime, AccentPreset.Purple),
        TvThemeLook("Galaxy", AccentPreset.Cyan, AccentPreset.Purple),
        TvThemeLook("Sunset", AccentPreset.Sunshine, AccentPreset.HotPink),
        TvThemeLook("Royal", AccentPreset.Gold, AccentPreset.Purple),
        TvThemeLook("Miami", AccentPreset.FreshMint, AccentPreset.HotPink),
        TvThemeLook("Lagoon", AccentPreset.Aqua, AccentPreset.ElectricBlue),
        TvThemeLook("Candy", AccentPreset.Bubblegum, AccentPreset.Purple),
        TvThemeLook("Ember", AccentPreset.Tangerine, AccentPreset.Cherry),
        TvThemeLook("Ice", AccentPreset.Cyan, AccentPreset.ElectricBlue),
        TvThemeLook("Flash", AccentPreset.Lemon, AccentPreset.ElectricBlue),
        TvThemeLook("Gold", AccentPreset.Gold),
        TvThemeLook("Fire", AccentPreset.FireRed),
        TvThemeLook("Ocean", AccentPreset.Ocean),
        TvThemeLook("Mint", AccentPreset.Mint),
        TvThemeLook("Violet", AccentPreset.Purple),

        // Holidays, in the order of the year.
        TvThemeLook("Valentine", AccentPreset.Bubblegum, AccentPreset.Cherry),
        TvThemeLook("Holi", AccentPreset.Lime, AccentPreset.HotPink),
        TvThemeLook("Lucky", AccentPreset.Sunshine, AccentPreset.Emerald),
        TvThemeLook("Easter", AccentPreset.Lemon, AccentPreset.Amethyst),
        TvThemeLook("Summer", AccentPreset.Sunshine, AccentPreset.Ocean),
        TvThemeLook("Halloween", AccentPreset.Tangerine, AccentPreset.Purple),
        TvThemeLook("Day of the Dead", AccentPreset.Tangerine, AccentPreset.HotPink),
        TvThemeLook("Diwali", AccentPreset.Sunshine, AccentPreset.Magenta),
        TvThemeLook("Xmas", AccentPreset.FreshMint, AccentPreset.FireRed),
    )

    private const val PrefsName = "tv_appearance"
    private const val KeyRoyalGiven = "royal_rainbow_given"

    /**
     * Moves every TV to the default look, Royal with Rainbow, once. What a viewer
     * picks afterwards stays. Call before the theme's saved choices are read.
     */
    fun giveDefaultOnce(context: Context) {
        val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KeyRoyalGiven, false)) return
        prefs.edit()
            .remove("accent_id")
            .remove("selected_id")
            .remove("rainbow")
            .putBoolean(KeyRoyalGiven, true)
            .apply()
    }
}
