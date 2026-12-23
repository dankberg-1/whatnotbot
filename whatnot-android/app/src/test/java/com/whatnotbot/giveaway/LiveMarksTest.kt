package com.whatnotbot.giveaway

import org.junit.Assert.assertEquals
import org.junit.Test

/** Tiles at the positions Whatnot drew them on a 1080x2340 phone, from a bot log. */
class LiveMarksTest {
    private fun label(t: String, l: Int, top: Int, r: Int, b: Int) = FollowedHosts.Label(t, l, top, r, b)
    private fun marks(vararg l: FollowedHosts.Label) =
        FollowedHosts.INSTANCE.liveMarks(l.toList(), 1080, 2340).map { l[it].text }

    private val seller = label("debutsports_", 116, 1473, 332, 1512)

    @Test
    fun bookmarkCountOfAnUpcomingShowIsNotLive() {
        val upcoming = arrayOf(seller, label("Saturday", 74, 1572, 206, 1611), label("3:27 a.m.", 74, 1616, 207, 1655),
            label("Bookmark", 424, 1572, 487, 1635), label("14", 440, 1640, 472, 1673),
            // The second show's seller name is what the first one's bookmark count was matched to.
            label("debutsports_", 635, 1473, 851, 1512), label("Bookmark", 943, 1572, 1006, 1635), label("14", 959, 1640, 991, 1673))
        assertEquals(emptyList<String>(), marks(*upcoming))
    }

    @Test
    fun liveTilesStillFound() {
        assertEquals(listOf("Live • 153"), marks(seller, label("Live • 153", 85, 1576, 208, 1609)))
        assertEquals(listOf("153"), marks(seller, label("153", 85, 1576, 140, 1609)))
    }
}
