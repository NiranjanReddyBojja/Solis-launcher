package com.solis.launcher.domain

/**
 * The short list of things on the home screen, in the user's order. Pure Kotlin so the rules
 * are unit tested. Each entry is an id:
 *  - "e:PHONE" for one of the built-in essentials (phone, messages, notes, calendar, camera),
 *  - "a:package/activity" for an app the user added from the app list.
 */
object HomeLayout {

    /** Small on purpose: home is for the few things you actually need. */
    const val MAX_ITEMS = 7

    private const val ESSENTIAL_PREFIX = "e:"
    private const val APP_PREFIX = "a:"
    private const val SEPARATOR = '\u001F'

    val ESSENTIAL_NAMES = listOf("PHONE", "MESSAGES", "NOTES", "CALENDAR", "CAMERA")

    val DEFAULT: List<String> = ESSENTIAL_NAMES.map(::essentialId)

    fun essentialId(name: String): String = ESSENTIAL_PREFIX + name

    fun appId(app: AppEntry): String = APP_PREFIX + app.key

    fun isEssential(id: String): Boolean = id.startsWith(ESSENTIAL_PREFIX)

    /** The essential's enum name, or null when [id] is an app. */
    fun essentialName(id: String): String? =
        id.takeIf { isEssential(it) }?.removePrefix(ESSENTIAL_PREFIX)?.takeIf { it in ESSENTIAL_NAMES }

    /** The app's "package/activity" key, or null when [id] is an essential. */
    fun appKey(id: String): String? =
        id.takeIf { it.startsWith(APP_PREFIX) }?.removePrefix(APP_PREFIX)?.takeIf { it.contains('/') }

    fun isFull(ids: List<String>): Boolean = ids.size >= MAX_ITEMS

    /** Adds [id] at the end; no-op when already there or the home is full. */
    fun add(ids: List<String>, id: String): List<String> =
        if (id in ids || isFull(ids)) ids else ids + id

    fun remove(ids: List<String>, id: String): List<String> = ids - id

    /** Moves [id] by [delta] places, clamped to the list. */
    fun move(ids: List<String>, id: String, delta: Int): List<String> {
        val from = ids.indexOf(id)
        if (from < 0) return ids
        val to = (from + delta).coerceIn(0, ids.lastIndex)
        if (to == from) return ids
        return ids.toMutableList().apply { add(to, removeAt(from)) }
    }

    /** Drops every app entry that belongs to [packageName] (it was uninstalled). */
    fun forgetPackage(ids: List<String>, packageName: String): List<String> =
        ids.filterNot { appKey(it)?.substringBefore('/') == packageName }

    fun encode(ids: List<String>): String = ids.joinToString(SEPARATOR.toString())

    /** Null (never saved) means the defaults; an empty string means the user removed everything. */
    fun decode(raw: String?): List<String> = when (raw) {
        null -> DEFAULT
        "" -> emptyList()
        else -> raw.split(SEPARATOR)
            .filter { essentialName(it) != null || appKey(it) != null }
            .distinct()
            .take(MAX_ITEMS)
    }
}
