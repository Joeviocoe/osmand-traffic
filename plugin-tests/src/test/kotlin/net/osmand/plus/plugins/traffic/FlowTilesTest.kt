package net.osmand.plus.plugins.traffic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class FlowTilesTest {
    @Test
    fun tileOfMatchesSlippyMapNumbering() {
        assertEquals(387 to 769, FlowTiles.tileOf(LatLon(40.76, -111.89), 11))
    }

    /**
     * Decodes a real TomTom flow tile. TomTom data must not be committed, so the tile is read from FLOW_TILE (a z11
     * tile fetched locally, its x/y in FLOW_TILE_XY as "x,y"); the test is skipped without them.
     */
    @Test
    fun decodesRealTileWithinItsBounds() {
        val path = System.getenv("FLOW_TILE")
        val xy = System.getenv("FLOW_TILE_XY")?.split(",")?.mapNotNull { it.trim().toIntOrNull() }
        assumeTrue(path != null && File(path).exists() && xy != null && xy.size == 2)
        val (x, y) = xy!!
        val lines = FlowTiles.decode(File(path!!).readBytes(), x, y, 11)
        assertTrue(lines.isNotEmpty())
        // Tiles carry a ~10% buffer around their own area
        val n = 2048.0
        val lonMin = x / n * 360 - 180
        val lonMax = (x + 1) / n * 360 - 180
        fun lat(ty: Double) = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * ty / n))))
        val latMax = lat(y.toDouble())
        val latMin = lat(y + 1.0)
        val padLon = (lonMax - lonMin) * 0.15
        val padLat = (latMax - latMin) * 0.15
        assertTrue(lines.all { l -> l.points.all { it.lon in lonMin - padLon..lonMax + padLon && it.lat in latMin - padLat..latMax + padLat } })
    }
}
