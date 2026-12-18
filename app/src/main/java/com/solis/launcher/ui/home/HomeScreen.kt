package com.solis.launcher.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.solis.launcher.domain.AwayTime
import com.solis.launcher.domain.FocusSession
import com.solis.launcher.system.Essential
import com.solis.launcher.ui.HomeEntry
import com.solis.launcher.ui.LauncherAction
import com.solis.launcher.ui.LauncherUiState
import com.solis.launcher.ui.theme.SolisColors
import com.solis.launcher.ui.theme.SolisOutlinedButton
import com.solis.launcher.ui.theme.TextAction
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Distance a vertical drag must travel before it counts as a swipe. */
private val SWIPE_THRESHOLD = 72.dp

/**
 * The root screen, kept quiet on purpose: the time, an optional one-line status, one quote and
 * the short list of things the user chose to keep on home. Swipe up for every app, swipe down for
 * the shade, long-press empty space for settings, double-tap to lock (when turned on).
 */
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onAction: (LauncherAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thresholdPx = with(LocalDensity.current) { SWIPE_THRESHOLD.toPx() }
    val currentOnAction by rememberUpdatedState(onAction)
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(thresholdPx) {
                var total = 0f
                detectVerticalDragGestures(
                    onDragStart = { total = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        total += dragAmount
                        change.consume()
                    },
                    onDragEnd = {
                        when {
                            total < -thresholdPx -> currentOnAction(LauncherAction.OpenDrawer)
                            total > thresholdPx -> currentOnAction(LauncherAction.SwipeDown)
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { currentOnAction(LauncherAction.DoubleTapHome) },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnAction(LauncherAction.OpenSettings)
                    },
                )
            }
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(state, onAction)

            if (state.showLauncherSetup) {
                Spacer(Modifier.height(24.dp))
                LauncherSetupCard(onAction)
            }

            // The quote takes whatever room is left and gives it up first on small screens.
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.prefs.showQuote && state.quote.isNotBlank()) {
                    QuoteBlock(quote = state.quote, onTap = { onAction(LauncherAction.NextQuote) })
                }
            }

            HomeList(state.homeEntries, onAction)

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                SmallLink("~ moment") { onAction(LauncherAction.OpenMoment) }
                Spacer(Modifier.weight(1f))
                SmallLink("⚡ pause") { onAction(LauncherAction.OpenImpulseInterceptor) }
                Spacer(Modifier.weight(1f))
                SmallLink("◷ away") { onAction(LauncherAction.OpenAway) }
            }
            if (!state.prefs.swipeHintSeen) {
                Text(
                    text = "swipe up for all apps · hold empty space for settings",
                    style = MaterialTheme.typography.labelSmall,
                    color = SolisColors.Accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SmallLink(text: String, onClick: () -> Unit) {
    TextAction(
        text = text,
        onClick = onClick,
        color = SolisColors.Accent,
        style = MaterialTheme.typography.labelLarge,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopBar(state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    val context = LocalContext.current
    val is24h = DateFormat.is24HourFormat(context)
    val timeFormatter = remember(is24h) {
        DateTimeFormatter.ofPattern(if (is24h) "HH:mm" else "h:mm", Locale.getDefault())
    }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()) }
    val noRipple = remember { MutableInteractionSource() }

    Column {
        // Tap: alarms. Long-press: settings.
        Text(
            text = state.now.format(timeFormatter),
            style = MaterialTheme.typography.displayLarge,
            color = SolisColors.White,
            modifier = Modifier.combinedClickable(
                interactionSource = noRipple,
                indication = null,
                onClickLabel = "open alarms",
                onLongClickLabel = "open settings",
                onClick = { onAction(LauncherAction.LaunchEssential(Essential.ALARM)) },
                onLongClick = { onAction(LauncherAction.OpenSettings) },
            ),
        )
        Text(
            text = state.now.format(dateFormatter).lowercase(),
            style = MaterialTheme.typography.titleSmall,
            color = SolisColors.White,
            modifier = Modifier.combinedClickable(
                interactionSource = noRipple,
                indication = null,
                onClickLabel = "open calendar",
                onClick = { onAction(LauncherAction.LaunchEssential(Essential.CALENDAR)) },
            ),
        )
        if (state.focusActive) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "focusing · ${FocusSession.format(state.focusRemainingSeconds)} left",
                style = MaterialTheme.typography.labelMedium,
                color = SolisColors.White,
            )
        }
        if (state.prefs.showStats) {
            Spacer(Modifier.height(if (state.focusActive) 2.dp else 8.dp))
            StatusLine(state, onAction)
        }
    }
}

/** One quiet line: impulses dodged today and, when known, the shortest time-away streak. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StatusLine(state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    val noRipple = remember { MutableInteractionSource() }
    val n = state.prefs.dodgedToday
    val parts = buildList {
        add("$n dodged today")
        state.awayStats.firstOrNull()?.let { shortest ->
            add("${AwayTime.format(shortest.awayMillis)} off ${shortest.app.label.lowercase()}")
        }
    }
    Text(
        text = parts.joinToString(" · "),
        style = MaterialTheme.typography.labelMedium,
        color = SolisColors.Accent,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.combinedClickable(
            interactionSource = noRipple,
            indication = null,
            onClickLabel = "open time away",
            onClick = { onAction(LauncherAction.OpenAway) },
        ),
    )
}

@Composable
private fun LauncherSetupCard(onAction: (LauncherAction) -> Unit) {
    Column {
        Text(
            text = "solis is not your home app yet.\nmake it the first thing you see.",
            style = MaterialTheme.typography.bodyMedium,
            color = SolisColors.White,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SolisOutlinedButton(
                text = "[ set as default ]",
                onClick = { onAction(LauncherAction.RequestDefaultLauncher) },
            )
            Spacer(Modifier.weight(1f))
            TextAction(
                text = "not now",
                onClick = { onAction(LauncherAction.DismissLauncherSetup) },
                color = SolisColors.Accent,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuoteBlock(quote: String, onTap: () -> Unit) {
    val noRipple = remember { MutableInteractionSource() }
    Text(
        text = quote,
        style = MaterialTheme.typography.titleMedium,
        color = SolisColors.White,
        textAlign = TextAlign.Start,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = noRipple,
                indication = null,
                onClickLabel = "next quote",
                onClick = onTap,
            ),
    )
}

/** The user's short list. Tap opens; long-press moves or removes. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeList(entries: List<HomeEntry>, onAction: (LauncherAction) -> Unit) {
    val haptic = LocalHapticFeedback.current
    if (entries.isEmpty()) {
        Text(
            text = "home is empty. long-press an app in the list to add it here.",
            style = MaterialTheme.typography.bodySmall,
            color = SolisColors.Accent,
        )
        return
    }
    Column {
        entries.forEach { entry ->
            Text(
                text = entry.label,
                style = MaterialTheme.typography.titleLarge,
                color = SolisColors.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClickLabel = "open ${entry.label}",
                        onLongClickLabel = "edit home",
                        onClick = { onAction(LauncherAction.LaunchHomeEntry(entry)) },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAction(LauncherAction.LongPressHomeEntry(entry))
                        },
                    )
                    .padding(vertical = 9.dp),
            )
        }
    }
}
