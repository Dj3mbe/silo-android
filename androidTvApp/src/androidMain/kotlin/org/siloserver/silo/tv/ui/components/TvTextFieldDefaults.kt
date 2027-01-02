package org.siloserver.silo.tv.ui.components

import androidx.compose.foundation.border
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import org.siloserver.silo.common.ui.BkRainbow
import org.siloserver.silo.tv.ui.theme.FocusAccent
import org.siloserver.silo.tv.ui.theme.FocusGlassRing
import org.siloserver.silo.tv.ui.theme.FocusOutline

/**
 * Canonical control metrics for the TV auth/onboarding forms (server setup,
 * sign-in, sign-up, first-run setup). Every text field and primary action in
 * that flow sizes from here so the steps read as one surface.
 */
object TvAuthFormDefaults {
    val FieldHeight = 56.dp
    val PrimaryButtonHeight = 60.dp
}

@Composable
fun tvOutlinedTextFieldColors(
    focusedContainerColor: Color = Color.White.copy(alpha = 0.04f),
    unfocusedContainerColor: Color = Color.White.copy(alpha = 0.03f),
    focusedBorderColor: Color = FocusAccent,
    unfocusedBorderColor: Color = Color.White.copy(alpha = 0.22f),
): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    disabledTextColor = Color.White.copy(alpha = 0.56f),
    errorTextColor = Color.White,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color.White.copy(alpha = 0.78f),
    disabledLabelColor = Color.White.copy(alpha = 0.46f),
    errorLabelColor = MaterialTheme.colorScheme.error,
    focusedPlaceholderColor = Color.White.copy(alpha = 0.64f),
    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.56f),
    disabledPlaceholderColor = Color.White.copy(alpha = 0.38f),
    errorPlaceholderColor = Color.White.copy(alpha = 0.64f),
    cursorColor = Color.White,
    errorCursorColor = MaterialTheme.colorScheme.error,
    focusedBorderColor = focusedBorderColor,
    unfocusedBorderColor = unfocusedBorderColor,
    disabledBorderColor = Color.White.copy(alpha = 0.16f),
    errorBorderColor = MaterialTheme.colorScheme.error,
    focusedLeadingIconColor = Color.White.copy(alpha = 0.76f),
    unfocusedLeadingIconColor = Color.White.copy(alpha = 0.64f),
    disabledLeadingIconColor = Color.White.copy(alpha = 0.38f),
    errorLeadingIconColor = Color.White.copy(alpha = 0.76f),
    focusedTrailingIconColor = Color.White.copy(alpha = 0.76f),
    unfocusedTrailingIconColor = Color.White.copy(alpha = 0.64f),
    disabledTrailingIconColor = Color.White.copy(alpha = 0.38f),
    errorTrailingIconColor = Color.White.copy(alpha = 0.76f),
    focusedContainerColor = focusedContainerColor,
    unfocusedContainerColor = unfocusedContainerColor,
    disabledContainerColor = unfocusedContainerColor.copy(alpha = 0.55f),
    errorContainerColor = focusedContainerColor,
)

/**
 * The rainbow outline of a text field without a label. Material draws a field's
 * own outline in one colour only, so give the field none while the rainbow is on.
 */
internal fun Modifier.rainbowFieldOutline(shape: Shape): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    onFocusChanged { focused = it.hasFocus }
        .then(if (focused && BkRainbow.on) Modifier.border(FocusGlassRing, FocusOutline, shape) else Modifier)
}
