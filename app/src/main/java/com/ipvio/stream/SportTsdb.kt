package com.ipvio.stream

import okhttp3.Request

/**
 * T-222: EuroLeague and EuroCup from TheSportsDB (API v1). Second source of the sports area next to ESPN; used only for
 * leagues with [SportData.League.tsdb] set. Team names only: no logos or badges are read or shown.
 *
 * With an own key (Settings > API keys) the whole season is loaded in one call and filtered by day; the league table is
 * calculated from it ([SportTsdbLogic.table]). Without an own key the public test key is used, which returns only a few
 * games per day ([SportTsdbLogic.FREE_KEY], limits per thesportsdb.com/docs_api_guide); then no table is shown.
 * TheSportsDB has no top scorer list, so the League Center shows no top scorer tab for these leagues.
 * Calls run on the IO dispatcher of the callers (SportData, SportStandings).
 */
object SportTsdb {
    private const val BASE = "https://www.thesportsdb.com/api/v1/json/"
    /** The season list changes slowly; at most one call per league every 10 minutes (free limit 30 calls a minute). */
    private const val SEASON_MAX_AGE_MS = 600_000L

    private val seasonCache = HashMap<String, Pair<Long, List<SportTsdbLogic.Event>>>()

    fun ownKey(): Boolean = Config.TSDB_KEY.isNotEmpty()

    private fun get(path: String): String? = try {
        val url = BASE + SportTsdbLogic.keyOrFree(Config.TSDB_KEY) + "/" + path
        val req = Request.Builder().url(url).header("User-Agent", "IPVIO-Stream").build()
        Net.withTimeouts(8, 12).newCall(req).execute().use { r ->
            if (r.isSuccessful) r.body?.string().orEmpty() else { SportData.lastError = "HTTP " + r.code; null }
        }
    } catch (e: Exception) { SportData.lastError = e.javaClass.simpleName; null }

    /** All games of the current season (own key only). null = not reachable; then the last list is kept if there is one. */
    private fun season(l: SportData.League): List<SportTsdbLogic.Event>? {
        val now = System.currentTimeMillis()
        val hit = synchronized(seasonCache) { seasonCache[l.tsdb] }
        if (hit != null && now - hit.first < SEASON_MAX_AGE_MS) return hit.second
        val s = SportTsdbLogic.season(now, General.zone())
        val body = get("eventsseason.php?id=" + l.tsdb + "&s=" + s) ?: return hit?.second
        val list = SportTsdbLogic.parseEvents(body).filter { it.leagueId.isEmpty() || it.leagueId == l.tsdb }
        synchronized(seasonCache) { seasonCache[l.tsdb] = now to list }
        return list
    }

    /** Games of [l] on day [ymd] (yyyyMMdd) as sports area games. null = the source could not be reached. */
    fun day(l: SportData.League, ymd: String): List<SportData.Game>? {
        val nowSec = System.currentTimeMillis() / 1000
        val events: List<SportTsdbLogic.Event> = if (ownKey()) {
            val all = season(l) ?: return null
            all.filter { e -> e.start > 0 && SportData.onDay(toGame(e, l, nowSec), ymd, General.zone()) }
        } else {
            val iso = SportTsdbLogic.isoDay(ymd) ?: return emptyList()
            val body = get("eventsday.php?d=$iso&l=" + l.tsdb) ?: return null
            SportTsdbLogic.parseEvents(body).filter { it.leagueId.isEmpty() || it.leagueId == l.tsdb }
        }
        return events.map { toGame(it, l, nowSec) }
    }

    /** League table calculated from the season's results; empty without an own key or before the first finished game. */
    fun standings(l: SportData.League): List<SportStandings.Group> {
        if (!ownKey()) return emptyList()
        val rows = SportTsdbLogic.table(season(l).orEmpty(), l.tsdb, System.currentTimeMillis() / 1000)
        if (rows.isEmpty()) return emptyList()
        return listOf(SportStandings.Group("", listOf("Sp", "S", "N", "+/-"), rows.mapIndexed { i, r ->
            SportStandings.Row(team(r.name, null, false), (i + 1).toString(),
                listOf(r.played.toString(), r.wins.toString(), r.losses.toString(), SportTsdbLogic.signed(r.diff)))
        }))
    }

    /**
     * A team with name only: no logo, no abbreviation, and no ID, so the ESPN team and player pages are never opened for it.
     * Favorites still work, they are keyed by the name.
     */
    private fun team(name: String, score: Int?, winner: Boolean) = SportData.Team(name, name, "", null, score?.toString(), winner)

    private fun toGame(e: SportTsdbLogic.Event, l: SportData.League, nowSec: Long): SportData.Game {
        val st = SportTsdbLogic.state(e, nowSec)
        val h = if (st == 0) null else e.homeScore
        val a = if (st == 0) null else e.awayScore
        val homeWon = st == 2 && h != null && a != null && h > a
        val awayWon = st == 2 && h != null && a != null && a > h
        return SportData.Game(
            e.id, l.name, l.catName, e.start, st, SportTsdbLogic.liveDetail(e),
            team(e.home, h, homeWon), team(e.away, a, awayWon),
            statusName = SportTsdbLogic.statusName(e), venue = e.venue
        )
    }
}
