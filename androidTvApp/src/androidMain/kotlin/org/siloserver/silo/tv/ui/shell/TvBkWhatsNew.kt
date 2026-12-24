package org.siloserver.silo.tv.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import org.siloserver.silo.common.ui.BkConfig
import org.siloserver.silo.tv.R
import org.siloserver.silo.tv.ui.components.TvDialog
import org.siloserver.silo.tv.ui.components.TvDialogAction
import org.siloserver.silo.tv.ui.components.TvDialogActionStyle
import org.siloserver.silo.tv.ui.screens.player.TvPlayerType
import org.siloserver.silo.tv.ui.theme.FocusAccent

/** BK: the release's notes from [BkConfig], once, on the first launch after an update. */
@Composable
internal fun TvBkWhatsNew() {
    val context = LocalContext.current
    val config by BkConfig.config.collectAsState()
    var closed by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }
    val whatsNew = remember(config) { BkConfig.whatsNewToShow(context) }
    if (closed || whatsNew == null) return

    val close = {
        BkConfig.markWhatsNewSeen(context, whatsNew)
        closed = true
    }
    val pages = whatsNew.pages
    val lastPage = page == pages.lastIndex
    TvDialog(
        title = stringResource(R.string.bk_whats_new_title),
        onDismissRequest = { if (page > 0) page-- else close() },
        actions = listOf(
            TvDialogAction(
                label = stringResource(if (lastPage) R.string.bk_whats_new_ok else R.string.bk_whats_new_next),
                onClick = { if (lastPage) close() else page++ },
                style = TvDialogActionStyle.Primary,
            ),
        ),
        message = if (pages.size == 1) {
            whatsNew.release
        } else {
            stringResource(R.string.bk_whats_new_page, whatsNew.release, page + 1, pages.size)
        },
        width = 560.dp,
    ) {
        pages[page].forEach { line ->
            Row {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, end = 12.dp)
                        .size(6.dp)
                        .background(FocusAccent, CircleShape),
                )
                Text(text = line, style = TvPlayerType.Body.copy(color = Color.White))
            }
        }
    }
}
