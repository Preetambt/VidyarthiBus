package com.vidyarthi.bus.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object RouteMath {
    fun isWithinCorridor(point: LatLngPoint, route: Route): Boolean {
        if (route.corridor.isEmpty()) return false
        return route.corridor.minOf { distanceMeters(point, it) } <= route.bufferRadiusMeters
    }

    fun distanceMeters(a: LatLngPoint, b: LatLngPoint): Double {
        val earthRadius = 6_371_000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLng / 2).pow(2)
        return 2 * earthRadius * atan2(sqrt(h), sqrt(1 - h))
    }
}
