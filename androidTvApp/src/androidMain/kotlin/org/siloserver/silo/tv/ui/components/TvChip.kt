package org.siloserver.silo.tv.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import org.siloserver.silo.tv.ui.theme.FocusGlassContent
import org.siloserver.silo.tv.ui.theme.FocusGlassFill
import org.siloserver.silo.tv.ui.theme.FocusGlassRing
import org.siloserver.silo.tv.ui.theme.FocusOutline
import org.siloserver.silo.tv.ui.theme.OpenItemFill
import org.siloserver.silo.tv.ui.theme.SelectedContent
import org.siloserver.silo.tv.ui.theme.focusGlass
import org.siloserver.silo.tv.ui.theme.glassSheen
import org.siloserver.silo.tv.ui.theme.openItemMark

/**
 * Focusable filter chip. Resting state stays quiet, selection reads like an
 * open tab on the top bar, and focus is smoked glass.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    val shape = RoundedCornerShape(100.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isOpen = selected && !isFocused
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) OpenItemFill else Color.Transparent,
            contentColor = if (selected) SelectedContent else Color.White.copy(alpha = 0.82f),
            focusedContainerColor = FocusGlassFill,
            focusedContentColor = FocusGlassContent,
            pressedContainerColor = FocusGlassFill,
            pressedContentColor = FocusGlassContent,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (selected) 0.dp else 1.dp,
                    color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.12f),
                ),
                shape = shape,
            ),
            focusedBorder = Border(
                border = BorderStroke(FocusGlassRing, FocusOutline),
                shape = shape,
            ),
        ),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .focusGlass(shape, visible = isFocused)
                .glassSheen(shape, visible = isOpen)
                .openItemMark(visible = isOpen)
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = textStyle,
            )
        }
    }
}
