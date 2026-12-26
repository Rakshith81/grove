package com.rakshith.mypersonalos.ui.arena

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class ArenaUiState(
    val cricket: List<CricketMatch> = emptyList(),
    val cricketFetchedAt: Long? = null,
    val cricketError: String? = null,
    val cricketFromCache: Boolean = false,
    val f1: F1Snapshot? = null,
    val f1FetchedAt: Long? = null,
    val f1Error: String? = null,
    val f1FromCache: Boolean = false,
    val refreshing: Boolean = false,
    val loaded: Boolean = false
)

class ArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArenaRepository(application)
    private var cacheLoaded = false

    /** Last refresh that actually reached a feed; failed refreshes leave this untouched so retries stay immediate. */
    private var lastFreshAt = 0L

    var state by mutableStateOf(ArenaUiState())
        private set

    /** Called when Arena opens: show cache immediately, then refresh if stale. */
    fun onOpen() {
        viewModelScope.launch {
            if (!cacheLoaded) {
                cacheLoaded = true
                val cached = runCatching { repository.loadCached() }.getOrNull()
                if (cached != null) {
                    state = state.copy(
                        cricket = cached.cricket,
                        cricketFetchedAt = cached.cricketFetchedAt,
                        cricketFromCache = cached.cricketFromCache,
                        f1 = cached.f1,
                        f1FetchedAt = cached.f1FetchedAt,
                        f1FromCache = cached.f1FromCache,
                        loaded = true
                    )
                }
            }
            val now = System.currentTimeMillis()
            if (!state.refreshing && now - lastFreshAt > OPEN_REFRESH_WINDOW_MS) {
                refreshInternal()
            } else if (state.cricket.isNotEmpty() || state.f1 != null) {
                state = state.copy(loaded = true)
            }
        }
    }

    /** Pull-to-refresh or the top-bar refresh control. */
    fun refresh() {
        viewModelScope.launch { refreshInternal() }
    }

    private suspend fun refreshInternal() {
        if (state.refreshing) return
        state = state.copy(refreshing = true)
        val fresh = runCatching { repository.refresh() }.getOrNull()
        if (fresh != null) {
            // Only a pass that reached at least one feed counts as fresh; cached-only or
            // failed passes keep lastFreshAt back so the next onOpen() retries right away.
            if (fresh.anyFresh) lastFreshAt = System.currentTimeMillis()
            state = state.copy(
                cricket = fresh.cricket,
                cricketFetchedAt = fresh.cricketFetchedAt,
                cricketError = fresh.cricketError,
                cricketFromCache = fresh.cricketFromCache,
                f1 = fresh.f1,
                f1FetchedAt = fresh.f1FetchedAt,
                f1Error = fresh.f1Error,
                f1FromCache = fresh.f1FromCache,
                refreshing = false,
                loaded = true
            )
        } else {
            // Keep saved content; replace any stale offline/partial error with a plain retry message.
            state = state.copy(
                cricketError = GENERIC_RETRY_MESSAGE,
                f1Error = GENERIC_RETRY_MESSAGE,
                refreshing = false,
                loaded = true
            )
        }
    }

    private companion object {
        const val OPEN_REFRESH_WINDOW_MS = 30_000L
        const val GENERIC_RETRY_MESSAGE = "Couldn't refresh right now. Pull to try again."
    }
}
