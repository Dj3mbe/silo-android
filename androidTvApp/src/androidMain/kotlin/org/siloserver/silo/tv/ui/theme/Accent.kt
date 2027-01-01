package org.siloserver.silo.tv.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * The colour of focus rings, selection outlines and loading indicators. The
 * same list is offered for the selected colour (see [TvSelected]).
 *
 * Read it through [FocusAccent] wherever a highlight is drawn. It is backed by
 * Compose state, so changing the accent recolours the open screen at once.
 */
enum class AccentPreset(
    val id: String,
    val label: String,
    val color: Color,
    /** An earlier colour: in the custom grid instead of the lists, where it shows only while it is in use. */
    val isClassic: Boolean = false,
) {
    Default("default", "White", SiloOnSurface),
    Lemon("lemon", "Lemon", Color(0xFFFFE83D)),
    Sunshine("sunshine", "Sunshine", Color(0xFFFFC21A)),
    Gold("gold", "Gold", Color(0xFFCA942B)),
    Tangerine("tangerine", "Tangerine", Color(0xFFFF8A1F)),
    Coral("coral", "Coral", Color(0xFFFF6A5C)),
    Cherry("cherry", "Cherry", Color(0xFFFF2E50)),
    FireRed("fire_red", "Fire Red", Color(0xFFFF0000)),
    HotPink("hot_pink", "Hot Pink", Color(0xFFFF2F92)),
    Bubblegum("bubblegum", "Bubblegum", Color(0xFFFF85D0)),
    Magenta("magenta", "Magenta", Color(0xFFEE40FF)),
    Amethyst("amethyst", "Amethyst", Color(0xFFAE66FF)),
    Purple("royal_purple", "Violet", Color(0xFF8A4FFF)),
    Indigo("indigo", "Indigo", Color(0xFF5B6CFF)),
    ElectricBlue("electric_blue", "Electric Blue", Color(0xFF2B84FF)),
    Ocean("ocean", "Ocean", Color(0xFF00A4DC)),
    Sky("sky", "Sky", Color(0xFF5CC8FF)),
    Cyan("cyan", "Cyan", Color(0xFF14E1FF)),
    Aqua("aqua", "Aqua", Color(0xFF14E0C4)),
    Mint("mint", "Mint", Color(0xFF12B886)),
    FreshMint("fresh_mint", "Fresh Mint", Color(0xFF4DF7B4)),
    Emerald("bright_emerald", "Emerald", Color(0xFF12D15E)),
    Lime("bright_lime", "Lime", Color(0xFFA6F23C)),

    Mustard("bright_gold", "Mustard", Color(0xFFBB9B00), isClassic = true),
    OldGold("old_gold", "Old Gold", Color(0xFFC9A227), isClassic = true),
    Amber("amber", "Amber", Color(0xFFD9820B), isClassic = true),
    Bronze("bronze", "Bronze", Color(0xFFB07A2E), isClassic = true),
    Orange("orange", "Orange", Color(0xFFF97A00), isClassic = true),
    Red("crimson", "Red", Color(0xFFEB4052), isClassic = true),
    Scarlet("scarlet", "Scarlet", Color(0xFFE50914), isClassic = true),
    Pink("pink", "Pink", Color(0xFFFF6FAE), isClassic = true),
    Orchid("orchid", "Orchid", Color(0xFFAA5CC3), isClassic = true),
    Cerulean("cerulean", "Cerulean", Color(0xFF02A9F7), isClassic = true),
    Azure("azure", "Azure", Color(0xFF00A8E1), isClassic = true),
    Blue("blue", "Blue", Color(0xFF3D8BFF), isClassic = true),
    Cobalt("cobalt", "Cobalt", Color(0xFF0064FF), isClassic = true),
    Denim("denim", "Denim", Color(0xFF3F68A8), isClassic = true),
    SteelBlue("steel_blue", "Steel Blue", Color(0xFF4682B4), isClassic = true),
    RoyalBlue("royal_blue", "Royal Blue", Color(0xFF113CCF), isClassic = true),
    Navy("navy", "Navy", Color(0xFF1F3A6E), isClassic = true),
    MidnightBlue("midnight_blue", "Midnight Blue", Color(0xFF1E2A5E), isClassic = true),
    PetrolBlue("petrol_blue", "Petrol Blue", Color(0xFF02577A), isClassic = true),
    DeepSea("deep_sea", "Deep Sea", Color(0xFF01303F), isClassic = true),
    Teal("teal", "Teal", Color(0xFF29B0A3), isClassic = true),
    Green("emerald", "Green", Color(0xFF2FB376), isClassic = true),
    Graphite("graphite", "Graphite", Color(0xFF6B6F76), isClassic = true),
    Slate("slate", "Slate", Color(0xFF5F6B7C), isClassic = true),
    Charcoal("charcoal", "Charcoal", Color(0xFF3C4048), isClassic = true),
    ;

    companion object {
        fun fromId(id: String?): AccentPreset? = entries.firstOrNull { it.id == id }

        /** The colours on offer, and the one in use when it is a classic. */
        fun offered(currentId: String): List<AccentPreset> = entries.filter { !it.isClassic || it.id == currentId }
    }
}

/**
 * The accent chosen on this TV. Device-local: it is stored in
 * [SharedPreferences] and read once at launch, so the first frame already
 * uses the saved colour.
 */
object TvAccent {
    val DefaultPreset = AccentPreset.Gold

    /** [selectedId] when the viewer chose their own colour. */
    const val CustomId = "custom"

    private const val PrefsName = "tv_appearance"
    private const val KeySelectedId = "accent_id"
    private const val KeyCustomColor = "accent_custom_argb"

    private var prefs: SharedPreferences? = null

    /** Id of the selected [AccentPreset], or [CustomId]. */
    var selectedId by mutableStateOf(DefaultPreset.id)
        private set

    /** The viewer's own colour; shown as the accent when [selectedId] is [CustomId]. */
    var customColor by mutableStateOf(AccentPreset.Purple.color)
        private set

    val color: Color
        get() = if (selectedId == CustomId) {
            customColor
        } else {
            AccentPreset.fromId(selectedId)?.color ?: DefaultPreset.color
        }

    /** Loads the saved choice. Call once from [android.app.Application.onCreate]. */
    fun init(context: Context) {
        val stored = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
        prefs = stored
        if (stored.contains(KeyCustomColor)) {
            customColor = Color(stored.getInt(KeyCustomColor, customColor.toArgb()))
        }
        val savedId = stored.getString(KeySelectedId, null)
        if (savedId != null && (savedId == CustomId || AccentPreset.fromId(savedId) != null)) {
            selectedId = savedId
        }
    }

    fun select(preset: AccentPreset) {
        selectedId = preset.id
        prefs?.edit()?.putString(KeySelectedId, preset.id)?.apply()
    }

    fun selectCustom(color: Color) {
        customColor = color
        selectedId = CustomId
        prefs?.edit()
            ?.putString(KeySelectedId, CustomId)
            ?.putInt(KeyCustomColor, color.toArgb())
            ?.apply()
    }
}

/** The current accent, for focus rings and loading indicators. */
val FocusAccent: Color
    get() = TvAccent.color
