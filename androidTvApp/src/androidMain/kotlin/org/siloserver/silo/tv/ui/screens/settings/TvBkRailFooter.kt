package org.siloserver.silo.tv.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import org.siloserver.silo.tv.R
import org.siloserver.silo.tv.ui.theme.FocusAccent

/** BK: the Settings rail footer, the crown and the BingeKings name in the accent colour. */
@Composable
internal fun TvBkRailFooter(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.silo_mark),
            contentDescription = null,
            modifier = Modifier.size(width = 19.dp, height = 16.dp),
        )
        Text(
            text = "BingeKings", // i18n-ignore
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, lineHeight = 18.sp),
            fontWeight = FontWeight.SemiBold,
            color = FocusAccent,
        )
    }
}

/**
 * BK: the Settings menu icon colour, the theme accent. A dark accent (Navy,
 * Deep Sea) is lifted halfway to white so the icon stays visible on black.
 */
internal fun bkMenuIconTint(): Color {
    val accent = FocusAccent
    return if (accent.luminance() < 0.12f) lerp(accent, Color.White, 0.5f) else accent
}
