package com.solis.launcher.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.solis.launcher.ui.HomeEntry
import com.solis.launcher.ui.theme.SolisColors
import com.solis.launcher.ui.theme.TextAction

/** Long-press menu for a line on the home screen: reorder it or take it off home. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeEntryActionsSheet(
    entry: HomeEntry,
    index: Int,
    count: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onAppOptions: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RectangleShape,
        containerColor = SolisColors.Black,
        contentColor = SolisColors.White,
        scrimColor = SolisColors.Black.copy(alpha = 0.7f),
        dragHandle = null,
    ) {
        HorizontalDivider(color = SolisColors.Accent, thickness = 1.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            Text("${entry.label} · on home", style = MaterialTheme.typography.labelMedium, color = SolisColors.Accent)
            Spacer(Modifier.height(8.dp))
            if (index > 0) TextAction("move up", onMoveUp)
            if (index in 0 until count - 1) TextAction("move down", onMoveDown)
            TextAction("remove from home", onRemove)
            onAppOptions?.let { TextAction("more app options", it) }
        }
    }
}
