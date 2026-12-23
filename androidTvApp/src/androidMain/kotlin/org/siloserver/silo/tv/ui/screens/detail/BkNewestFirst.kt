package org.siloserver.silo.tv.ui.screens.detail

import android.content.Context
import android.os.SystemClock
import org.siloserver.silo.network.ApiResult
import org.siloserver.silo.network.apiv2.CatalogContinuationV2
import org.siloserver.silo.repository.CatalogRepository
import org.siloserver.silo.repository.PersonalDataRepository

/**
 * BK: shows whose seasons and episodes list newest first. Offered to shows in
 * the Sports Replay library only, and remembered per show on this device.
 */
class BkNewestFirst(
    context: Context,
    private val catalog: CatalogRepository,
    private val personalData: PersonalDataRepository,
) {
    private val prefs = context.applicationContext.getSharedPreferences("bk_newest_first", Context.MODE_PRIVATE)
    private val shows = mutableMapOf<Int, Pair<Long, Set<String>>>()

    fun isOn(seriesId: String): Boolean = prefs.getBoolean(seriesId, false)

    fun set(seriesId: String, on: Boolean) {
        prefs.edit().apply { if (on) putBoolean(seriesId, true) else remove(seriesId) }.apply()
    }

    suspend fun offers(seriesId: String, libraryId: Int?): Boolean {
        val libraries = (personalData.knownUserLibraries() as? ApiResult.Success)?.data.orEmpty()
            .filter { library -> LIBRARY in library.name.filter(Char::isLetter).lowercase() }
        return libraries.any { it.id == libraryId || seriesId in showsIn(it.id) }
    }

    private suspend fun showsIn(libraryId: Int): Set<String> {
        val now = SystemClock.elapsedRealtime()
        shows[libraryId]?.let { (read, ids) -> if (now - read < READ_AGAIN_MS) return ids }
        val ids = mutableSetOf<String>()
        var continuation: CatalogContinuationV2? = null
        do {
            val page = catalog.browse(
                libraryId = libraryId,
                mediaType = "series",
                continuation = continuation,
                limit = PAGE_SIZE,
                skipTotal = true,
            ) as? ApiResult.Success ?: return ids
            page.data.items.forEach { ids += it.contentId }
            continuation = page.data.continuation.takeIf { page.data.hasMore }
        } while (continuation != null)
        shows[libraryId] = now to ids
        return ids
    }

    private companion object {
        const val LIBRARY = "sportsreplay"
        const val PAGE_SIZE = 200
        const val READ_AGAIN_MS = 3_600_000L
    }
}
