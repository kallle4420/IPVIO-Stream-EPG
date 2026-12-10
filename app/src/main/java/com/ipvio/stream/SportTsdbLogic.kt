package com.ipvio.stream

import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone

/**
 * T-222: reading TheSportsDB (thesportsdb.com, API v1) for EuroLeague and EuroCup in the sports area.
 * Pure logic, no Android imports, covered by JVM tests (`SportTsdbLogicTest`).
 *
 * Only team names are read; the badge and logo fields of the answer are ignored on purpose.
 * TheSportsDB has no league table for basketball and no top scorer list, so the table is
 * calculated here from the finished games of the season (wins first). Head-to-head tie-breaks are not applied.
 */
object SportTsdbLogic {
    /** League IDs at TheSportsDB (thesportsdb.com/league/4546 and /4547). */
    const val EUROLEAGUE = "4546"
    const val EUROCUP = "4547"

    /** Public test key of TheSportsDB (documented on thesportsdb.com/docs_api_guide). Very few results per call. */
    const val FREE_KEY = "123"

    /** A game is treated as finished this long after its start when the answer has scores but no clear status. */
    const val GAME_SPAN_SEC = 3L * 3600

    class Event(
        val id: String, val leagueId: String, val home: String, val away: String, val homeId: String, val awayId: String,
        val homeScore: Int?, val awayScore: Int?, val start: Long, val status: String, val postponed: Boolean, val round: Int, val venue: String
    )

    class Row(val teamId: String, val name: String, val played: Int, val wins: Int, val losses: Int, val pointsFor: Int, val pointsAgainst: Int) {
        val diff: Int get() = pointsFor - pointsAgainst
    }

    /** Season name as TheSportsDB writes it ("2026-2027"). A basketball season starts in autumn: from August on, the new one. */
    fun season(nowMs: Long, tz: TimeZone = TimeZone.getTimeZone("UTC")): String {
        val c = Calendar.getInstance(tz)
        c.timeInMillis = nowMs
        val y = c.get(Calendar.YEAR)
        val first = if (c.get(Calendar.MONTH) >= Calendar.AUGUST) y else y - 1
        return "$first-${first + 1}"
    }

    /** yyyyMMdd (as used by the sports area) to yyyy-MM-dd (as TheSportsDB expects it); null for anything else. */
    fun isoDay(ymd: String): String? =
        if (ymd.length == 8 && ymd.all { it.isDigit() }) ymd.substring(0, 4) + "-" + ymd.substring(4, 6) + "-" + ymd.substring(6, 8) else null

    /** Only letters and digits, at most 64 (a key must never put other characters into the address). Empty = free key. */
    fun keyOrFree(own: String): String = own.filter { it.isLetterOrDigit() }.take(64).ifEmpty { FREE_KEY }

    private fun str(o: JSONObject, k: String): String = if (o.isNull(k)) "" else o.optString(k, "").trim()

    private fun score(o: JSONObject, k: String): Int? = str(o, k).toIntOrNull()

    /** Start in seconds (UTC). strTimestamp ("2026-12-09T19:45:00", sometimes with "+00:00"), else dateEvent + strTime. 0 = unknown. */
    fun startOf(o: JSONObject): Long {
        val ts = str(o, "strTimestamp")
        if (ts.length >= 19) parseUtc(ts.substring(0, 19))?.let { return it }
        val d = str(o, "dateEvent")
        if (d.length == 10) {
            val t = str(o, "strTime").take(8)
            val time = if (t.length == 8 && t[2] == ':') t else if (t.length >= 5 && t[2] == ':') t.take(5) + ":00" else "00:00:00"
            parseUtc(d + "T" + time)?.let { return it }
        }
        return 0L
    }

    private fun parseUtc(s: String): Long? {
        // yyyy-MM-ddTHH:mm:ss, read by hand (no SimpleDateFormat, which is not thread safe)
        if (s.length != 19 || s[4] != '-' || s[7] != '-' || s[10] != 'T' || s[13] != ':' || s[16] != ':') return null
        val y = s.substring(0, 4).toIntOrNull() ?: return null
        val mo = s.substring(5, 7).toIntOrNull() ?: return null
        val d = s.substring(8, 10).toIntOrNull() ?: return null
        val h = s.substring(11, 13).toIntOrNull() ?: return null
        val mi = s.substring(14, 16).toIntOrNull() ?: return null
        val se = s.substring(17, 19).toIntOrNull() ?: return null
        if (mo !in 1..12 || d !in 1..31 || h !in 0..23 || mi !in 0..59 || se !in 0..59) return null
        val c = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        c.clear()
        c.set(y, mo - 1, d, h, mi, se)
        return c.timeInMillis / 1000
    }

    /** Reads the "events" list of eventsseason.php or eventsday.php. Entries without both team names are skipped. */
    fun parseEvents(json: String): List<Event> {
        val o = try { JSONObject(json) } catch (_: Exception) { return emptyList() }
        val a = o.optJSONArray("events") ?: return emptyList()
        val out = ArrayList<Event>()
        for (i in 0 until a.length()) {
            val e = a.optJSONObject(i) ?: continue
            val home = str(e, "strHomeTeam")
            val away = str(e, "strAwayTeam")
            if (home.isEmpty() || away.isEmpty()) continue
            out.add(Event(
                str(e, "idEvent").ifEmpty { "$i" }, str(e, "idLeague"), home, away, str(e, "idHomeTeam"), str(e, "idAwayTeam"),
                score(e, "intHomeScore"), score(e, "intAwayScore"), startOf(e), str(e, "strStatus"),
                str(e, "strPostponed").equals("yes", true), str(e, "intRound").toIntOrNull() ?: 0, str(e, "strVenue")
            ))
        }
        return out
    }

    private val FINISHED = setOf("ft", "aot", "aet", "match finished", "finished", "after over time", "after overtime", "final")
    private val LIVE = setOf("q1", "q2", "q3", "q4", "ot", "ht", "bt", "1h", "2h", "live", "in progress", "half time", "halftime")
    private val POSTPONED = setOf("postponed", "pst", "delayed")
    private val CANCELLED = setOf("cancelled", "canceled", "canc", "abandoned", "aban")

    /** 0 = not started, 1 = running, 2 = finished (same meaning as SportData.Game.state). */
    fun state(e: Event, nowSec: Long): Int {
        val s = e.status.lowercase()
        val scored = e.homeScore != null && e.awayScore != null
        return when {
            s in FINISHED -> 2
            s in LIVE -> 1
            s in POSTPONED || s in CANCELLED || e.postponed -> 0
            scored && e.start > 0 && nowSec >= e.start + GAME_SPAN_SEC -> 2
            scored && e.start > 0 && nowSec >= e.start -> 1
            else -> 0
        }
    }

    /** Status name in the form the sports area understands (ESPN style) for postponed and cancelled games; else empty. */
    fun statusName(e: Event): String {
        val s = e.status.lowercase()
        return when {
            s in CANCELLED -> "STATUS_CANCELED"
            s in POSTPONED || e.postponed -> "STATUS_POSTPONED"
            else -> ""
        }
    }

    /** Short live detail ("Q3", "OT", "HT"); empty when not running. */
    fun liveDetail(e: Event): String = if (e.status.lowercase() in LIVE) e.status.uppercase() else ""

    /**
     * League table from the finished games: games, wins, losses, points for and against.
     * Order: most wins, then fewest losses, then point difference, then name. Games of other leagues are left out.
     */
    fun table(events: List<Event>, leagueId: String, nowSec: Long): List<Row> {
        class Acc(val id: String, val name: String) { var w = 0; var l = 0; var pf = 0; var pa = 0 }
        val acc = LinkedHashMap<String, Acc>()
        fun of(id: String, name: String): Acc = acc.getOrPut(id.ifEmpty { name }) { Acc(id, name) }
        for (e in events) {
            if (leagueId.isNotEmpty() && e.leagueId.isNotEmpty() && e.leagueId != leagueId) continue
            val h = e.homeScore ?: continue
            val a = e.awayScore ?: continue
            if (h == a || state(e, nowSec) != 2) continue
            val home = of(e.homeId, e.home)
            val away = of(e.awayId, e.away)
            home.pf += h; home.pa += a; away.pf += a; away.pa += h
            if (h > a) { home.w++; away.l++ } else { away.w++; home.l++ }
        }
        return acc.values.map { Row(it.id, it.name, it.w + it.l, it.w, it.l, it.pf, it.pa) }
            .sortedWith(compareByDescending<Row> { it.wins }.thenBy { it.losses }.thenByDescending { it.diff }.thenBy { it.name.lowercase() })
    }

    /** "+12", "-3", "0" for the point difference column. */
    fun signed(n: Int): String = if (n > 0) "+$n" else n.toString()
}
