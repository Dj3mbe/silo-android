package org.siloserver.silo.common.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import org.siloserver.silo.common.ui.settings.TheatreGlassColors

/** The TV app's focus highlight: smoked glass, lit from above, in the theme's outline. */
object BkFocusGlass {
    val Fill = TheatreGlassColors.TvRowFocused
    val Content = TheatreGlassColors.TvRowFocusedContent
    val Ring = 2.5.dp

    val Light = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.42f),
        0.12f to Color.White.copy(alpha = 0.22f),
        0.45f to Color.Transparent,
        1f to Color.Black.copy(alpha = 0.28f),
    )

    /** What outlines the control with focus. The TV app sets it to its theme's. */
    var outline: () -> Brush = { SolidColor(Color.White) }
}

/** The whole highlight, for a control that draws its own background. */
fun Modifier.bkFocusGlass(shape: Shape): Modifier = this
    .background(BkFocusGlass.Fill, shape)
    .background(BkFocusGlass.Light, shape)
    .border(BkFocusGlass.Ring, BkFocusGlass.outline(), shape)
