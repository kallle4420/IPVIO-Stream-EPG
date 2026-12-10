# T-155 Premium home screen: fixed hero and Live TV hero with live video

Status: **implemented, step 1 (fixed hero, Live TV hero)**. Plan approved by the fork owner on 10 Dec 2026 with the
live picture option "preview player + full screen". Not compiled with Gradle, not device tested.
The ID may need renumbering before an upstream PR.

## Goal

A streaming-service home screen: one hero area at a fixed place under the navigation, whose content follows the
selected section and title. In Live TV the hero splits into channel info (left) and the live picture of the
selected channel (right). All colours from the existing theme (`Look`, `DS`, `Tok`, `Accent1`); no fixed colours.

## Inventory of the navigation (must stay unchanged)

The navigation is the `Sidebar` (`Sidebar.kt`), shown left, right or at the top (`SidebarPrefs`, prefs `ipvio_side`,
keys `pos`, `labels`). Entries come from `AppSettings.menuOrder` / `menuHidden` (Settings > Menu), labels from
`MENU_LABELS` (`Store.kt`), ids from `MenuLogic`. Every entry calls `MainActivity.goTab(id)`:

| Entry (English label) | id | Target |
|---|---|---|
| Home | 0 | `HomeScreen` tab 0 (hero slideshow, quick tiles, rows from `HomeLayout`) |
| Movies | 1 | `HomeScreen` tab 1; with General > "Movies and series straight to the categories" its categories screen |
| Series | 2 | `HomeScreen` tab 2; same categories rule |
| Live TV | 3 | `HomeScreen` -> `LiveTab` (categories, channel list, now-playing panel, backdrop) |
| Search | 4 | `SearchScreen` (hidden in the menu by default; the search field in `HeaderBar` opens the same tab 4) |
| Settings | 5 | `SettingsHub` |
| EPG | 6 | not a screen: `openEpg()` starts the last channel and opens the TV guide in the player (hidden by default) |
| Favorites | 7 | `HomeScreen` tab 7 |
| My list | 8 | `HomeScreen` tab 8 |
| History | 9 | `HomeScreen` tab 9 |
| Sports | 10 | `SportHub` |
| Downloads | 11 | `DownloadsTab` (only when a download exists) |
| Phone search | - | `RemoteUi.show = true` (QR card) |

Header (`HeaderBar`, top of Home/Movies/Series): search field -> tab 4; Movies/Series tabs (All, Newly added,
Top rated, Categories, imported lists); playlist switch (several playlists); clock; bell (update, new episodes,
reminders); profile circle -> profile picker (several profiles) or Settings > Profiles.

Back: tab 0 with "confirm exit" asks before leaving; other screens return as today.

## What exists already (reused, not rebuilt)

- Hero slideshow with Play / More info / My list (`HomeScreen.Hero`, `General.heroSec`).
- Billboard (`Billboard.kt`, `BillboardLogic`): the focused card's title, meta, description and backdrop at the top,
  trailer on Home, muted live preview for live cards (`LivePreview.kt`, T-104).
- Continue watching (`ResumeRow`, `WatchStore`, `Entry.pos`) with resume from the stored position.
- Detail page with seasons, episodes, cast, trailer (`DetailScreen.kt`); search (`SearchScreen.kt`).
- Meta: TMDB backdrop/poster/genre/year, `Meta.imdbRating` (only when filled by the rating source), age rating.
- Theme: `Look` (accent, background, ready designs), tokens `DS` / `Tok`.

## Gaps against the request and the plan

1. **Fixed hero (Home, Movies, Series).** Today the hero is the first LazyColumn item and scrolls away; the
   billboard takes over the top while a card has focus. Plan: one `PersistentHero` box of fixed height above the
   rows (rows scroll in the area below it). Content = focused card (billboard data) or the slideshow item.
   New View setting "Fixed hero" so the current layout stays available. Files: `HomeScreen.kt`, new
   `PersistentHero.kt`, `General.kt` (new key, new pref, no rename), `ViewSettings.kt`, dictionaries.
2. **Live TV hero.** New `HeroLiveTVView`: left logo, name, current show, time, progress, next show (from
   `Xmltv`/`LiveNow`, as `LiveNowPanel` does); right the picture of the selected channel. Recommended: reuse
   `LivePreview` (own small ExoPlayer, starts after a rest on the channel) with a sound on/off button; "Fullscreen"
   / OK opens the existing `PlayerScreen` (which stops the preview first: one provider connection). No change to
   `PlayerScreen.kt`. The Live TV lists stay below the hero.
3. **Cards.** Focus scale already exists; add year and rating line on `MovieCard`/`SeriesCard`, progress and
   remaining time on Continue watching, LIVE badge and progress on `LiveChannelCard`. Mouse/touch: hover maps to
   the same focus state.
4. **Navigation, top position.** Restyle only the `SidebarPrefs.TOP` bar (logo, active entry as an accent pill).
   Same entries, same order, same `goTab` calls. Left/right positions untouched.

## Not possible or limited with the current data

- IMDb rating only when the rating source fills `imdbRating`; otherwise the TMDB value is shown with its own label.
- Age rating only where TMDB has one for the country.
- "Trending" needs TMDB trending (`Trending.kt`); without TMDB data the row is not shown.
- Live hero picture: one connection per login at many providers; the preview stops before full screen. Playback
  controls in the hero are limited to sound, full screen and channel up/down; seeking/timeshift stay in the player.
- No Gradle here: changes can only be checked by CI (`build.yml`) and on the device.

## Acceptance criteria

- Every entry of the table above opens the same target as before (device test per entry).
- Hero keeps position and height while rows scroll, in Home, Movies, Series and Live TV.
- Live TV: changing the channel changes the picture and the info; Fullscreen opens the normal player.
- All new colours come from `Look`/`DS`/`Tok`; `.claude/scripts/ui-check.sh` reports no new deviation.
- `behaviour-check.sh` passes; new behaviour register entry.

## Risks

- Focus handling of `HomeScreen` (PivotSpec, billboard clipping, `ContentFocus`) is delicate; regressions in the
  category memory are possible (see register B-entries). Mitigation: setting off = today's layout.
- Memory on Fire TV sticks: a second decoder for the live hero. Mitigation: `DevicePerf.reduceVisuals` keeps it off.

## Done in step 1

- `HeroLogic.kt` (pure rules), `PersistentHero.kt` (`PersistentHero`, `HeroMovieView`, `HeroLiveTVView`, `HeroSound`).
- `HomeScreen.kt`: with the setting on, the hero is drawn above the row list (fixed height `HeroLogic.heightDp`);
  the scrolling hero item and the full-screen billboard are not used then. `LiveTab` gets the same height.
- `LiveTab.kt`: Live TV hero at the top; the backdrop and the right "what is on now" column are not drawn then
  (the column stays for the channel search keyboard). Live start page cards report the focus to the hero.
- `LivePreview.kt`: optional sound (`sound` parameter); default muted as before.
- `General.kt` (`fixed_hero`, default on), `ViewSettings.kt` (switch), `DictT155.kt` + `Lang.kt`.
- Step 1b (asked by the fork owner): trailer of a focused title in the hero (`TrailerPreview` at the right of the
  hero, `holeBackground` on the hero box); `CardMetaFooter` (year and rating) on `RowPosterCard`; minutes left on
  Continue watching cards (`HeroLogic.remainingMin`, key `noch {#0} Min`).
- Not done (open): navigation bar restyle of the top position.

## Known limits

- From the Live TV channel list Up/Down wrap around (#107), so the hero buttons are reached with the remote from the
  Live TV start page rows; OK on a channel opens the player as before. Mouse and touch reach them everywhere.

## Test results

- `HeroLogicTest` (9 tests after step 1b): passed with kotlinc 2.0.21 and JUnit 4.13.2 on 10 Dec 2026.
- `behaviour-check.sh`: 320 markers, 0 missing. `ui-check.sh`: 0 entries over baseline. `protected-check.sh`: no change.
- Gradle build: only in CI (`build.yml`). Device: not tested.
