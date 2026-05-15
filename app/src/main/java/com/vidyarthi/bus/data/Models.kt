package com.vidyarthi.bus.data

enum class CrowdStatus(val label: String, val level: Int) {
    EMPTY("Empty", 15),
    SEATED("Seats available", 45),
    STANDING("Standing room", 75),
    FULL("Full", 95);

    companion object {
        fun fromName(value: String?): CrowdStatus =
            entries.firstOrNull { it.name == value } ?: EMPTY

        fun fromLevel(level: Int): CrowdStatus = when {
            level <= 25 -> EMPTY
            level <= 55 -> SEATED
            level <= 85 -> STANDING
            else -> FULL
        }
    }
}

data class LatLngPoint(var lat: Double = 0.0, var lng: Double = 0.0)

data class CrowdSnapshot(
    var crowdLevel: Int = 0,
    var status: String = CrowdStatus.EMPTY.name,
    var lastUpdated: Long = 0L,
    var activeReports: Int = 0
) {
    val enumStatus: CrowdStatus get() = CrowdStatus.fromName(status)
    val isFresh: Boolean get() = lastUpdated > 0 && System.currentTimeMillis() - lastUpdated < REPORT_TTL_MS
}

data class Route(
    var id: String = "",
    var number: String = "",
    var name: String = "",
    var stops: List<String> = emptyList(),
    var corridor: List<LatLngPoint> = emptyList(),
    var bufferRadiusMeters: Double = 500.0,
    var currentStatus: CrowdSnapshot = CrowdSnapshot()
)

data class AlternativeTransport(
    var id: String = "",
    var name: String = "",
    var phone: String = "",
    var rating: Double = 0.0,
    var verified: Boolean = false,
    var route: String = ""
)

data class AppUiState(
    val routes: List<Route> = emptyList(),
    val selectedRoute: Route? = null,
    val crowd: CrowdSnapshot = CrowdSnapshot(),
    val alternatives: List<AlternativeTransport> = emptyList(),
    val favoriteRouteIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val message: String? = null,
    val lastKnownStale: Boolean = false
)

const val REPORT_TTL_MS: Long = 15 * 60 * 1000L
const val REPORT_COOLDOWN_MS: Long = 5 * 60 * 1000L
