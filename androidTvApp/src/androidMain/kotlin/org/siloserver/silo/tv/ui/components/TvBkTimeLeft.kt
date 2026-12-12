package org.siloserver.silo.tv.ui.components

import org.siloserver.silo.model.section.SectionItem
import org.siloserver.silo.common.R as CommonR

/** BK: "23m left" in the Home header for something partway through. */
internal fun bkTimeLeftToken(item: SectionItem): TvHeroFactToken? {
    val position = item.positionSeconds?.takeIf { it > 0.0 } ?: return null
    val duration = item.durationSeconds?.takeIf { it > position } ?: return null
    val minutes = ((duration - position) / 60.0).toInt().coerceAtLeast(1)
    return TvHeroFactToken.ResToken(CommonR.string.shell_card_minutesLeft, listOf(minutes))
}
