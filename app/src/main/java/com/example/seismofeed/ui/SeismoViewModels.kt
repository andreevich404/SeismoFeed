package com.example.seismofeed.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seismofeed.domain.Earthquake
import com.example.seismofeed.domain.EarthquakeRepository
import com.example.seismofeed.domain.RefreshResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal const val STRONG_MAGNITUDE = 4.5

data class FeedUiState(
    val earthquakes: List<Earthquake> = emptyList(),
    val hasCachedEvents: Boolean = false,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val strongOnly: Boolean = false,
    val error: RefreshResult.Failure? = null,
    val summary: DailySummary = DailySummary(),
)

sealed interface FeedEvent {
    data object Refresh : FeedEvent
    data class Filter(val strongOnly: Boolean) : FeedEvent
}

class FeedViewModel(private val repository: EarthquakeRepository) : ViewModel() {
    private val strongOnly = MutableStateFlow(false)
    private val refreshResult = MutableStateFlow<RefreshResult?>(null)
    private var refreshJob: Job? = null

    private val feedWithSummary = repository.observeFeed().map { it to summarize(it) }

    val uiState = combine(feedWithSummary, strongOnly, refreshResult) { (all, summary), strong, result ->
        val visible = if (strong) all.filter { (it.magnitude ?: 0.0) >= STRONG_MAGNITUDE } else all
        FeedUiState(
            earthquakes = visible,
            hasCachedEvents = all.isNotEmpty(),
            loading = all.isEmpty() && result == null,
            refreshing = all.isNotEmpty() && result == null,
            strongOnly = strong,
            error = result as? RefreshResult.Failure,
            summary = summary,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeedUiState())

    init {
        onEvent(FeedEvent.Refresh)
    }

    fun onEvent(event: FeedEvent) {
        when (event) {
            FeedEvent.Refresh -> refresh()
            is FeedEvent.Filter -> strongOnly.value = event.strongOnly
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshResult.value = null
            refreshResult.value = repository.refresh()
        }
    }
}

data class DetailsUiState(
    val earthquake: Earthquake? = null,
    val coordinatesVisible: Boolean = false,
    val loading: Boolean = true,
)

enum class DetailsEvent { ToggleCoordinates }

class DetailsViewModel(
    repository: EarthquakeRepository,
    id: String,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val coordinatesVisible = savedState.getStateFlow(COORDINATES_VISIBLE, false)

    val uiState = combine(repository.observeEarthquake(id), coordinatesVisible) { earthquake, visible ->
        DetailsUiState(earthquake = earthquake, coordinatesVisible = visible, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailsUiState())

    fun onEvent(event: DetailsEvent) {
        when (event) {
            DetailsEvent.ToggleCoordinates -> savedState[COORDINATES_VISIBLE] = !coordinatesVisible.value
        }
    }

    private companion object {
        const val COORDINATES_VISIBLE = "coordinatesVisible"
    }
}
