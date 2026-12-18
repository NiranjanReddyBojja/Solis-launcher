package com.solis.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.solis.launcher.domain.CurfewConfig
import com.solis.launcher.domain.AwayTime
import com.solis.launcher.domain.HomeLayout
import com.solis.launcher.domain.LauncherPreferences
import com.solis.launcher.domain.Reflection
import com.solis.launcher.domain.SelfCare
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

/**
 * Single source of truth for everything Solis persists: settings, pinned/hidden apps, quotes,
 * the dodged-impulse metric, the current focus session, reflections and time-away bests.
 */
class DataStoreManager(
    context: Context,
    private val today: () -> LocalDate = { LocalDate.now() },
) {

    private val store: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.applicationContext.preferencesDataStoreFile(STORE_NAME) },
    )

    private object Keys {
        val DODGED_COUNT = intPreferencesKey("dodged_count")
        val DODGED_DATE = stringPreferencesKey("dodged_date")
        val DODGED_TOTAL = intPreferencesKey("dodged_total")
        val HIDDEN = stringSetPreferencesKey("hidden_packages")
        val DISTRACTIONS = stringSetPreferencesKey("distraction_packages")
        val LAUNCH_DELAY = intPreferencesKey("launch_delay_seconds")
        val CUSTOM_QUOTES = stringPreferencesKey("custom_quotes")
        val USE_CUSTOM_QUOTES = booleanPreferencesKey("use_custom_quotes")
        val QUOTE_INDEX = intPreferencesKey("quote_index")
        val QUOTE_ROTATED_AT = longPreferencesKey("quote_rotated_at")
        val CURFEW_ENABLED = booleanPreferencesKey("curfew_enabled")
        val CURFEW_START = intPreferencesKey("curfew_start")
        val CURFEW_END = intPreferencesKey("curfew_end")
        val LOCKSCREEN_SYNC = booleanPreferencesKey("lockscreen_quote_sync")
        val NOTES_PACKAGE = stringPreferencesKey("notes_package")
        val SETUP_DISMISSED = booleanPreferencesKey("launcher_setup_dismissed")
        val A11Y_DISCLOSURE = booleanPreferencesKey("a11y_disclosure_accepted")
        val FOCUS_UNTIL = longPreferencesKey("focus_until")
        val REFLECTIONS = stringPreferencesKey("reflections")
        val AWAY_BEST = stringPreferencesKey("away_best")
        val HOME_ITEMS = stringPreferencesKey("home_items")
        val SHOW_QUOTE = booleanPreferencesKey("show_quote")
        val SHOW_STATS = booleanPreferencesKey("show_stats")
        val DOUBLE_TAP_LOCK = booleanPreferencesKey("double_tap_lock")
        val KEYBOARD_ON_LIST = booleanPreferencesKey("keyboard_on_app_list")
        val SWIPE_HINT_SEEN = booleanPreferencesKey("swipe_hint_seen")
    }

    val preferences: Flow<LauncherPreferences> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map(::toModel)
        .distinctUntilChanged()

    private fun toModel(p: Preferences): LauncherPreferences {
        val isToday = p[Keys.DODGED_DATE] == today().toString()
        return LauncherPreferences(
            dodgedToday = if (isToday) p[Keys.DODGED_COUNT] ?: 0 else 0,
            dodgedCount = p[Keys.DODGED_COUNT] ?: 0,
            dodgedDate = p[Keys.DODGED_DATE],
            dodgedTotal = p[Keys.DODGED_TOTAL] ?: 0,
            hiddenPackages = p[Keys.HIDDEN] ?: emptySet(),
            distractionPackages = p[Keys.DISTRACTIONS] ?: emptySet(),
            launchDelaySeconds = (p[Keys.LAUNCH_DELAY] ?: LauncherPreferences.DEFAULT_LAUNCH_DELAY_SECONDS)
                .coerceIn(LauncherPreferences.MIN_LAUNCH_DELAY_SECONDS, LauncherPreferences.MAX_LAUNCH_DELAY_SECONDS),
            customQuotes = decodeQuotes(p[Keys.CUSTOM_QUOTES]),
            useCustomQuotes = p[Keys.USE_CUSTOM_QUOTES] ?: false,
            quoteIndex = p[Keys.QUOTE_INDEX] ?: 0,
            quoteRotatedAtMillis = p[Keys.QUOTE_ROTATED_AT] ?: 0L,
            curfew = CurfewConfig(
                enabled = p[Keys.CURFEW_ENABLED] ?: false,
                startMinutes = p[Keys.CURFEW_START] ?: CurfewConfig().startMinutes,
                endMinutes = p[Keys.CURFEW_END] ?: CurfewConfig().endMinutes,
            ),
            lockscreenQuoteSync = p[Keys.LOCKSCREEN_SYNC] ?: false,
            notesPackage = p[Keys.NOTES_PACKAGE],
            launcherSetupDismissed = p[Keys.SETUP_DISMISSED] ?: false,
            accessibilityDisclosureAccepted = p[Keys.A11Y_DISCLOSURE] ?: false,
            focusUntilMillis = p[Keys.FOCUS_UNTIL] ?: 0L,
            reflections = SelfCare.decode(p[Keys.REFLECTIONS]),
            awayBestMillis = AwayTime.decodeBest(p[Keys.AWAY_BEST]),
            homeItems = HomeLayout.decode(p[Keys.HOME_ITEMS]),
            showQuote = p[Keys.SHOW_QUOTE] ?: true,
            showStats = p[Keys.SHOW_STATS] ?: true,
            doubleTapToLock = p[Keys.DOUBLE_TAP_LOCK] ?: false,
            keyboardOnAppList = p[Keys.KEYBOARD_ON_LIST] ?: false,
            swipeHintSeen = p[Keys.SWIPE_HINT_SEEN] ?: false,
        )
    }

    // ---- Home --------------------------------------------------------------------------------

    /** Applies [change] to the saved home entries in one atomic edit. */
    suspend fun updateHomeItems(change: (List<String>) -> List<String>) = store.edit { p ->
        p[Keys.HOME_ITEMS] = HomeLayout.encode(change(HomeLayout.decode(p[Keys.HOME_ITEMS])))
    }

    suspend fun resetHomeItems() = store.edit { it.remove(Keys.HOME_ITEMS) }

    suspend fun setShowQuote(show: Boolean) = store.edit { it[Keys.SHOW_QUOTE] = show }

    suspend fun setShowStats(show: Boolean) = store.edit { it[Keys.SHOW_STATS] = show }

    suspend fun setDoubleTapToLock(enabled: Boolean) = store.edit { it[Keys.DOUBLE_TAP_LOCK] = enabled }

    suspend fun setKeyboardOnAppList(enabled: Boolean) = store.edit { it[Keys.KEYBOARD_ON_LIST] = enabled }

    suspend fun setSwipeHintSeen() = store.edit { it[Keys.SWIPE_HINT_SEEN] = true }

    // ---- Metrics ---------------------------------------------------------------------------

    /** Adds one to today's dodged impulses, resetting the counter when the day has rolled over. */
    suspend fun incrementDodgedImpulses() {
        store.edit { p ->
            val todayKey = today().toString()
            val current = if (p[Keys.DODGED_DATE] == todayKey) p[Keys.DODGED_COUNT] ?: 0 else 0
            p[Keys.DODGED_DATE] = todayKey
            p[Keys.DODGED_COUNT] = current + 1
            p[Keys.DODGED_TOTAL] = (p[Keys.DODGED_TOTAL] ?: 0) + 1
        }
    }

    // ---- Focus session ---------------------------------------------------------------------

    /** Pass 0 to end the session. */
    suspend fun setFocusUntil(untilMillis: Long) = store.edit { it[Keys.FOCUS_UNTIL] = untilMillis }

    // ---- Reflections and time away ----------------------------------------------------------

    suspend fun addReflection(entry: Reflection) = store.edit {
        it[Keys.REFLECTIONS] = SelfCare.encode(SelfCare.add(SelfCare.decode(it[Keys.REFLECTIONS]), entry))
    }

    suspend fun deleteReflection(atMillis: Long) = store.edit { p ->
        p[Keys.REFLECTIONS] = SelfCare.encode(SelfCare.decode(p[Keys.REFLECTIONS]).filterNot { it.atMillis == atMillis })
    }

    /** Raises the stored bests where the new values are longer; never lowers one. */
    suspend fun raiseAwayBest(candidates: Map<String, Long>) = store.edit { p ->
        val best = AwayTime.decodeBest(p[Keys.AWAY_BEST]).toMutableMap()
        candidates.forEach { (pkg, millis) -> if (millis > (best[pkg] ?: 0L)) best[pkg] = millis }
        p[Keys.AWAY_BEST] = AwayTime.encodeBest(best)
    }

    // ---- App vault and distraction flags ---------------------------------------------------

    suspend fun setHidden(packageName: String, hidden: Boolean) =
        store.edit { it.toggleInSet(Keys.HIDDEN, packageName, hidden) }

    suspend fun setDistraction(packageName: String, flagged: Boolean) =
        store.edit { it.toggleInSet(Keys.DISTRACTIONS, packageName, flagged) }

    suspend fun setLaunchDelay(seconds: Int) = store.edit {
        it[Keys.LAUNCH_DELAY] = seconds.coerceIn(
            LauncherPreferences.MIN_LAUNCH_DELAY_SECONDS,
            LauncherPreferences.MAX_LAUNCH_DELAY_SECONDS,
        )
    }

    /** Forgets vault/flag/notes/time-away entries for a package that was uninstalled. */
    suspend fun forgetPackage(packageName: String) = store.edit { p ->
        p[Keys.HIDDEN]?.let { p[Keys.HIDDEN] = it - packageName }
        p[Keys.DISTRACTIONS]?.let { p[Keys.DISTRACTIONS] = it - packageName }
        if (p[Keys.NOTES_PACKAGE] == packageName) p.remove(Keys.NOTES_PACKAGE)
        p[Keys.AWAY_BEST]?.let { p[Keys.AWAY_BEST] = AwayTime.encodeBest(AwayTime.decodeBest(it) - packageName) }
        p[Keys.HOME_ITEMS]?.let { p[Keys.HOME_ITEMS] = HomeLayout.encode(HomeLayout.forgetPackage(HomeLayout.decode(it), packageName)) }
    }

    // ---- Quotes ----------------------------------------------------------------------------

    suspend fun setCustomQuotes(quotes: List<String>) =
        store.edit { it[Keys.CUSTOM_QUOTES] = encodeQuotes(quotes) }

    suspend fun setUseCustomQuotes(enabled: Boolean) = store.edit {
        it[Keys.USE_CUSTOM_QUOTES] = enabled
        it[Keys.QUOTE_INDEX] = 0
    }

    suspend fun setQuotePosition(index: Int, rotatedAtMillis: Long) = store.edit {
        it[Keys.QUOTE_INDEX] = index
        it[Keys.QUOTE_ROTATED_AT] = rotatedAtMillis
    }

    suspend fun setLockscreenQuoteSync(enabled: Boolean) =
        store.edit { it[Keys.LOCKSCREEN_SYNC] = enabled }

    // ---- Curfew ----------------------------------------------------------------------------

    suspend fun setCurfew(config: CurfewConfig) = store.edit {
        it[Keys.CURFEW_ENABLED] = config.enabled
        it[Keys.CURFEW_START] = config.startMinutes.coerceIn(0, MINUTES_PER_DAY - 1)
        it[Keys.CURFEW_END] = config.endMinutes.coerceIn(0, MINUTES_PER_DAY - 1)
    }

    // ---- Misc ------------------------------------------------------------------------------

    suspend fun setNotesPackage(packageName: String?) = store.edit {
        if (packageName == null) {
            it.remove(Keys.NOTES_PACKAGE)
        } else {
            it[Keys.NOTES_PACKAGE] = packageName
        }
    }

    suspend fun setLauncherSetupDismissed(dismissed: Boolean) =
        store.edit { it[Keys.SETUP_DISMISSED] = dismissed }

    suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean) =
        store.edit { it[Keys.A11Y_DISCLOSURE] = accepted }

    private fun MutablePreferences.toggleInSet(
        key: Preferences.Key<Set<String>>,
        value: String,
        include: Boolean,
    ) {
        val current = this[key] ?: emptySet()
        this[key] = if (include) current + value else current - value
    }

    companion object {
        private const val STORE_NAME = "solis_prefs"
        private const val MINUTES_PER_DAY = 24 * 60

        /** ASCII unit separator: quotes may contain newlines and commas, never this. */
        private const val QUOTE_SEPARATOR = '\u001F'

        internal fun encodeQuotes(quotes: List<String>): String =
            quotes.map { it.replace(QUOTE_SEPARATOR, ' ').trim() }
                .filter { it.isNotEmpty() }
                .joinToString(QUOTE_SEPARATOR.toString())

        internal fun decodeQuotes(raw: String?): List<String> =
            raw?.split(QUOTE_SEPARATOR)?.filter { it.isNotBlank() } ?: emptyList()
    }
}
