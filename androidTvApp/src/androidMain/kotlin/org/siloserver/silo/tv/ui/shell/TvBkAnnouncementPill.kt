package org.siloserver.silo.tv.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import org.siloserver.silo.common.ui.BkConfig
import org.siloserver.silo.tv.ui.theme.ChromePillFill
import org.siloserver.silo.tv.ui.theme.FocusAccent
import org.siloserver.silo.tv.ui.theme.SelectedFill
import org.siloserver.silo.tv.ui.theme.SiloOnSurface
import org.siloserver.silo.tv.ui.theme.TvSkyline
import org.siloserver.silo.tv.ui.theme.navRailLabel

private val MaintenanceTint = Color(0xFFFAC775)

/**
 * BK: the Home announcement from [BkConfig], a glass capsule styled like the
 * top-bar clock. Never focusable, so the bar and content keep their d-pad paths;
 * it fades in, stays for the announcement's seconds, then fades out.
 */
@Composable
internal fun TvBkAnnouncementPill(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val config by BkConfig.config.collectAsState()
    val announcement = remember(config) { BkConfig.announcementToShow(context) } ?: return
    var visible by remember(announcement) { mutableStateOf(false) }
    LaunchedEffect(announcement) {
        BkConfig.markShown(context, announcement)
        visible = true
        delay(announcement.seconds * 1_000L)
        visible = false
    }
    val (border, iconTint) = when (announcement.icon) {
        BkConfig.Icon.Tree -> FocusAccent to FocusAccent
        BkConfig.Icon.Gift -> FocusAccent to SelectedFill
        BkConfig.Icon.Maintenance -> Color.White.copy(alpha = 0.40f) to MaintenanceTint
        BkConfig.Icon.Info, BkConfig.Icon.None -> Color.White.copy(alpha = 0.40f) to SiloOnSurface
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(400)),
        exit = fadeOut(tween(600)),
    ) {
        val shape = RoundedCornerShape(percent = 50)
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .height(TvSkyline.tabPillHeight)
                .background(Color.Black.copy(alpha = 0.72f), shape)
                .background(ChromePillFill, shape)
                .border(1.dp, border, shape)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            announcement.icon.vector?.let {
                Icon(imageVector = it, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Text(
                text = announcement.text,
                style = navRailLabel,
                fontSize = TvSkyline.tabLabelSize,
                fontWeight = FontWeight.SemiBold,
                color = SiloOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
