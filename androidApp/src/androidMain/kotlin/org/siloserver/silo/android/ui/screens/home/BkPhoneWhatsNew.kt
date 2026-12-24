package org.siloserver.silo.android.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.siloserver.silo.android.R
import org.siloserver.silo.common.ui.BkConfig

/** BK: the release's notes from [BkConfig], once, on the first launch after an update. */
@Composable
internal fun BkPhoneWhatsNew() {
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
    AlertDialog(
        onDismissRequest = { if (page > 0) page-- else close() },
        title = { Text(stringResource(R.string.bk_whats_new_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (pages.size == 1) {
                        whatsNew.release
                    } else {
                        stringResource(R.string.bk_whats_new_page, whatsNew.release, page + 1, pages.size)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                pages[page].forEach { line ->
                    Text(text = stringResource(R.string.bk_whats_new_line, line))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (lastPage) close() else page++ }) {
                Text(stringResource(if (lastPage) R.string.bk_whats_new_ok else R.string.bk_whats_new_next))
            }
        },
    )
}
