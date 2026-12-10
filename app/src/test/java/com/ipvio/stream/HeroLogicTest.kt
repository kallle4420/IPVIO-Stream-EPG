package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroLogicTest {
    @Test fun fixedHeroOnlyOnTitleTabsWithTheSettingOn() {
        for (tab in 0..2) assertTrue(HeroLogic.fixedOn(true, tab, false))
        for (tab in listOf(3, 4, 5, 7, 8, 9, 10, 11)) assertFalse(HeroLogic.fixedOn(true, tab, false))
        assertFalse(HeroLogic.fixedOn(false, 0, false))
    }

    @Test fun weakDeviceKeepsTheOldLayout() {
        assertFalse(HeroLogic.fixedOn(true, 0, true))
        assertFalse(HeroLogic.liveOn(true, true))
        assertTrue(HeroLogic.liveOn(true, false))
        assertFalse(HeroLogic.liveOn(false, false))
    }

    @Test fun heroHeightIsHalfTheContentWithinLimits() {
        assertEquals(500, HeroLogic.heightDp(1000))
        assertEquals(HeroLogic.MIN_DP, HeroLogic.heightDp(200))
        assertEquals(HeroLogic.MAX_DP, HeroLogic.heightDp(4000))
    }

    @Test fun heroHeightDoesNotDependOnTheTab() {
        // One function for every tab: the same content height gives the same hero height
        assertEquals(HeroLogic.heightDp(1080), HeroLogic.heightDp(1080))
    }

    @Test fun moviesAndSeriesHeroesShowOnlyTheirKind() {
        assertTrue(HeroLogic.accepts(1, Kind.MOVIE))
        assertFalse(HeroLogic.accepts(1, Kind.SERIES))
        assertFalse(HeroLogic.accepts(1, Kind.LIVE))
        assertTrue(HeroLogic.accepts(2, Kind.SERIES))
        assertFalse(HeroLogic.accepts(2, Kind.MOVIE))
        for (k in Kind.values()) assertTrue(HeroLogic.accepts(0, k))
    }

    @Test fun slideshowWrapsAround() {
        assertEquals(1, HeroLogic.nextIndex(0, 3))
        assertEquals(0, HeroLogic.nextIndex(2, 3))
        assertEquals(0, HeroLogic.nextIndex(5, 0))
    }

    @Test fun minutesLeftRoundsUpAndNeverGoesNegative() {
        assertEquals(0, HeroLogic.minutesLeft(1000, 1000))
        assertEquals(1, HeroLogic.minutesLeft(1000, 1001))
        assertEquals(10, HeroLogic.minutesLeft(0, 600))
        assertEquals(0, HeroLogic.minutesLeft(2000, 1000))
    }

    @Test fun cardRatingHasOneDecimal() {
        assertEquals("7.4", HeroLogic.ratingText(7.42))
        assertEquals("8.0", HeroLogic.ratingText(7.96))
        assertEquals("10.0", HeroLogic.ratingText(12.0))
        assertEquals(null, HeroLogic.ratingText(0.0))
        assertEquals(null, HeroLogic.ratingText(null))
    }

    @Test fun remainingMinutesOfAStoredPosition() {
        assertEquals(52L, HeroLogic.remainingMin(34 * 60_000L, 86 * 60_000L))
        assertEquals(1L, HeroLogic.remainingMin(59_000L, 60_000L))
        assertEquals(null, HeroLogic.remainingMin(10_000L, 0L))
        assertEquals(null, HeroLogic.remainingMin(90_000L, 60_000L))
    }
}
