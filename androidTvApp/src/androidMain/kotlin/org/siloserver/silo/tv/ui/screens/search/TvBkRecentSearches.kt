package org.siloserver.silo.tv.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import org.siloserver.silo.tv.R
import org.siloserver.silo.tv.ui.components.TvFilterChip
import org.siloserver.silo.tv.ui.theme.FocusEdgeRoom
import org.siloserver.silo.tv.ui.theme.Spacing
import org.siloserver.silo.tv.ui.theme.focusEdgeRoom

/**
 * BK: the profile's recent searches under the filters while the field is empty:
 * Clear all, then the searches newest first. Focus enters on the newest search, so
 * Down then Select never clears by accident. UP from any chip goes to
 * [upFocusRequester]: the shell claims UP and would otherwise leave the screen.
 */
@Composable
internal fun TvBkRecentSearchesRow(
    queries: List<String>,
    firstItemFocusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    onSelect: (String) -> Unit,
    onClearAll: () -> Unit,
) {
    val chipModifier = Modifier.focusProperties { up = upFocusRequester }
    val chipPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp)
    val chipTextStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, lineHeight = 18.sp)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = stringResource(R.string.bk_recent_searches),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White.copy(alpha = 0.72f),
        )
        LazyRow(
            modifier = Modifier.focusEdgeRoom().focusRestorer(firstItemFocusRequester),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = FocusEdgeRoom, end = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item(key = "clear-all") {
                TvFilterChip(
                    text = stringResource(R.string.bk_recent_searches_clear),
                    selected = false,
                    onClick = onClearAll,
                    modifier = chipModifier,
                    contentPadding = chipPadding,
                    textStyle = chipTextStyle,
                )
            }
            itemsIndexed(queries, key = { _, query -> "q:$query" }) { index, query ->
                TvFilterChip(
                    text = query,
                    selected = false,
                    onClick = { onSelect(query) },
                    modifier = chipModifier.then(
                        if (index == 0) Modifier.focusRequester(firstItemFocusRequester) else Modifier,
                    ),
                    contentPadding = chipPadding,
                    textStyle = chipTextStyle,
                )
            }
        }
    }
}
