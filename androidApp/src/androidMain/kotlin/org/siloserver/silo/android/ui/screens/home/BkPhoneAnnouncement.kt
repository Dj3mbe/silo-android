package org.siloserver.silo.android.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.siloserver.silo.android.R
import org.siloserver.silo.android.ui.components.TopBarEdgeMargin
import org.siloserver.silo.android.ui.theme.SiloOnSurface
import org.siloserver.silo.common.ui.BkConfig

private val TreeTint = Color(0xFF12B886)
private val GiftTint = Color(0xFFE5484D)
private val MaintenanceTint = Color(0xFFFAC775)

/**
 * BK: the Home announcement from [BkConfig] while it is showing, else null. It
 * clears itself after the announcement's seconds, so Home only holds a list item
 * for it while there is something to show.
 */
@Composable
internal fun rememberBkAnnouncement(): MutableState<BkConfig.Announcement?> {
    val context = LocalContext.current
    val config by BkConfig.config.collectAsState()
    val showing = remember { mutableStateOf<BkConfig.Announcement?>(null) }
    LaunchedEffect(config) {
        val announcement = BkConfig.announcementToShow(context) ?: return@LaunchedEffect
        BkConfig.markShown(context, announcement)
        showing.value = announcement
        delay(announcement.seconds * 1_000L)
        showing.value = null
    }
    return showing
}

@Composable
internal fun BkPhoneAnnouncement(
    announcement: BkConfig.Announcement,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .padding(horizontal = TopBarEdgeMargin)
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.08f), shape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .padding(start = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        announcement.icon.vector?.let {
            val tint = when (announcement.icon) {
                BkConfig.Icon.Tree -> TreeTint
                BkConfig.Icon.Gift -> GiftTint
                BkConfig.Icon.Maintenance -> MaintenanceTint
                else -> SiloOnSurface
            }
            Icon(imageVector = it, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(
            text = announcement.text,
            style = MaterialTheme.typography.bodyMedium,
            color = SiloOnSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.bk_announcement_close),
                tint = SiloOnSurface,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
