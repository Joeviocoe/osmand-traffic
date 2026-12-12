package net.osmand.plus.plugins.traffic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadNamesTest {
    @Test
    fun routeNumbersMatchAcrossSpellings() {
        assertTrue(RoadNames.matches("I-15", "Interstate 15"))
        assertTrue(RoadNames.matches("SR-201", "SR 201 West State Road 201"))
        assertTrue(RoadNames.matches("SR-9", "State Road 9"))
        assertTrue(RoadNames.matches("US-89", "US 89"))
    }

    @Test
    fun streetNamesMatchWithAbbreviationsAndPrefixes() {
        assertTrue(RoadNames.matches("Wash Blvd", "Washington Boulevard"))
        assertTrue(RoadNames.matches("SR-26/University Ave", "University Avenue"))
        assertTrue(RoadNames.matches("Lake Shore Rd", "Lake Shore Road"))
    }

    @Test
    fun sideStreetsAndUnnamedSegmentsDoNotMatch() {
        assertFalse(RoadNames.matches("I-15", "Skyline Drive"))
        assertFalse(RoadNames.matches("I-15", "Road"))
        assertFalse(RoadNames.matches("I-15", ""))
        assertFalse(RoadNames.matches("SR-201", "SR 20"))
        assertFalse(RoadNames.matches("Lake Shore Rd", "Palm Crest Lane"))
        assertFalse(RoadNames.matches("I-15", "toward Downtown"))
        assertFalse(RoadNames.matches("Lake Shore Rd", "Lake View Boulevard"))
        assertTrue(RoadNames.matches("US-89/Main St", "Main Street"))
    }

    @Test
    fun gridAddressesAndNameLists() {
        assertTrue(RoadNames.matches("500 South", "West 500 South"))
        assertTrue(RoadNames.matches("4700 W", "4700 West"))
        assertFalse(RoadNames.matches("500 South", "500 North"))
        assertFalse(RoadNames.matches("500 South", "600 South"))
        assertTrue(RoadNames.matches("US 6;US 50", "US 50"))
        assertTrue(RoadNames.matches("Belt Route,Dwight D. Eisenhower Highway", "Interstate 215 Belt Route"))
        assertTrue(RoadNames.matches("SR 39", "State Route 39"))
    }
}
