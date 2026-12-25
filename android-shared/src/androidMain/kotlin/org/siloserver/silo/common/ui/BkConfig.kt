package org.siloserver.silo.common.ui

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.outlined.Info
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/**
 * BK settings kept in `bk-config.json` on the repo's `bk-config` branch, so the
 * support link, Home announcements and What's new notes change without a new build.
 * Read once per launch; a slow or failed read leaves the defaults (built-in link,
 * no announcement, no notes).
 */
object BkConfig {
    const val DEFAULT_SUPPORT_URL = "https://discord.gg/SEZkGxyRDR"
    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/Dj3mbe/silo-android/bk-config/bk-config.json"
    private const val PREFS = "bk_config"
    private const val SEEN_KEY = "seen_announcements"
    private const val WHATS_NEW_KEY = "whats_new_seen"
    private const val WHATS_NEW_PAGE_LINES = 6
    private const val TIMEOUT_MS = 5_000

    enum class Icon(val vector: ImageVector?) {
        Tree(Icons.Filled.Park),
        Gift(Icons.Filled.CardGiftcard),
        Maintenance(Icons.Filled.Build),
        Info(Icons.Outlined.Info),
        None(null),
    }

    data class Announcement(
        val id: String,
        val text: String,
        val icon: Icon,
        val from: LocalDate,
        val to: LocalDate,
        val seconds: Int,
        val everyLaunch: Boolean,
    )

    /** What's new for [release], the GitHub release name ("BK Dec 10 v1"). */
    data class WhatsNew(val release: String, val lines: List<String>) {
        /** One page, or two even ones when the notes don't fit on one. */
        val pages: List<List<String>> =
            if (lines.size <= WHATS_NEW_PAGE_LINES) listOf(lines) else lines.chunked((lines.size + 1) / 2)
    }

    data class Config(
        val supportUrl: String = DEFAULT_SUPPORT_URL,
        val announcement: Announcement? = null,
        val whatsNew: Map<String, List<String>> = emptyMap(),
    )

    private val state = MutableStateFlow(Config())
    val config: StateFlow<Config> = state.asStateFlow()

    @Volatile private var started = false
    private val shownThisLaunch = mutableSetOf<String>()

    fun load() {
        if (started) return
        started = true
        Thread({ fetch()?.let { state.value = it } }, "bk-config").start()
    }

    /** The announcement to show now: within its dates, not yet shown this launch, and unseen if it shows once. */
    fun announcementToShow(context: Context): Announcement? {
        val announcement = state.value.announcement ?: return null
        val today = LocalDate.now()
        if (today.isBefore(announcement.from) || today.isAfter(announcement.to)) return null
        if (synchronized(shownThisLaunch) { announcement.id in shownThisLaunch }) return null
        if (!announcement.everyLaunch && announcement.id in seen(context)) return null
        return announcement
    }

    fun markShown(context: Context, announcement: Announcement) {
        synchronized(shownThisLaunch) { shownThisLaunch += announcement.id }
        if (!announcement.everyLaunch) {
            prefs(context).edit().putStringSet(SEEN_KEY, seen(context) + announcement.id).apply()
        }
    }

    /**
     * The notes for this install's release, once: shown on the first launch after an
     * update whose release has notes. A fresh install counts its release as seen.
     */
    fun whatsNewToShow(context: Context): WhatsNew? {
        val info = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull() ?: return null
        val label = info.versionName?.substringAfter(" - ", "")?.trim().orEmpty()
        if (label.isEmpty()) return null
        val release = "BK $label"
        val prefs = prefs(context)
        val seen = prefs.getString(WHATS_NEW_KEY, null)
        if (seen == null && info.firstInstallTime == info.lastUpdateTime) {
            prefs.edit().putString(WHATS_NEW_KEY, release).apply()
            return null
        }
        if (seen == release) return null
        val lines = state.value.whatsNew[release] ?: return null
        return WhatsNew(release, lines)
    }

    fun markWhatsNewSeen(context: Context, whatsNew: WhatsNew) {
        prefs(context).edit().putString(WHATS_NEW_KEY, whatsNew.release).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun seen(context: Context): Set<String> =
        prefs(context).getStringSet(SEEN_KEY, null).orEmpty()

    private fun fetch(): Config? = try {
        val conn = URL(CONFIG_URL).openConnection() as HttpURLConnection
        conn.connectTimeout = TIMEOUT_MS
        conn.readTimeout = TIMEOUT_MS
        try {
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                parse(conn.inputStream.bufferedReader().use { it.readText() })
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    } catch (_: Exception) {
        null
    }

    internal fun parse(body: String): Config {
        val json = JSONObject(body)
        val supportUrl = json.optString("support_url").trim()
            .takeIf { it.startsWith("https://") } ?: DEFAULT_SUPPORT_URL
        return Config(
            supportUrl = supportUrl,
            announcement = json.optJSONObject("announcement")?.let(::parseAnnouncement),
            whatsNew = json.optJSONObject("whats_new")?.let(::parseWhatsNew).orEmpty(),
        )
    }

    private fun parseWhatsNew(json: JSONObject): Map<String, List<String>> =
        json.keys().asSequence().mapNotNull { release ->
            val array = json.optJSONArray(release) ?: return@mapNotNull null
            val lines = (0 until array.length())
                .map { array.optString(it).trim().take(120) }
                .filter { it.isNotEmpty() }
                .take(2 * WHATS_NEW_PAGE_LINES)
            if (lines.isEmpty()) null else release.trim() to lines
        }.toMap()

    private fun parseAnnouncement(json: JSONObject): Announcement? {
        val text = json.optString("text").trim().take(80)
        if (text.isEmpty()) return null
        val from = runCatching { LocalDate.parse(json.optString("from")) }.getOrNull() ?: return null
        val to = runCatching { LocalDate.parse(json.optString("to")) }.getOrNull() ?: from
        return Announcement(
            id = json.optString("id").trim().ifEmpty { "$text|$from" },
            text = text,
            icon = when (json.optString("icon").trim().lowercase()) {
                "tree" -> Icon.Tree
                "gift" -> Icon.Gift
                "maintenance" -> Icon.Maintenance
                "info" -> Icon.Info
                else -> Icon.None
            },
            from = from,
            to = to,
            seconds = json.optInt("seconds", 60).coerceIn(5, 600),
            everyLaunch = json.optString("repeat").trim() == "every_launch",
        )
    }
}
