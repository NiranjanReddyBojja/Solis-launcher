package com.solis.launcher.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.solis.launcher.domain.AppEntry
import com.solis.launcher.domain.AppSection
import com.solis.launcher.domain.AwayTime
import com.solis.launcher.domain.CurfewPolicy
import com.solis.launcher.domain.FocusSession
import com.solis.launcher.ui.LauncherAction
import com.solis.launcher.ui.LauncherUiState
import com.solis.launcher.ui.theme.SolisColors
import com.solis.launcher.ui.theme.SolisOutlinedButton
import com.solis.launcher.ui.theme.TextAction
import kotlinx.coroutines.launch

/** How far the user pulls down past the top of the list (or on the header) to close it. */
private val CLOSE_PULL = 96.dp

/**
 * The app list. No icons, no grid: every app by name, A to Z, under a letter heading. Type to
 * find an app, or slide a finger down the letters on the right. Pull down from the top to go
 * back home. Vault apps sit behind one tap at the end of the list.
 */
@Composable
fun FocusDrawer(
    state: LauncherUiState,
    onAction: (LauncherAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val closePx = with(LocalDensity.current) { CLOSE_PULL.toPx() }
    val currentOnAction by rememberUpdatedState(onAction)

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(start = 28.dp, end = 12.dp, top = 20.dp, bottom = 12.dp),
    ) {
        if (state.drawerLocked) {
            DrawerLockout(state, onAction)
            return@Column
        }

        // Header: a downward drag here also closes the list.
        Column(
            modifier = Modifier.pointerInput(closePx) {
                var total = 0f
                detectVerticalDragGestures(
                    onDragStart = { total = 0f },
                    onVerticalDrag = { change, dy ->
                        total += dy
                        change.consume()
                    },
                    onDragEnd = { if (total > closePx) currentOnAction(LauncherAction.HomePressed) },
                )
            },
        ) {
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(end = 16.dp)) {
                Text("apps", style = MaterialTheme.typography.headlineMedium, color = SolisColors.White)
                Spacer(Modifier.weight(1f))
                Text(
                    "${state.visibleAppCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SolisColors.Accent,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            SearchField(state, onAction)
            HorizontalDivider(color = SolisColors.Dim, thickness = 1.dp, modifier = Modifier.padding(end = 16.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.searching -> SearchResults(state, onAction, closePx)
                // Every phone has launchable apps, so an empty list means it is still being read
                // (for a few seconds right after a restart).
                state.allApps.isEmpty() -> EmptyMessage("loading apps…")
                state.appSections.isEmpty() && state.vaultApps.isEmpty() -> EmptyMessage("no apps.")
                else -> AlphabeticalList(state, onAction, closePx)
            }
        }

        HorizontalDivider(color = SolisColors.Dim, thickness = 1.dp, modifier = Modifier.padding(end = 16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 16.dp)) {
            TextAction(
                text = "× home",
                onClick = { onAction(LauncherAction.HomePressed) },
                color = SolisColors.Accent,
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.weight(1f))
            TextAction(
                text = "settings",
                onClick = { onAction(LauncherAction.OpenSettings) },
                color = SolisColors.Accent,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SearchField(state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    if (state.prefs.keyboardOnAppList) {
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 16.dp)) {
        BasicTextField(
            value = state.searchQuery,
            onValueChange = { onAction(LauncherAction.SetSearchQuery(it)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = SolisColors.White),
            cursorBrush = SolidColor(SolisColors.White),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(onGo = {
                keyboard?.hide()
                onAction(LauncherAction.LaunchFirstMatch)
            }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(vertical = 12.dp),
            decorationBox = { inner ->
                Box {
                    if (state.searchQuery.isEmpty()) {
                        Text("find an app…", style = MaterialTheme.typography.bodyLarge, color = SolisColors.Accent)
                    }
                    inner()
                }
            },
        )
        if (state.searchQuery.isNotEmpty()) {
            TextAction(
                text = "clear",
                onClick = { onAction(LauncherAction.SetSearchQuery("")) },
                color = SolisColors.Accent,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/**
 * Closes the list when the finger keeps travelling down while the list is already at its top.
 * Watches the raw pointer in the Initial pass and consumes nothing, so scrolling and taps work
 * exactly as before.
 */
@Composable
private fun Modifier.pullDownToClose(listState: LazyListState, closePx: Float, onClose: () -> Unit): Modifier {
    val currentOnClose by rememberUpdatedState(onClose)
    return pointerInput(listState, closePx) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var startY = down.position.y
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes
                    .firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                if (listState.canScrollBackward) {
                    // Not at the top yet: measure the pull from where the top was reached.
                    startY = change.position.y
                } else if (change.position.y - startY > closePx) {
                    currentOnClose()
                    break
                }
            }
        }
    }
}

@Composable
private fun SearchResults(state: LauncherUiState, onAction: (LauncherAction) -> Unit, closePx: Float) {
    val listState = rememberLazyListState()
    if (state.searchResults.isEmpty()) {
        EmptyMessage("nothing called \"${state.searchQuery.trim()}\".")
        return
    }
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 16.dp)
            .pullDownToClose(listState, closePx) { onAction(LauncherAction.HomePressed) },
    ) {
        item { Spacer(Modifier.height(8.dp)) }
        items(state.searchResults, key = { "find-${it.key}" }) { app -> AppRow(app, state, onAction) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun AlphabeticalList(state: LauncherUiState, onAction: (LauncherAction) -> Unit, closePx: Float) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val sections = state.appSections
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    // Index in the lazy list of each section's header: one header item plus its apps.
    val headerIndex = remember(sections) {
        var i = 0
        sections.associate { section -> section.letter to i.also { i += 1 + section.apps.size } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pullDownToClose(listState, closePx) { onAction(LauncherAction.HomePressed) },
            ) {
                sections.forEach { letterSection(it, state, onAction) }
                vault(state, onAction)
                item { Spacer(Modifier.height(24.dp)) }
            }
            if (sections.size > 1) {
                LetterIndex(
                    letters = sections.map { it.letter },
                    onActiveChange = { activeLetter = it },
                    onPick = { letter ->
                        headerIndex[letter]?.let { scope.launch { listState.scrollToItem(it) } }
                    },
                )
            }
        }
        // While scrubbing, the current letter is shown large so the thumb does not hide it.
        activeLetter?.let { letter ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(96.dp)
                    .background(SolisColors.Dim),
            ) {
                Text(letter.toString(), style = MaterialTheme.typography.displayMedium, color = SolisColors.White)
            }
        }
    }
}

private fun LazyListScope.letterSection(
    section: AppSection,
    state: LauncherUiState,
    onAction: (LauncherAction) -> Unit,
) {
    item(key = "letter-${section.letter}") {
        Text(
            text = section.letter.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = SolisColors.Accent,
            modifier = Modifier.padding(top = 20.dp, bottom = 2.dp),
        )
    }
    items(section.apps, key = { it.key }) { app -> AppRow(app, state, onAction) }
}

private fun LazyListScope.vault(state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    if (state.vaultApps.isEmpty()) return
    item(key = "vault") {
        Column(modifier = Modifier.padding(top = 28.dp)) {
            HorizontalDivider(color = SolisColors.Dim, thickness = 1.dp)
            TextAction(
                text = if (state.vaultOpen) "▾ vault (${state.vaultApps.size})" else "▸ vault (${state.vaultApps.size})",
                onClick = { onAction(LauncherAction.ToggleVault) },
                color = SolisColors.Accent,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    if (state.vaultOpen) {
        items(state.vaultApps, key = { "vault-${it.key}" }) { app -> AppRow(app, state, onAction) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(app: AppEntry, state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    val flagged = app.packageName in state.prefs.distractionPackages
    val haptic = LocalHapticFeedback.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClickLabel = "open ${app.label}",
                onLongClickLabel = "app options",
                onClick = { onAction(LauncherAction.LaunchApp(app)) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAction(LauncherAction.LongPressApp(app))
                },
            )
            .padding(vertical = 12.dp),
    ) {
        Text(
            text = app.label.lowercase(),
            style = MaterialTheme.typography.titleMedium,
            color = if (flagged) SolisColors.Accent else SolisColors.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (flagged) {
            val away = state.awayFrom(app.packageName)
            Text(
                text = if (away != null) "⧗ ${AwayTime.format(away)} away" else "⧗ delayed",
                style = MaterialTheme.typography.labelSmall,
                color = SolisColors.Accent,
                modifier = Modifier.padding(start = 12.dp, end = 8.dp),
            )
        }
    }
}

/**
 * A narrow column of letters. Tap one, or slide a finger along them, to jump the list; each new
 * letter gives a light tick.
 */
@Composable
private fun LetterIndex(
    letters: List<Char>,
    onActiveChange: (Char?) -> Unit,
    onPick: (Char) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val currentOnPick by rememberUpdatedState(onPick)
    val currentOnActive by rememberUpdatedState(onActiveChange)
    var heightPx by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .width(32.dp)
            .fillMaxHeight()
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters) {
                var last: Char? = null
                fun pick(y: Float) {
                    if (letters.isEmpty()) return
                    val i = ((y / heightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    val letter = letters[i]
                    if (letter != last) {
                        last = letter
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnActive(letter)
                        currentOnPick(letter)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    pick(down.position.y)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        change.consume()
                        pick(change.position.y)
                    }
                    last = null
                    currentOnActive(null)
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { letter ->
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = SolisColors.Accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun DrawerLockout(state: LauncherUiState, onAction: (LauncherAction) -> Unit) {
    // A focus session can outlast the curfew, so it wins when both apply.
    val (title, opens) = if (state.focusActive) {
        "focusing." to "in ${FocusSession.format(state.focusRemainingSeconds)}"
    } else {
        "curfew." to "at ${CurfewPolicy.format(state.prefs.curfew.endMinutes)}"
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(end = 16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = SolisColors.White)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "the app list opens again $opens.\n" +
                "your home apps and the rest of home still work.",
            style = MaterialTheme.typography.bodyMedium,
            color = SolisColors.Accent,
        )
        Spacer(Modifier.height(32.dp))
        SolisOutlinedButton(text = "[ back home ]", onClick = { onAction(LauncherAction.HomePressed) })
        Spacer(Modifier.height(12.dp))
        SolisOutlinedButton(
            text = "[ take a moment instead ]",
            onClick = { onAction(LauncherAction.OpenMoment) },
            emphasized = false,
        )
    }
}

@Composable
private fun EmptyMessage(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = SolisColors.Accent, textAlign = TextAlign.Center)
    }
}
