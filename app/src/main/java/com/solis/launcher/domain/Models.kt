package com.solis.launcher.domain

/** A launchable activity, reduced to what a text-only launcher needs. */
data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
) {
    /** Stable key for Compose lists; one package can expose several launcher activities. */
    val key: String get() = "$packageName/$activityName"
}

/** Lockout window during which the focus drawer is closed. Minutes since midnight. */
data class CurfewConfig(
    val enabled: Boolean = false,
    val startMinutes: Int = 22 * 60,
    val endMinutes: Int = 7 * 60,
)

/** Everything persisted in DataStore, emitted as one snapshot. */
data class LauncherPreferences(
    val dodgedToday: Int = 0,
    /** Raw counter and its ISO date, so the UI can zero the metric at midnight without a write. */
    val dodgedCount: Int = 0,
    val dodgedDate: String? = null,
    val dodgedTotal: Int = 0,
    val hiddenPackages: Set<String> = emptySet(),
    val distractionPackages: Set<String> = emptySet(),
    val launchDelaySeconds: Int = DEFAULT_LAUNCH_DELAY_SECONDS,
    val customQuotes: List<String> = emptyList(),
    val useCustomQuotes: Boolean = false,
    val quoteIndex: Int = 0,
    val quoteRotatedAtMillis: Long = 0L,
    val curfew: CurfewConfig = CurfewConfig(),
    val lockscreenQuoteSync: Boolean = false,
    val notesPackage: String? = null,
    val launcherSetupDismissed: Boolean = false,
    val accessibilityDisclosureAccepted: Boolean = false,
    /** Wall-clock end of the current focus session, or 0 when none is running. */
    val focusUntilMillis: Long = 0L,
    /** Saved answers to the daily reflection prompt, newest first. */
    val reflections: List<Reflection> = emptyList(),
    /** Longest time away seen so far for each flagged app, by package name. */
    val awayBestMillis: Map<String, Long> = emptyMap(),
    /** Ordered home entries, see [HomeLayout]. */
    val homeItems: List<String> = HomeLayout.DEFAULT,
    val showQuote: Boolean = true,
    val showStats: Boolean = true,
    val doubleTapToLock: Boolean = false,
    val keyboardOnAppList: Boolean = false,
    /** True once the user has opened the app list by swiping, so the hint can go away. */
    val swipeHintSeen: Boolean = false,
) {
    companion object {
        const val MIN_LAUNCH_DELAY_SECONDS = 5
        const val MAX_LAUNCH_DELAY_SECONDS = 30
        const val DEFAULT_LAUNCH_DELAY_SECONDS = 10
    }
}
