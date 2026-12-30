package com.whatnotbot.giveaway

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HostBookTest {
    private var now = 1_000_000_000L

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

    @After
    fun tearDown() {
        HostBook.auto = false
        Streams.fromFollowed = false
        Streams.followed = emptyList()
    }

    private fun entries(n: Int) = (1..n).map { Streams.Entry("https://www.whatnot.com/user/h$it", false, "h$it") }

    @Test
    fun gradesFromRepostsAndLooks() {
        val l = "https://www.whatnot.com/user/fast"
        repeat(3) { StreamStats.recordRepost(l, 6_000L) }
        assertEquals(HostBook.Grade.BEST, HostBook.verdict(l).grade)
        val slow = "https://www.whatnot.com/user/slow"
        repeat(3) { StreamStats.recordNoRepost(slow) }
        assertEquals(HostBook.Grade.SLOW, HostBook.verdict(slow).grade)
        val off = "https://www.whatnot.com/user/off"
        HostBook.offline(off); HostBook.offline(off)
        assertEquals(HostBook.Grade.OFFLINE, HostBook.verdict(off).grade)
        val quiet = "https://www.whatnot.com/user/quiet"
        repeat(6) { HostBook.live(quiet) }
        assertEquals(HostBook.Grade.NO_GIVEAWAYS, HostBook.verdict(quiet).grade)
        assertEquals(HostBook.Grade.NEW, HostBook.verdict("https://www.whatnot.com/user/new").grade)
    }

    @Test
    fun managesTargetDropsAndRefills() {
        val pool = entries(20)
        HostBook.review(pool, emptySet(), { it })
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.active().size)
        val first = pool[0].link
        HostBook.offline(first); HostBook.offline(first)
        HostBook.review(pool, emptySet(), { it })
        assertTrue(HostBook.benched(first))
        assertFalse(first in HostBook.active())
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.active().size)
        // A host the bot is in a giveaway on is never dropped.
        val second = pool[1].link
        HostBook.offline(second); HostBook.offline(second)
        HostBook.review(pool, setOf(second), { it })
        assertTrue(second in HostBook.active())
        // Time aside over: tried again from scratch.
        now += HostBook.OFFLINE_BENCH_MS + 1
        HostBook.review(pool, setOf(second), { it })
        assertFalse(HostBook.benched(first))
        assertEquals(HostBook.Grade.NEW, HostBook.verdict(first).grade)
    }

    @Test
    fun offlineKeepsPlaceWithNoOneWaiting() {
        val pool = entries(8)
        val first = pool[0].link
        HostBook.offline(first); HostBook.offline(first)
        HostBook.review(pool, emptySet(), { it })
        assertFalse(HostBook.benched(first))
        assertEquals(8, HostBook.active().size)
    }

    @Test
    fun noGiveawayHostsKeepTheirPlaceWhenNothingWaits() {
        // 11 live hosts, target 10: 6 go idle (no giveaways up), 5 have giveaways. Only the one
        // spare place may be freed; the rest keep rotating rather than collapse to a handful.
        val pool = entries(HostBook.ACTIVE_TARGET + 1)
        pool.take(6).forEach { e -> repeat(HostBook.NO_GIVEAWAY_LOOKS) { HostBook.live(e.link) } }
        pool.drop(6).forEach { e -> HostBook.live(e.link); HostBook.giveaway(e.link) }
        HostBook.review(pool, emptySet(), { it })
        assertEquals(1, pool.count { HostBook.benched(it.link) })
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.active().size)
    }

    @Test
    fun noGiveawayHostsAllKeptWhenPoolAtOrBelowTarget() {
        // Exactly target hosts, several idle: none may be set aside, since there is no replacement.
        val pool = entries(HostBook.ACTIVE_TARGET)
        pool.take(4).forEach { e -> repeat(HostBook.NO_GIVEAWAY_LOOKS) { HostBook.live(e.link) } }
        HostBook.review(pool, emptySet(), { it })
        assertEquals(0, pool.count { HostBook.benched(it.link) })
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.active().size)
    }

    @Test
    fun slowSwappedForWaiting() {
        // One more host than the target, so exactly one is waiting to swap in.
        val pool = entries(HostBook.ACTIVE_TARGET + 1)
        HostBook.review(pool, emptySet(), { it })
        val slow = pool[3].link
        repeat(3) { StreamStats.recordNoRepost(slow) }
        HostBook.review(pool, emptySet(), { it })
        assertFalse(slow in HostBook.active())
        assertTrue(pool[HostBook.ACTIVE_TARGET].link in HostBook.active())
        val text = HostBook.report(pool, pool, { it }, listOf("newhost"))
        assertTrue(text.contains("REPLACE"))
        assertTrue(text.contains("ADD     newhost"))
    }

    @Test
    fun followedHostsAreManagedToo() {
        HostBook.auto = true
        Streams.fromFollowed = true
        Streams.followed = (1..10).map { "f$it" }
        assertEquals(HostBook.ACTIVE_TARGET, Streams.followedCount)
        assertEquals(10, Streams.entries.size)
        // f3 is live but never has a giveaway. The followed list is already at the target and the
        // reader never finds more live hosts than that, so there is nothing to bring in: f3 keeps
        // its place rather than shrink the rotation. The report still suggests unfollowing it.
        val quiet = Streams.profileLink("f3")
        repeat(HostBook.NO_GIVEAWAY_LOOKS) { HostBook.live(quiet) }
        HostBook.reviewNow(emptySet()) { Streams.profileName(it) ?: it }
        assertFalse(HostBook.benched(quiet))
        assertTrue("f3" in Streams.followed)
        assertTrue(Streams.entries.any { it.link == quiet })
        assertEquals(HostBook.Grade.NO_GIVEAWAYS, HostBook.verdict(quiet).grade)
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.active().size)
        val report = HostBook.reportNow { Streams.profileName(it) ?: it }
        assertTrue(report.contains("Followed Hosts"))
        assertTrue(report.contains("UNFOLLOW f3"))
        assertFalse(report.contains("more hosts - the list has"))
    }

    @Test
    fun followedCountIsEightWhenNotManaging() {
        HostBook.auto = false
        assertEquals(8, Streams.followedCount)
    }

    @Test
    fun fastFuriousTargetsTen() {
        BotState.INSTANCE.mode = Rotation.Mode.FAST_FURIOUS
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.targetActive())
        HostBook.auto = true
        assertEquals(10, Streams.followedCount)
        val pool = entries(20)
        HostBook.review(pool, emptySet(), { it })
        assertEquals(10, HostBook.active().size)
    }

    @Test
    fun originalTargetsTen() {
        BotState.INSTANCE.mode = Rotation.Mode.ORIGINAL
        assertEquals(HostBook.ACTIVE_TARGET, HostBook.targetActive())
        HostBook.auto = true
        assertEquals(10, Streams.followedCount)
        val pool = entries(20)
        HostBook.review(pool, emptySet(), { it })
        assertEquals(10, HostBook.active().size)
    }

    @Test
    fun switchingModesKeepsTen() {
        val pool = entries(20)
        BotState.INSTANCE.mode = Rotation.Mode.ORIGINAL
        HostBook.review(pool, emptySet(), { it })
        assertEquals(10, HostBook.active().size)
        BotState.INSTANCE.mode = Rotation.Mode.FAST_FURIOUS
        HostBook.review(pool, emptySet(), { it })
        assertEquals(10, HostBook.active().size)
    }

    @Test
    fun whoToStarSeparatesBestFromWrongStars() {
        val best = "https://www.whatnot.com/user/fast"
        repeat(3) { StreamStats.recordRepost(best, 6_000L) }
        val starredSlow = "https://www.whatnot.com/user/slowpinned"
        repeat(3) { StreamStats.recordNoRepost(starredSlow) }
        val pool = listOf(
            Streams.Entry(best, false, "fast"),            // BEST, not starred -> STAR these
            Streams.Entry(starredSlow, true, "slowpinned")  // SLOW, starred    -> UNSTAR these
        )
        val text = HostBook.report(pool, pool, { it }, emptyList())
        assertTrue(text.contains("WHO TO STAR"))
        val whoBlock = text.substringAfter("WHO TO STAR").substringBefore("RECOMMENDED CHANGES")
        val starGroup = whoBlock.substringAfter("STAR these (BEST").substringBefore("UNSTAR these")
        val unstarGroup = whoBlock.substringAfter("UNSTAR these")
        assertTrue(starGroup.contains(best))
        assertFalse(starGroup.contains(starredSlow))
        assertTrue(unstarGroup.contains(starredSlow))
        assertFalse(unstarGroup.contains(best))
    }

    @Test
    fun followedModeHasNoStarSection() {
        val l = "https://www.whatnot.com/user/fast"
        repeat(3) { StreamStats.recordRepost(l, 6_000L) }
        val pool = listOf(Streams.Entry(l, false, "fast"))
        val text = HostBook.report(pool, pool, { it }, emptyList(), followedMode = true)
        assertFalse(text.contains("WHO TO STAR"))
        assertTrue(text.contains("KEEP"))
    }
}
