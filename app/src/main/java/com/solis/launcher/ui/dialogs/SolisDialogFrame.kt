package com.solis.launcher.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.solis.launcher.ui.theme.SolisColors

/**
 * Full-screen black panel drawn over the current screen: one thing at a time.
 *
 * It lives in the activity's own window rather than a platform dialog window, so system-bar and
 * keyboard insets are applied the same way as on every other screen (on Android 15+ a dialog
 * window is edge-to-edge and its buttons could end up under the navigation bar or keyboard).
 * Back is routed through the ViewModel, which dismisses the open dialog first, so [onDismiss]
 * is kept only to document who closes the panel.
 */
@Composable
fun SolisFullScreenDialog(
    @Suppress("UNUSED_PARAMETER") onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val noRipple = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SolisColors.Black)
            // Swallow touches so nothing underneath reacts while the panel is open.
            .clickable(interactionSource = noRipple, indication = null, onClick = {})
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        content = content,
    )
}
