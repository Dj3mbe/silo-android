package org.siloserver.silo.tv.ui.components

import androidx.compose.ui.graphics.Color
import org.siloserver.silo.tv.ui.theme.FocusGlassContent
import org.siloserver.silo.tv.ui.theme.FocusGlassFill
import org.siloserver.silo.tv.ui.theme.OpenItemFill
import org.siloserver.silo.tv.ui.theme.SelectedContent
import org.siloserver.silo.tv.ui.theme.SelectedStroke
import org.siloserver.silo.tv.ui.theme.SiloOnSurface

internal data class TvSelectorRowVisualState(
    val container: Color,
    val content: Color,
    val border: Color,
)

internal fun tvSelectorRowVisualState(
    focused: Boolean,
    selected: Boolean,
    enabled: Boolean,
): TvSelectorRowVisualState = when {
    // Rows sit on the Skyline glass panel (tvSkylinePanelChrome), so idle and
    // disabled rows are transparent like the cascade's; only focus (smoked
    // glass) and the current selection (soft tint) paint a fill.
    !enabled -> TvSelectorRowVisualState(
        Color.Transparent,
        SiloOnSurface.copy(alpha = 0.38f),
        Color.Transparent,
    )
    focused -> TvSelectorRowVisualState(
        FocusGlassFill,
        FocusGlassContent,
        FocusGlassContent.copy(alpha = 0.22f),
    )
    selected -> TvSelectorRowVisualState(
        OpenItemFill,
        SelectedContent,
        SelectedStroke.copy(alpha = 0.55f),
    )
    else -> TvSelectorRowVisualState(Color.Transparent, SiloOnSurface, Color.Transparent)
}
