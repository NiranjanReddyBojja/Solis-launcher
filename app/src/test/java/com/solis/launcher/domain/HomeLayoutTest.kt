package com.solis.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLayoutTest {

    private val maps = AppEntry("Maps", "com.maps", "com.maps.Main")
    private val mapsId = HomeLayout.appId(maps)

    @Test
    fun neverSavedMeansTheFiveEssentials() {
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(null))
        assertEquals(5, HomeLayout.DEFAULT.size)
    }

    @Test
    fun emptyStringMeansTheUserClearedHome() {
        assertTrue(HomeLayout.decode("").isEmpty())
    }

    @Test
    fun encodeDecodeRoundTrips() {
        val ids = HomeLayout.DEFAULT + mapsId
        assertEquals(ids, HomeLayout.decode(HomeLayout.encode(ids)))
    }

    @Test
    fun decodeDropsGarbageDuplicatesAndOverflow() {
        val raw = HomeLayout.encode(listOf("junk", "e:NOPE", mapsId, mapsId) + (1..10).map { "a:p$it/A" })
        val ids = HomeLayout.decode(raw)
        assertEquals(HomeLayout.MAX_ITEMS, ids.size)
        assertEquals(mapsId, ids.first())
    }

    @Test
    fun addIgnoresDuplicatesAndRespectsTheCap() {
        val once = HomeLayout.add(HomeLayout.DEFAULT, mapsId)
        assertEquals(once, HomeLayout.add(once, mapsId))
        val full = (1..HomeLayout.MAX_ITEMS).map { "a:p$it/A" }
        assertEquals(full, HomeLayout.add(full, mapsId))
    }

    @Test
    fun moveIsClamped() {
        val ids = listOf("e:PHONE", "e:MESSAGES", mapsId)
        assertEquals(listOf(mapsId, "e:PHONE", "e:MESSAGES"), HomeLayout.move(ids, mapsId, -5))
        assertEquals(listOf("e:MESSAGES", "e:PHONE", mapsId), HomeLayout.move(ids, "e:PHONE", 1))
        assertEquals(ids, HomeLayout.move(ids, mapsId, 1))
        assertEquals(ids, HomeLayout.move(ids, "missing", 1))
    }

    @Test
    fun forgetPackageRemovesOnlyThatApp() {
        val ids = listOf("e:PHONE", mapsId, "a:com.mapsplus/X")
        assertEquals(listOf("e:PHONE", "a:com.mapsplus/X"), HomeLayout.forgetPackage(ids, "com.maps"))
    }

    @Test
    fun idsAreParsedBack() {
        assertEquals("PHONE", HomeLayout.essentialName("e:PHONE"))
        assertNull(HomeLayout.essentialName(mapsId))
        assertEquals(maps.key, HomeLayout.appKey(mapsId))
        assertNull(HomeLayout.appKey("e:PHONE"))
    }
}
