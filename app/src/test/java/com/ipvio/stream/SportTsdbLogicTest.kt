package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class SportTsdbLogicTest {
    private val utc = TimeZone.getTimeZone("UTC")

    // 2026-12-09T19:45:00Z
    private val start = 1_796_845_500L

    private fun ev(
        home: String, away: String, hs: String?, as_: String?, status: String = "FT",
        ts: String = "2026-12-09T19:45:00", league: String = "4546", postponed: String = "no"
    ): String = """{"idEvent":"${home.hashCode()}","idLeague":"$league","strHomeTeam":"$home","strAwayTeam":"$away",
        "idHomeTeam":"h$home","idAwayTeam":"h$away","intHomeScore":${hs?.let { "\"$it\"" } ?: "null"},"intAwayScore":${as_?.let { "\"$it\"" } ?: "null"},
        "strTimestamp":"$ts","dateEvent":"2026-12-09","strTime":"19:45:00","strStatus":"$status","strPostponed":"$postponed",
        "intRound":"15","strVenue":"Arena","strHomeTeamBadge":"https://example.invalid/badge.png"}"""

    private fun events(vararg e: String) = SportTsdbLogic.parseEvents("""{"events":[${e.joinToString(",")}]}""")

    @Test fun seasonStartsInAugust() {
        assertEquals("2026-2027", SportTsdbLogic.season(start * 1000, utc))
        // 10 Jun 2027 still belongs to the season that began in 2026
        assertEquals("2026-2027", SportTsdbLogic.season(1_812_585_600_000L, utc))
        // 1 Aug 2027 starts the next one
        assertEquals("2027-2028", SportTsdbLogic.season(1_817_078_400_000L, utc))
    }

    @Test fun isoDayConvertsOnlyEightDigits() {
        assertEquals("2026-12-09", SportTsdbLogic.isoDay("20261209"))
        assertNull(SportTsdbLogic.isoDay("2026-12-09"))
        assertNull(SportTsdbLogic.isoDay("2026120x"))
    }

    @Test fun keyFallsBackToFreeKeyAndDropsOtherCharacters() {
        assertEquals("123", SportTsdbLogic.keyOrFree(""))
        assertEquals("123", SportTsdbLogic.keyOrFree(" /?& "))
        assertEquals("abc123", SportTsdbLogic.keyOrFree("abc/123"))
    }

    @Test fun parsesNamesScoresAndStartButNoBadges() {
        val e = events(ev("Real Madrid", "Olympiacos", "88", "80")).single()
        assertEquals("Real Madrid", e.home)
        assertEquals("Olympiacos", e.away)
        assertEquals(88, e.homeScore)
        assertEquals(80, e.awayScore)
        assertEquals(start, e.start)
        assertEquals(15, e.round)
        assertEquals("4546", e.leagueId)
    }

    @Test fun startFallsBackToDateAndTime() {
        val e = events(ev("A", "B", null, null, "NS", ts = "")).single()
        assertEquals(start, e.start)
    }

    @Test fun timestampWithOffsetIsRead() {
        val e = events(ev("A", "B", null, null, "NS", ts = "2026-12-09T19:45:00+00:00")).single()
        assertEquals(start, e.start)
    }

    @Test fun entriesWithoutBothNamesAndBadJsonAreSkipped() {
        assertEquals(0, events(ev("A", "", null, null)).size)
        assertEquals(0, SportTsdbLogic.parseEvents("not json").size)
        assertEquals(0, SportTsdbLogic.parseEvents("""{"events":null}""").size)
    }

    @Test fun stateFromStatusAndFromTime() {
        val ft = events(ev("A", "B", "80", "70", "FT")).single()
        assertEquals(2, SportTsdbLogic.state(ft, start))
        val q3 = events(ev("A", "B", "50", "48", "Q3")).single()
        assertEquals(1, SportTsdbLogic.state(q3, start + 3600))
        assertEquals("Q3", SportTsdbLogic.liveDetail(q3))
        val ns = events(ev("A", "B", null, null, "NS")).single()
        assertEquals(0, SportTsdbLogic.state(ns, start + 10 * 3600))
        // Scores but an unknown status: running during the game span, finished after it
        val unknown = events(ev("A", "B", "60", "55", "")).single()
        assertEquals(1, SportTsdbLogic.state(unknown, start + 600))
        assertEquals(2, SportTsdbLogic.state(unknown, start + SportTsdbLogic.GAME_SPAN_SEC))
        assertEquals(0, SportTsdbLogic.state(unknown, start - 60))
    }

    @Test fun postponedAndCancelledGetAStatusName() {
        val p = events(ev("A", "B", null, null, "Postponed")).single()
        assertEquals("STATUS_POSTPONED", SportTsdbLogic.statusName(p))
        assertEquals(0, SportTsdbLogic.state(p, start + 10 * 3600))
        val flag = events(ev("A", "B", null, null, "NS", postponed = "yes")).single()
        assertEquals("STATUS_POSTPONED", SportTsdbLogic.statusName(flag))
        val c = events(ev("A", "B", null, null, "Cancelled")).single()
        assertEquals("STATUS_CANCELED", SportTsdbLogic.statusName(c))
        assertEquals("", SportTsdbLogic.statusName(events(ev("A", "B", "1", "0")).single()))
    }

    @Test fun tableCountsOnlyFinishedGamesOfTheLeague() {
        val list = events(
            ev("Alpha", "Beta", "90", "80"),
            ev("Gamma", "Alpha", "70", "75"),
            ev("Beta", "Gamma", "85", "84"),
            ev("Beta", "Alpha", null, null, "NS"),
            ev("Alpha", "Delta", "99", "50", league = "4547")
        )
        val t = SportTsdbLogic.table(list, "4546", start + 10 * 3600)
        assertEquals(listOf("Alpha", "Beta", "Gamma"), t.map { it.name })
        val a = t[0]
        assertEquals(2, a.played); assertEquals(2, a.wins); assertEquals(0, a.losses)
        assertEquals(165, a.pointsFor); assertEquals(150, a.pointsAgainst); assertEquals(15, a.diff)
        assertFalse(t.any { it.name == "Delta" })
    }

    @Test fun tableOrdersByWinsThenLossesThenDifference() {
        val list = events(
            ev("A", "B", "100", "60"),
            ev("C", "D", "81", "80"),
            ev("B", "D", "70", "60")
        )
        val t = SportTsdbLogic.table(list, "4546", start + 10 * 3600)
        // A, B, C have one win each: B has a loss, so A and C (no loss) first, A by difference (+40 vs +1)
        assertEquals(listOf("A", "C", "B", "D"), t.map { it.name })
    }

    @Test fun tableIgnoresRunningGames() {
        val t = SportTsdbLogic.table(events(ev("A", "B", "40", "30", "Q2")), "4546", start + 1800)
        assertTrue(t.isEmpty())
    }

    @Test fun signedDifference() {
        assertEquals("+12", SportTsdbLogic.signed(12))
        assertEquals("-3", SportTsdbLogic.signed(-3))
        assertEquals("0", SportTsdbLogic.signed(0))
    }
}
