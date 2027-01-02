package org.siloserver.silo.tv.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The start content padding of a row with [focusEdgeRoom]. */
val FocusEdgeRoom: Dp = 6.dp

/**
 * Widens a scrolling row past its start edge, so it doesn't trim the focus
 * outline of its first item. With [FocusEdgeRoom] as the row's start content
 * padding, its items stay where they were.
 */
fun Modifier.focusEdgeRoom(): Modifier = layout { measurable, constraints ->
    val room = FocusEdgeRoom.roundToPx()
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = constraints.minWidth + room,
            maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + room else Constraints.Infinity,
        ),
    )
    layout(placeable.width - room, placeable.height) { placeable.placeRelative(-room, 0) }
}
