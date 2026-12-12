package net.osmand.plus.plugins.traffic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Api511Test {
    // Synthetic events in the documented "api/v2/get/event" format (no developer key yet to capture live data)
    private val now = 1_800_000_000_000L
    private val json = """[
      {"ID": 1, "RoadwayName": "US 163", "DirectionOfTravel": "Northbound", "Description": "Full closure for bridge repair",
       "StartDate": 1799990000, "PlannedEndDate": 1800090000, "IsFullClosure": true,
       "EncodedPolyline": "syt_DbtohN@jA?rEOtAAFI^M`@_@n@Y^MLSPa@ZuAfA]XwAfAo@r@a@p@k@hBGTm@dDmQh|@gApF]dB]fBS`A",
       "Latitude": 37.2, "Longitude": -109.9, "Recurrence": null, "RecurrenceSchedules": null},
      {"ID": 2, "RoadwayName": "I-15", "IsFullClosure": false, "Latitude": 40.7, "Longitude": -111.9},
      {"ID": 3, "RoadwayName": "SR 9", "IsFullClosure": true, "StartDate": 1800100000, "Latitude": 37.2, "Longitude": -113.0},
      {"ID": 4, "RoadwayName": "SR 9", "IsFullClosure": true, "PlannedEndDate": 1799000000, "Latitude": 37.2, "Longitude": -113.0},
      {"ID": 5, "RoadwayName": "Zion-Mount Carmel Highway", "IsFullClosure": true, "Recurrence": "Nightly 8 PM - 6 AM",
       "Latitude": 37.2, "Longitude": -112.9},
      {"ID": 6, "RoadwayName": "4700 West", "DirectionOfTravel": "Both Directions", "IsFullClosure": true,
       "Latitude": 40.74, "Longitude": -112.03, "LatitudeSecondary": 40.73, "LongitudeSecondary": -112.03}
    ]"""

    @Test
    fun keepsOnlyFullClosuresInEffectNow() {
        val events = Api511.parse(json, "511-UT", now)
        assertEquals(listOf("1", "6"), events.map { it.id })
        assertTrue(events.all { it.layer == "511-UT" && it.isFullClosure })
    }

    @Test
    fun usesPolylineElseTheTwoPoints() {
        val (poly, points) = Api511.parse(json, "511-UT", now)
        assertTrue(poly.shape.size > 2)
        assertEquals(2, points.shape.size)
        assertEquals("Both Directions", points.direction)
        assertEquals(null, Direction511.signed(points.direction)) // both directions: no carriageway check
        assertEquals(0.0, Direction511.signed(poly.direction)!!, 0.0)
    }

    @Test
    fun siteFromAnyUrl() {
        assertEquals("https://az511.gov", Site511.site("az511.gov"))
        assertEquals("https://www.udottraffic.utah.gov", Site511.site("https://www.udottraffic.utah.gov/api/v2/get/event?key=x"))
    }

    @Test
    fun eventUrlFromSiteOrEndpoint() {
        assertEquals("https://az511.gov/api/v2/get/event", Api511.eventUrl("az511.gov"))
        assertEquals("https://az511.gov/api/v2/get/event", Api511.eventUrl("https://az511.gov/"))
        assertEquals("https://www.udottraffic.utah.gov/api/v2/get/event",
            Api511.eventUrl("https://www.udottraffic.utah.gov/api/v2/get/event?key=x&format=json"))
    }

    @Test
    fun presetBoxesHoldTheirCapitals() {
        val capitals = mapOf("UT" to LatLon(40.76, -111.89), "AZ" to LatLon(33.45, -112.07), "GA" to LatLon(33.75, -84.39),
            "ID" to LatLon(43.62, -116.20), "LA" to LatLon(30.45, -91.19), "NV" to LatLon(39.16, -119.77),
            "NC" to LatLon(35.78, -78.64), "CT" to LatLon(41.76, -72.68), "WI" to LatLon(43.07, -89.40),
            "AK" to LatLon(58.30, -134.42), "ON" to LatLon(43.65, -79.38), "AB" to LatLon(53.55, -113.49),
            "FL" to LatLon(30.44, -84.28), "PA" to LatLon(40.27, -76.88), "NE" to LatLon(44.31, -69.78))
        assertEquals(capitals.keys, Site511.PRESETS.map { it.code }.toSet())
        for (p in Site511.PRESETS) assertTrue(p.code, p.box.contains(capitals.getValue(p.code)))
        // A Salt Lake City trip asks Utah only
        val trip = BoundingBox.around(listOf(LatLon(40.89, -111.88), LatLon(40.56, -111.90)), 20_000.0)
        assertEquals(listOf("UT"), Site511.PRESETS.filter { it.box.intersects(trip) }.map { it.code })
        assertEquals(Site511.PRESETS.map { it.name }.sortedBy { it.lowercase() }, Site511.PRESETS.map { it.name })
    }
}
