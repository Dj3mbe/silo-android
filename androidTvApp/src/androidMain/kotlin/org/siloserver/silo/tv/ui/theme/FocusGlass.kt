package org.siloserver.silo.tv.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import org.siloserver.silo.common.ui.settings.TheatreGlassColors

/** Smoked glass: the fill of the control that has focus. Pair it with [focusGlass] and [FocusOutline]. */
val FocusGlassFill = TheatreGlassColors.TvRowFocused

/** Text and icons on [FocusGlassFill]. */
val FocusGlassContent = TheatreGlassColors.TvRowFocusedContent

/** The [FocusOutline] around [FocusGlassFill]. */
val FocusGlassRing = 2.5.dp

private val FocusGlassLight = Brush.verticalGradient(
    0f to Color.White.copy(alpha = 0.42f),
    0.12f to Color.White.copy(alpha = 0.22f),
    0.45f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.28f),
)

/** Lights [FocusGlassFill] from above. */
fun Modifier.focusGlass(shape: Shape, visible: Boolean): Modifier =
    if (visible) background(FocusGlassLight, shape) else this

/** The fill of an open tab or season while focus is elsewhere, weaker than the focused one. */
val OpenItemFill: Color
    get() = SelectedFill.let { if (TvSelected.glass) it.copy(alpha = it.alpha * 0.72f) else it }

/** A short accent line along the bottom of an open tab or season. */
fun Modifier.openItemMark(visible: Boolean): Modifier = if (!visible) this else drawBehind {
    val line = Size(16.dp.toPx(), 2.dp.toPx())
    drawRoundRect(
        color = FocusAccent,
        topLeft = Offset((size.width - line.width) / 2f, size.height - line.height - 2.dp.toPx()),
        size = line,
        cornerRadius = CornerRadius(line.height / 2f),
    )
}
