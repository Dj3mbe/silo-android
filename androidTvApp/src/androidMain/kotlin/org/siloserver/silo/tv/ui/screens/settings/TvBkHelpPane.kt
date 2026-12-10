package org.siloserver.silo.tv.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import org.siloserver.silo.common.network.clientVersionLabel
import org.siloserver.silo.common.ui.BkConfig
import org.siloserver.silo.tv.BuildConfig
import org.siloserver.silo.tv.R
import org.siloserver.silo.tv.ui.screens.auth.QrCodePanel
import org.siloserver.silo.tv.ui.theme.FocusAccent

/**
 * BK Settings › Help: the support link as a QR code for a phone, beside the
 * details a support request needs. The code is the pane's one focus stop, so
 * Right from the rail lands here and Back returns to the rail.
 */
@Composable
internal fun TvBkHelpPane(firstFocusRequester: FocusRequester) {
    val config by BkConfig.config.collectAsState()
    var codeFocused by remember { mutableStateOf(false) }
    val device = remember {
        val model = Build.MODEL.orEmpty()
        val maker = Build.MANUFACTURER.orEmpty()
        if (model.startsWith(maker, ignoreCase = true)) model else "$maker $model".trim()
    }
    SettingsGroup(title = stringResource(R.string.bk_help_group)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(start = 12.dp, top = 4.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .focusRequester(firstFocusRequester)
                        .onFocusChanged { codeFocused = it.isFocused }
                        .focusable()
                        .background(Color.White, shape)
                        .border(if (codeFocused) 3.dp else 0.dp, FocusAccent, shape)
                        .padding(6.dp),
                ) {
                    QrCodePanel(
                        content = config.supportUrl,
                        size = 168.dp,
                        description = stringResource(R.string.bk_help_scan),
                    )
                }
                Text(
                    text = config.supportUrl.removePrefix("https://"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 380.dp),
            ) {
                Text(
                    text = stringResource(R.string.bk_help_heading),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.bk_help_scan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SettingsInfoRow(
                    label = stringResource(R.string.bk_help_app_version),
                    value = clientVersionLabel(BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER),
                )
                SettingsInfoRow(label = stringResource(R.string.bk_help_device), value = device)
                SettingsInfoRow(label = stringResource(R.string.bk_help_android), value = Build.VERSION.RELEASE.orEmpty())
            }
        }
    }
}
