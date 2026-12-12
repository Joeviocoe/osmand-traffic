package net.osmand.plus.plugins.traffic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoTest {
    // Synthetic ~2.4 km curve (encoded here, precision 1e5) from 40.76,-111.90 to 40.7715,-111.879
    private val curve = "_}wwF~m~iTSwQ{@wQwBwQ_DsN{EsNcGwL_IgJgJwG{JgEoKwB"

    @Test
    fun decodesPolylineAtPrecision5() {
        val pts = Geo.decodePolyline(curve)
        assertEquals(11, pts.size)
        assertEquals(40.76, pts.first().lat, 1e-5)
        assertEquals(-111.9, pts.first().lon, 1e-5)
        assertEquals(40.7715, pts.last().lat, 1e-5)
        assertEquals(-111.879, pts.last().lon, 1e-5)
    }

    @Test
    fun samplesEvenlyAndKeepsMarginFromEnds() {
        val line = Geo.decodePolyline(curve)
        val samples = Geo.sampleAlong(line, 150.0, 40.0, 25)
        assertTrue("expected several samples, got ${samples.size}", samples.size in 5..25)
        assertTrue(Geo.distanceM(samples.first(), line.first()) >= 35.0)
        assertTrue(Geo.distanceM(samples.last(), line.last()) >= 35.0)
        samples.zipWithNext { a, b -> assertTrue("gap ${Geo.distanceM(a, b)}", Geo.distanceM(a, b) <= 160.0) }
    }

    @Test
    fun shortLineYieldsMidpoint() {
        val a = LatLon(40.0, -111.0)
        val b = LatLon(40.0005, -111.0) // ~55 m
        val s = Geo.sampleAlong(listOf(a, b), 150.0, 40.0, 25)
        assertEquals(1, s.size)
        assertEquals(40.00025, s[0].lat, 1e-6)
    }

    @Test
    fun pointsAwayFromFindsOnlyTheDivergingStretch() {
        // Main: straight east along lat 40.5. Alternative: same start and end, bulging ~1.1 km north in the middle.
        val main = (0..20).map { LatLon(40.5, -111.90 + it * 0.002) }
        val alt = (0..20).map { i -> LatLon(40.5 + (if (i in 6..14) 0.01 else 0.0), -111.90 + i * 0.002) }
        val diff = Geo.pointsAwayFrom(alt, listOf(main), 100.0)
        assertEquals(9, diff.size)
        assertTrue(diff.all { it.lat > 40.505 })
        assertTrue(Geo.pointsAwayFrom(main, listOf(main), 100.0).isEmpty())
    }
}
