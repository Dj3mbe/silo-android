package org.siloserver.silo.tv.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.siloserver.silo.common.player.BkHevcLevel
import org.siloserver.silo.tv.R

/** BK: the HEVC level override row in Playback, with its picker. Applies from the next playback. */
@Composable
internal fun TvBkHevcLevelRow() {
    val context = LocalContext.current
    var level by remember { mutableIntStateOf(BkHevcLevel.level) }
    var picking by remember { mutableStateOf(false) }
    val auto = stringResource(R.string.bk_hevc_level_auto)
    val title = stringResource(R.string.bk_hevc_level_title)
    SettingsValueRow(
        label = title,
        value = if (level == 0) auto else BkHevcLevel.label(level),
        onClick = { picking = true },
    )
    if (picking) {
        val autoDetail = stringResource(R.string.bk_hevc_level_auto_detail)
        TvSettingsPickerSheet(
            title = title,
            options = BkHevcLevel.options.map { value ->
                if (value == 0) {
                    PickerOption(value.toString(), auto, detail = autoDetail)
                } else {
                    PickerOption(value.toString(), BkHevcLevel.label(value))
                }
            },
            selectedId = level.toString(),
            onSelect = { id ->
                id.toIntOrNull()?.let { value ->
                    BkHevcLevel.set(context, value)
                    level = BkHevcLevel.level
                }
                picking = false
            },
            onDismiss = { picking = false },
        )
    }
}
