package org.siloserver.silo.tv.ui.screens.player

import androidx.compose.ui.unit.dp

/**
 * Where BK's film and episode controls stand: the buttons at the foot of the
 * screen, with nothing of the rows under them until one opens. Everything else
 * follows from Silo's [TvPlayerMetrics], which channels still use as they are.
 */
internal object BkPlayerLayout {
    val ButtonsBottom = 28.dp

    /** How much lower the controls stand than Silo's. */
    private val Drop = TvPlayerMetrics.ButtonsBottom - ButtonsBottom

    val DockHeight = TvPlayerMetrics.DockHeight - Drop
    val MenuBottom = TvPlayerMetrics.MenuBottom - Drop
    val ShelfRise = TvPlayerMetrics.ShelfRise + Drop

    /** One row and nothing of the next, in the room Silo gives the rows. */
    val ShelfHeight = TvPlayerMetrics.RowHeight
    val ShelfBottom = TvPlayerMetrics.ShelfOpen - ShelfHeight

    /** Return to and the skip pills stand over the end of the timeline, clear of the menu buttons. */
    val CornerGap = 12.dp
    val CornerBottom = DockHeight + CornerGap
}
