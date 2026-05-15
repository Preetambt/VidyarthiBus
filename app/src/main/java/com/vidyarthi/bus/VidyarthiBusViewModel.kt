package com.vidyarthi.bus

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vidyarthi.bus.data.AppUiState
import com.vidyarthi.bus.data.BusRepository
import com.vidyarthi.bus.data.CrowdStatus
import com.vidyarthi.bus.data.FirebaseBusRepository
import com.vidyarthi.bus.data.LatLngPoint
import com.vidyarthi.bus.data.Route
import com.vidyarthi.bus.data.RouteMath
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VidyarthiBusViewModel(
    private val repository: BusRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    private var crowdJob: Job? = null

    fun start() {
        viewModelScope.launch {
            repository.ensureAnonymousUser()
            val routes = repository.routes()
            val favoriteIds = repository.favoriteRouteIds()
            val cachedRoute = repository.cachedRouteId()?.let { id -> routes.firstOrNull { it.id == id } }
            _uiState.update {
                it.copy(
                    routes = routes,
                    selectedRoute = cachedRoute,
                    favoriteRouteIds = favoriteIds,
                    isLoading = false
                )
            }
            cachedRoute?.let { selectRoute(it) }
        }
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectRoute(route: Route) {
        repository.setCachedRoute(route.id)
        crowdJob?.cancel()
        _uiState.update { it.copy(selectedRoute = route, message = null) }
        crowdJob = viewModelScope.launch {
            launch {
                _uiState.update { it.copy(alternatives = repository.alternatives(route.id)) }
            }
            repository.observeCrowd(route).collectLatest { crowd ->
                _uiState.update {
                    it.copy(
                        crowd = crowd,
                        lastKnownStale = crowd.lastUpdated > 0 && !crowd.isFresh,
                        message = if (crowd.lastUpdated == 0L) "No reports yet" else null
                    )
                }
            }
        }
    }

    fun clearSelectedRoute() {
        crowdJob?.cancel()
        _uiState.update { it.copy(selectedRoute = null, crowd = com.vidyarthi.bus.data.CrowdSnapshot()) }
    }

    fun toggleFavorite(route: Route) {
        repository.toggleFavorite(route.id)
        _uiState.update { it.copy(favoriteRouteIds = repository.favoriteRouteIds()) }
    }

    fun report(level: Int, location: Location?) {
        val route = uiState.value.selectedRoute ?: return
        val point = location?.let { LatLngPoint(it.latitude, it.longitude) }
        if (point == null) {
            _uiState.update { it.copy(message = "Location unavailable. Turn on GPS and try again.") }
            return
        }
        if (!RouteMath.isWithinCorridor(point, route)) {
            _uiState.update { it.copy(message = "You must be near the bus route to report.") }
            return
        }
        viewModelScope.launch {
            val result = repository.reportCrowd(route, level)
            _uiState.update {
                it.copy(message = result.fold({ "Crowd report submitted." }, { error -> error.message ?: "Report failed." }))
            }
        }
    }

    fun clearCache() {
        repository.clearCache()
        _uiState.update { AppUiState(routes = it.routes, isLoading = false, message = "Local cache cleared.") }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }
}

class VidyarthiBusViewModelFactory(
    private val repository: FirebaseBusRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return VidyarthiBusViewModel(repository) as T
    }
}
