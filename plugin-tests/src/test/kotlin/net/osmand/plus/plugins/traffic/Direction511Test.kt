package net.osmand.plus.plugins.traffic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Direction511Test {
    @Test
    fun parsesAllSpellingsSeenOn511Sites() {
        // Values observed in live data 2026-12-09: e, n, w, s, West, East, Both, South, North, All
        assertEquals(90.0, Direction511.signed("e")!!, 0.0)
        assertEquals(270.0, Direction511.signed("West")!!, 0.0)
        assertEquals(180.0, Direction511.signed("Southbound")!!, 0.0)
        assertNull(Direction511.signed("Both"))
        assertNull(Direction511.signed("All"))
        assertNull(Direction511.signed(""))
        assertNull(Direction511.signed(null))
    }

    @Test
    fun expectedHeadingFollowsLineOrder() {
        // An "Eastbound" interstate stretch heading due north: the line order wins over the signed direction
        assertEquals(5.0, Direction511.expected(90.0, 5.0, 2.0), 0.0)
        // A southbound closure drawn in travel order
        assertEquals(183.0, Direction511.expected(180.0, 183.0, 181.0), 0.0)
        // A line drawn backwards (overall heading opposite the signed direction) is flipped
        assertEquals(183.0, Direction511.expected(180.0, 3.0, 1.0), 0.0)
    }

    @Test
    fun matchesCarriagewayBearing() {
        assertTrue(Direction511.fits(10.0, 355.0))
        assertTrue(Direction511.fits(10.0, 60.0))
        assertFalse(Direction511.fits(10.0, 190.0))
        assertFalse(Direction511.fits(90.0, Double.NaN)) // two-way road
    }

    @Test
    fun detectsOppositeEventPairs() {
        // One closure published as an "East" and a "West" event
        assertTrue(Direction511.opposite(90.0, 270.0))
        assertFalse(Direction511.opposite(90.0, 0.0))
        assertFalse(Direction511.opposite(90.0, 90.0))
    }
}
