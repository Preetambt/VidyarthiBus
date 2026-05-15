package com.vidyarthi.bus.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteMathTest {
    private val route = Route(
        id = "route_test",
        number = "T1",
        name = "Test Route",
        corridor = listOf(
            LatLngPoint(12.9081, 77.4977),
            LatLngPoint(12.9121, 77.5001)
        ),
        bufferRadiusMeters = 500.0
    )

    @Test
    fun pointNearCorridorCanReport() {
        assertTrue(RouteMath.isWithinCorridor(LatLngPoint(12.9082, 77.4978), route))
    }

    @Test
    fun pointFarFromCorridorCannotReport() {
        assertFalse(RouteMath.isWithinCorridor(LatLngPoint(13.0500, 77.7000), route))
    }
}
