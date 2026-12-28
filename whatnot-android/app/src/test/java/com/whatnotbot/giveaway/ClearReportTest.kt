package com.whatnotbot.giveaway

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** The "Clear report" button must forget every host completely, repost times included. */
class ClearReportTest {
    private var now = 1_000_000_000L
    private fun entries(n: Int) = (1..n).map { Streams.Entry("https://www.whatnot.com/user/h$it", false, "h$it") }

    @Before
    fun setUp() {
        HostBook.resetMemory()
        StreamStats.resetMemory()
        HostBook.clock = { now }
        HostBook.auto = false
        Streams.fromFollowed = false
        Streams.followed = emptyList()
        BotState.INSTANCE.mode = Rotation.Mode.ORIGINAL
    }

    @Test
    fun clearForgetsEverythingTheReportShows() {
        val pool = entries(2)
        val a = pool[0].link
        HostBook.startRun()
        repeat(4) { HostBook.live(a) }
        HostBook.giveaway(a)
        HostBook.attended(a, true)
        repeat(3) { StreamStats.recordRepost(a, 6_000L) }
        StreamStats.recordRoll(a, 250)

        val before = HostBook.report(pool, pool, { it }, emptyList())
        assertTrue("setup should show data", before.contains("rolls 1") && before.contains("6s"))

        // Exactly what the Clear report button does (minus the Android-only rotation reset).
        StreamStats.clear()
        HostBook.clear()

        val after = HostBook.report(pool, pool, { it }, emptyList())
        assertFalse("all-runs totals must be gone", after.contains("rolls 1 (exact 1)"))
        assertFalse("repost times must be gone", after.contains("6s"))
        assertFalse("this-run line must be gone", after.contains("this run:"))
        assertFalse("run header must be gone", after.contains("This run:"))
    }
}
