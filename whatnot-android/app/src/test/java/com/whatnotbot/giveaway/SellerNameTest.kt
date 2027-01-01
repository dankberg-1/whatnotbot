package com.whatnotbot.giveaway

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SellerNameTest {

    @Test
    fun acceptsHandlesAndShortDisplayNames() {
        for (name in listOf(
            "wethehobby", "teescardsandcollectables", "wethehobby_galaxy", "cce_breakz",
            "Cardboard 47", "Backyard Rips", "Joe Hollywood Show", "backyardbreaks"
        )) {
            assertTrue("should accept '$name'", Streams.isSellerName(name))
        }
    }

    @Test
    fun rejectsPromoBannersAndLabels() {
        for (junk in listOf(
            "This seller offers Weekly Bundling",   // the banner that got stored as a host
            "Search Whatnot",
            "Free Shipping",
            "Customer Support Email: help@x.com",
            "\$1 Starts, Case Breaks, Raw Cards",
            "NEW YEARS DAY W/ MIGGS!",
            "363.6K Followers • 1.1K Following",
            "1,189 Entries",
            ""
        )) {
            assertFalse("should reject '$junk'", Streams.isSellerName(junk))
        }
    }
}
