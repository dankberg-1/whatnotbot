package com.whatnotbot.giveaway

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StopReadingTest {
    private fun keep(before: List<String>, found: List<String>, here: String, max: Int) =
        GiveawayAccessibilityService.hostsWithNew(before, found, here, max)

    @Test
    fun keepsEveryRotatingHostAndAddsTheOneHere() {
        assertEquals(listOf("a", "b", "c", "d"), keep(listOf("a", "b", "c"), listOf("A", "d"), "d", 10))
        assertEquals(listOf("a", "b", "x"), keep(listOf("a", "b"), listOf("y", "x"), "x", 3))
    }

    @Test
    fun noRoomForANewHostLeavesTheListAlone() {
        assertNull(keep(listOf("a", "b"), listOf("x"), "x", 2))
        assertEquals(listOf("a", "b"), keep(listOf("a", "b"), listOf("x", "B"), "B", 2))
    }
}
