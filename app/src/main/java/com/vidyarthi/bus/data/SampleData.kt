package com.vidyarthi.bus.data

object SampleData {
    val routes = listOf(
        Route(
            id = "route_1a",
            number = "1A",
            name = "Kengeri Loop",
            stops = listOf(
                "College Main Gate",
                "Kengeri Main Road",
                "Deepanjali Nagar",
                "Rajarajeshwari Nagar",
                "Jnanabharathi",
                "Vijayanagar",
                "City Railway Station"
            ),
            corridor = listOf(
                LatLngPoint(12.9081, 77.4977),
                LatLngPoint(12.9121, 77.5001),
                LatLngPoint(12.9201, 77.5145),
                LatLngPoint(12.9312, 77.5289),
                LatLngPoint(12.9456, 77.5412),
                LatLngPoint(12.9582, 77.5556)
            )
        ),
        Route(
            id = "route_7b",
            number = "7B",
            name = "Tumkur Highway",
            stops = listOf(
                "College Main Gate",
                "Yeshwantpur",
                "Jalahalli",
                "Hesaraghatta Road",
                "Tumkur Road Junction"
            ),
            corridor = listOf(
                LatLngPoint(12.9081, 77.4977),
                LatLngPoint(12.9801, 77.5456),
                LatLngPoint(13.0201, 77.5889)
            )
        ),
        Route(
            id = "route_12",
            number = "12",
            name = "Mysore Road",
            stops = listOf(
                "College Main Gate",
                "Nayandahalli",
                "Mysore Road Metro",
                "Bidadi",
                "Ramanagara"
            ),
            corridor = listOf(
                LatLngPoint(12.9081, 77.4977),
                LatLngPoint(12.9352, 77.5215),
                LatLngPoint(12.9493, 77.5294)
            )
        ),
        Route(
            id = "route_dvg",
            number = "4D",
            name = "Davanagere Express",
            stops = listOf(
                "Railway Station",
                "PB Road",
                "Vidyanagar",
                "MCC B Block",
                "Davanagere University",
                "Home"
            ),
            corridor = listOf(
                LatLngPoint(14.4644, 75.9218),
                LatLngPoint(14.4660, 75.9250),
                LatLngPoint(14.4700, 75.9300),
                LatLngPoint(14.4800, 75.9400),
                LatLngPoint(14.4662, 75.9070)
            )
        )
    )

    val alternatives = mapOf(
        "route_dvg" to listOf(
            AlternativeTransport("auto_005", "Davanagere City Auto", "+919876543214", 4.3, true, "Davanagere Express")
        ),
        "route_7b" to listOf(
            AlternativeTransport("auto_001", "Ravi Auto Services", "+919876543210", 4.2, true, "Tumkur Highway"),
            AlternativeTransport("auto_002", "Kumar Shared Taxi", "+919876543211", 4.5, true, "Tumkur Highway")
        ),
        "route_1a" to listOf(
            AlternativeTransport("auto_003", "Lakshmi Shared Auto", "+919876543212", 4.1, true, "Kengeri Loop")
        ),
        "route_12" to listOf(
            AlternativeTransport("auto_004", "Mysore Road Pool", "+919876543213", 4.0, false, "Mysore Road")
        )
    )
}
