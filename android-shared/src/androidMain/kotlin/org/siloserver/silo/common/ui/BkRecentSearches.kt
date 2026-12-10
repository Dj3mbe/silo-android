package org.siloserver.silo.common.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.koin.java.KoinJavaComponent.get
import org.siloserver.silo.network.ServerRegistry

/**
 * BK: recent search queries on this device, newest first, kept per server,
 * account and profile ([key]). Nothing is sent to the server.
 */
class BkRecentSearches internal constructor(context: Context, private val key: String?) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var queries: List<String> by mutableStateOf(read())
        private set

    /** Moves [query] to the front; a blank query is ignored. */
    fun record(query: String) {
        val normalized = query.trim().replace(WHITESPACE, " ").take(MAX_LENGTH)
        if (key == null || normalized.isEmpty()) return
        queries = (listOf(normalized) + queries.filterNot { it.equals(normalized, ignoreCase = true) })
            .take(MAX_ENTRIES)
        prefs.edit().putString(key, JSONArray(queries).toString()).apply()
    }

    fun clear() {
        if (key == null) return
        queries = emptyList()
        prefs.edit().remove(key).apply()
    }

    private fun read(): List<String> {
        val stored = key?.let { prefs.getString(it, null) } ?: return emptyList()
        return runCatching {
            val array = JSONArray(stored)
            List(minOf(array.length(), MAX_ENTRIES)) { array.getString(it) }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val PREFS = "bk_recent_searches"
        const val MAX_ENTRIES = 5
        const val MAX_LENGTH = 100
        val WHITESPACE = Regex("\\s+")
    }
}

/** The active profile's [BkRecentSearches]; a profile or account switch gives a fresh one. */
@Composable
fun rememberBkRecentSearches(): BkRecentSearches {
    val context = LocalContext.current
    val registry = remember { get<ServerRegistry>(ServerRegistry::class.java) }
    val entry by registry.activeEntry.collectAsState()
    val key = entry?.let { server ->
        server.profileId?.takeIf(String::isNotBlank)?.let { "${server.id}|${server.accountId.orEmpty()}|$it" }
    }
    return remember(key) { BkRecentSearches(context, key) }
}
