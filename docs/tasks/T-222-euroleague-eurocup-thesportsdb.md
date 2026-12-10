# T-222 – EuroLeague and EuroCup in the sports area (TheSportsDB)

## Goal
Requested by the fork owner (10 Dec 2026): show EuroLeague and EuroCup in the sports area with TheSportsDB as the source. Team names only, no logos or badges. Wanted: top scorers, fixtures and the league table.

## Findings (before the change)
- The sports area reads only ESPN. ESPN has a EuroLeague entry (`basketball/euroleague`) but no games in it (checked by the fork owner on 9 Dec 2026).
- TheSportsDB league IDs: EuroLeague 4546, EuroCup 4547 (thesportsdb.com/league/4546, /4547). Season name "2026-2027".
- TheSportsDB API v1 (thesportsdb.com/docs_api_guide, read 10 Dec 2026): `eventsseason.php` (free key: 15 results, premium: 3000), `eventsday.php` (free: 3), `lookuptable.php` only for featured soccer leagues, free key `123`, 30 calls a minute. There is **no top scorer or player leader endpoint**; the league stats page of TheSportsDB has none either.

## Decision
- Fixtures and results from TheSportsDB. With an own key: the whole season in one call (cached 10 min) and filtered by day. Without: `eventsday.php` per day with the public test key (few games).
- Table calculated from the finished games of the season (wins, then losses, then point difference, then name). Head-to-head tie-breaks are not applied. Only with an own key, since the free key returns too few games for a correct table.
- Top scorers: not possible with TheSportsDB; no tab is shown. Not built.
- Team names only: `Team.logo` null, no abbreviation, no ID (so the ESPN team and player pages are never opened).
- Both leagues start switched off (like the other extra competitions), also on existing installs (`seed` 2 in `ipvio_sportleagues`).
- Own key: new field in Settings > API keys, stored as `thesportsdb` in `ipvio_keys` (travels with the encrypted sync backup like the other keys; existing keys untouched). Not on the phone keys page.

## Changed files
- `SportTsdbLogic.kt` (new, pure): season, day format, key fallback, event parsing, state, table.
- `SportTsdb.kt` (new): calls, cache, conversion to `SportData.Game` and `SportStandings.Group`.
- `SportData.kt`: `League.tsdb` / `fromTsdb`, the two leagues, `loadTsdb`, `seed` 2.
- `SportLeague.kt`: standings from `SportTsdb`; no leaders, team, player or news calls for these leagues; Teams tab without them; League Center notes and empty text.
- `SportMatch.kt`, `SportTable.kt`: no ESPN call for these leagues.
- `Config.kt`: `TSDB_KEY`, `saveTsdb`, `KeyCheck.theSportsDb`. `SettingsHub.kt`: key field.
- `DictT222.kt` (new), `Lang.kt`: 6 new texts in all 16 app languages (assistant draft, native review open).
- Test: `SportTsdbLogicTest.kt`.

## Acceptance criteria
1. Switched on, EuroLeague and EuroCup games show in the sports area with team names and no logos.
2. Their League Center shows fixtures and results; with an own key also a table.
3. No ESPN address is called for these leagues.
4. Existing leagues, keys and settings are unchanged.

## Risks
- TheSportsDB answer format, free-key limits and the key check are **unverified** against the live service (blocked here). If the `l` filter of `eventsday.php` does not take the ID, the free key shows no games.
- TheSportsDB data is community-maintained; results can come late or be missing.
- Protected areas: SharedPreferences names unchanged; new key `thesportsdb` in `ipvio_keys` and value 2 of `seed` in `ipvio_sportleagues` (CLAUDE.md section 5/6: secrets handling, needs the maintainer's approval before upstream).

## Documentation
Register B-221, TESTING T50, CHANGELOG, ARCHITECTURE (external systems), DIAGRAMS, FEATURES.

## Test results
- `SportTsdbLogicTest` 13/13 passed with kotlinc 2.0.21 (no Gradle).
- Kotlin syntax of the changed files checked with kotlinc (no syntax errors; full compile needs Android, left to CI).
- behaviour-check: 0 missing. protected-check: no change in protected identifiers. ui-check: 0 over baseline. pre-release-check: no finding for the new texts.
- Device test: not run.

## Status
Implemented, not device tested. Pull request in the fork for review.
