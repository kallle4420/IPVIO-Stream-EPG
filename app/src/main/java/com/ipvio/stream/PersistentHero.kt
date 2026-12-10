package com.ipvio.stream

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/*
 * T-155: fixed hero. One box of constant height right under the navigation. It does not scroll with the rows; only its
 * content changes: the focused title (or the slideshow) on Home, Movies and Series ([HeroMovieView]), a live channel
 * as a two-part view with the channel picture on the right ([HeroLiveTVView]). All colours come from the theme
 * (Look, DS, Tok, Accent1, Bg).
 */

/** Sound of the live picture in the hero (session only; off at every start, so the app never starts loud). */
object HeroSound {
    var on by mutableStateOf(false)
}

/**
 * Fixed hero of Home, Movies and Series. Shows [focused] (the last focused card of this tab, see [HeroLogic.accepts])
 * or, before any card had the focus, the slideshow of [featured]. [header] is drawn at the top inside the hero.
 * [hidden]: the home screen is hidden under a page (no live picture then).
 */
@Composable
fun PersistentHero(
    tab: Int,
    featured: List<Item>,
    focused: State<Item?>,
    heroH: Dp,
    hidden: Boolean,
    header: @Composable (Modifier) -> Unit,
    onOpen: (Item) -> Unit,
    onPlay: (Item) -> Unit
) {
    var idx by remember { mutableIntStateOf(0) }
    val f = focused.value?.takeIf { HeroLogic.accepts(tab, it.kind) }
    // The slideshow runs only while no card was focused on this tab
    LaunchedEffect(featured.size, General.heroSec, f == null) {
        while (f == null && featured.size > 1 && General.heroSec > 0) {
            delay(General.heroSec * 1000L)
            idx = HeroLogic.nextIndex(idx, featured.size)
        }
    }
    val item = f ?: featured.getOrNull(idx.coerceIn(0, (featured.size - 1).coerceAtLeast(0)))
    Box(
        // holeBackground: a trailer plays under the window in the hero (TrailerHole), the background leaves a hole for it
        Modifier.fillMaxWidth().height(heroH).holeBackground(Bg).clipToBounds()
            .onFocusChanged { if (it.hasFocus) Billboard.cardFocus = false }
    ) {
        if (item == null) {
            // No title with a picture yet: calm surface, the header stays usable
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(DS.Overlay1, Bg))))
        } else if (item.kind == Kind.LIVE) {
            HeroLiveTVView(item, live = !hidden, primaryReq = ContentFocus.req, onWatch = onOpen,
                modifier = Modifier.fillMaxSize().padding(top = dpx(72)))
        } else {
            // Trailer (Settings "Trailer on the home screen") only for a focused title, not during the slideshow
            HeroMovieView(item, tab == 0, onOpen, onPlay, Modifier.fillMaxSize(), trailerOn = f != null && General.trailerHome && !hidden)
        }
        header(Modifier.align(Alignment.TopStart))
        if (f == null && featured.size > 1) HeroDots(featured.size, idx, Modifier.align(Alignment.BottomEnd).padding(end = dpx(42), bottom = dpx(22)))
    }
}

/** Small dots of the slideshow (the active one in the accent colour). */
@Composable
private fun HeroDots(count: Int, idx: Int, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(dpx(10)), verticalAlignment = Alignment.CenterVertically) {
        repeat(count.coerceAtMost(10)) { i ->
            Box(
                Modifier.width(dpx(if (i == idx) 28 else 7)).height(dpx(7)).clip(RoundedCornerShape(DS.RadiusPillPercent))
                    .background(if (i == idx) Accent1 else Tok.TextLow)
            )
        }
    }
}

/**
 * Hero content for a movie or series: backdrop filling the hero, faded into the background on the left and at the
 * bottom; title, meta line (year, genre, length or seasons, age rating, IMDb / Rotten Tomatoes / TMDB rating),
 * description and the buttons "Watch now", "More info" and "Add to favorites".
 */
@Composable
fun HeroMovieView(item: Item, home: Boolean, onOpen: (Item) -> Unit, onPlay: (Item) -> Unit, modifier: Modifier = Modifier, trailerOn: Boolean = false) {
    val ctx = LocalContext.current
    val fade = if (Look.motion == 0) 0 else 600
    Box(modifier) {
        Crossfade(item, animationSpec = tween(fade), label = "heroFixedBg") { c ->
            val m = rememberMeta(c)
            val url = m?.backdrop ?: m?.poster?.let { DevicePerfLogic.cardPoster(it, false) }
            // The picture steps aside while the trailer plays (it lies under the window)
            val picMod = Modifier.fillMaxSize().graphicsLayer { alpha = if (TrailerHole.rect != null) 0f else 1f }
            if (url != null) ArtImage(url, null, picMod, contentScale = ContentScale.Crop, alignment = Alignment.TopEnd)
            else ArtPlaceholder(c, picMod, showTitle = false)
        }
        // Trailer of the focused title on the right of the hero, after the delay of TrailerPreview (needs a TMDB key)
        if (trailerOn) {
            val tm = rememberFullMeta(item, rememberMeta(item))
            TrailerPreview(tm?.trailerKey, active = true, trailerLang = tm?.trailerLang,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().aspectRatio(16f / 9f, matchHeightConstraintsFirst = true))
        }
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Bg, 0.3f to Bg.copy(alpha = .88f), 0.55f to Bg.copy(alpha = .35f), 0.75f to Color.Transparent)))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Bg.copy(alpha = .6f), 0.25f to Color.Transparent, 0.7f to Color.Transparent, 1f to Bg)))
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = dpx(48), bottom = dpx(24)).widthIn(max = dpx(820)),
            verticalArrangement = Arrangement.spacedBy(dpx(10))
        ) {
            Crossfade(item, animationSpec = tween(if (Look.motion == 0) 0 else 400), label = "heroFixedText") { c ->
                val m = rememberFullMeta(c, rememberMeta(c))
                Column(verticalArrangement = Arrangement.spacedBy(dpx(8))) {
                    qualityOf(c)?.let { Kicker(it.uppercase()) }
                    val tsz = BillboardLogic.titleSp(c.title.length)
                    Text(
                        raw = true, text = c.title, color = Tok.TextHi, fontSize = spx(tsz), lineHeight = spx(BillboardLogic.titleLineSp(tsz)),
                        fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    HeroMetaLine(c, m, dots = false)
                    m?.overview?.takeIf { it.isNotBlank() }?.let {
                        Text(raw = true, text = TitleText.short(it, 220), color = Tok.TextMid, fontSize = spx(18), lineHeight = spx(26), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(Modifier.padding(top = dpx(8)), horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                HeroButton("Jetzt ansehen", AIcon.Play, true, Modifier.focusRequester(ContentFocus.req), 50) { onPlay(item) }
                HeroButton("Mehr Infos", AIcon.Info, false, Modifier.focusRequester(HeroFocus.second), 50) { onOpen(item) }
                val fav = Library.isFav(item.id)
                HeroButton(if (fav) "Aus Favoriten entfernen" else "Zu Favoriten", if (fav) AIcon.HeartFilled else AIcon.Heart, false, h = 50) {
                    Library.toggleFav(ctx, item.id)
                }
            }
        }
    }
}

/**
 * Live TV hero: on the left the channel logo, name, the show running now with its time, progress and description, the
 * next show and the buttons; on the right the live picture of the channel (the muted preview player, T-104, with the
 * sound switch of [HeroSound]). "Watch live" and "Full screen" open the normal player, which stops the preview first
 * (many providers allow one connection only). [live] = the picture may play.
 */
@Composable
fun HeroLiveTVView(ch: Item, live: Boolean, primaryReq: FocusRequester?, onWatch: (Item) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.padding(start = dpx(48), end = dpx(40), bottom = dpx(18)), horizontalArrangement = Arrangement.spacedBy(dpx(32))) {
        HeroLiveInfo(ch, primaryReq, onWatch, Modifier.weight(1f - HeroLogic.LIVE_VIDEO_FRACTION).fillMaxHeight())
        HeroLiveVideo(ch, live, onWatch, Modifier.weight(HeroLogic.LIVE_VIDEO_FRACTION).fillMaxHeight())
    }
}

@Composable
private fun HeroLiveInfo(ch: Item, primaryReq: FocusRequester?, onWatch: (Item) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(dpx(10), Alignment.Bottom)) {
        Crossfade(ch, animationSpec = tween(if (Look.motion == 0) 0 else 350), label = "heroLiveInfo") { c ->
            // Cached guide data right away; parsing off the main thread (as LiveNowPanel)
            val loaded by produceState(Epg.peek(c), c.id) {
                if (value == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { Epg.now(c) }.getOrDefault(emptyList()) }
            }
            val epg = loaded ?: emptyList()
            val nowE = Epg.current(epg)
            val next = nowE?.let { n -> epg.firstOrNull { it.start >= n.end } }
            Column(verticalArrangement = Arrangement.spacedBy(dpx(10))) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(16))) {
                    val logo = Xmltv.logoFor(c) ?: c.logo
                    if (!logo.isNullOrBlank()) Box(
                        Modifier.size(dpx(64)).clip(RoundedCornerShape(DS.RadiusCard)).background(DS.Overlay1),
                        contentAlignment = Alignment.Center
                    ) { AsyncImage(logo, null, Modifier.fillMaxSize().padding(dpx(6)), contentScale = ContentScale.Fit) }
                    Column(verticalArrangement = Arrangement.spacedBy(dpx(4))) {
                        LiveBadge()
                        Text(raw = true, text = c.title, color = Tok.TextHi, fontSize = spx(26), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (nowE != null) {
                    Text(raw = true, text = nowE.title, color = Tok.TextHi, fontSize = spx(30), lineHeight = spx(36), fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val nowSec = System.currentTimeMillis() / 1000
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                        Text(raw = true, text = hhmm(nowE.start) + " – " + hhmm(nowE.end), color = Tok.TextMid, fontSize = spx(16), maxLines = 1)
                        Box(Modifier.weight(1f).height(DS.ProgressHeight).background(DS.Overlay1)) {
                            Box(Modifier.fillMaxWidth(BillboardLogic.progress(nowSec, nowE.start, nowE.end)).fillMaxHeight().background(Accent1))
                        }
                        Text(raw = true, text = HeroLogic.minutesLeft(nowSec, nowE.end).toString() + " min", color = Tok.TextLow, fontSize = spx(15), maxLines = 1)
                    }
                    nowE.desc.takeIf { it.isNotBlank() }?.let {
                        Text(raw = true, text = TitleText.short(it, 200), color = Tok.TextMid, fontSize = spx(17), lineHeight = spx(24), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    next?.let { n ->
                        Text(raw = true, text = Lang.tr("Danach") + ": " + hhmm(n.start) + "  " + n.title, color = Tok.TextLow, fontSize = spx(16), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Row(Modifier.padding(top = dpx(6)), horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
            HeroButton("Live ansehen", AIcon.Play, true, if (primaryReq != null) Modifier.focusRequester(primaryReq) else Modifier, 48) { onWatch(ch) }
            HeroButton(if (HeroSound.on) "Ton aus" else "Ton an", AIcon.Music, false, h = 48) { HeroSound.on = !HeroSound.on }
        }
    }
}

@Composable
private fun HeroLiveVideo(ch: Item, live: Boolean, onWatch: (Item) -> Unit, modifier: Modifier) {
    val ctx = LocalContext.current
    Box(modifier, contentAlignment = Alignment.CenterEnd) {
        val shape = RoundedCornerShape(DS.RadiusXl)
        Box(
            Modifier.fillMaxHeight().aspectRatio(16f / 9f, matchHeightConstraintsFirst = true).clip(shape).background(Tok.Lift)
                .border(DS.Line, DS.GlassLine, shape)
        ) {
            // Until the picture runs: the last still of the channel (T-105), otherwise its logo
            val still = remember(ch.id, LiveStills.version) { LiveStills.model(ctx, ch) }
            if (still != null) AsyncImage(still, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else (Xmltv.logoFor(ch) ?: ch.logo)?.takeIf { it.isNotBlank() }?.let { l ->
                AsyncImage(l, null, Modifier.align(Alignment.Center).fillMaxWidth(0.3f).aspectRatio(16f / 9f), contentScale = ContentScale.Fit)
            }
            androidx.compose.runtime.key(ch.id) { LivePreview(ch, live, Modifier.fillMaxSize(), sound = HeroSound.on) }
            // Full screen: the normal player (with all its controls); also for mouse and touch
            HeroVideoButton(AIcon.External, "Vollbild", Modifier.align(Alignment.BottomEnd).padding(dpx(12))) { onWatch(ch) }
            HeroVideoButton(AIcon.Music, if (HeroSound.on) "Ton aus" else "Ton an", Modifier.align(Alignment.BottomStart).padding(dpx(12))) { HeroSound.on = !HeroSound.on }
        }
    }
}

/** Small round button over the live picture (icon and a short label). */
@Composable
private fun HeroVideoButton(icon: AIcon, label: String, modifier: Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusPillPercent)
    Row(
        modifier.clip(shape).background(if (f) DS.FocusFill else DS.Scrim)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(14), vertical = dpx(8)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(8))
    ) {
        AppIcon(icon, if (f) DS.FocusInk else Tok.TextHi, size = dpx(18))
        Text(label, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = spx(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/**
 * T-155: year and rating at the bottom of a poster card (IMDb first, then Rotten Tomatoes, then TMDB, see [Meta.score]).
 * Shown while the card is not expanded; nothing without year and rating. Font follows the card width.
 */
@Composable
fun CardMetaFooter(item: Item, m: Meta, baseW: Dp, modifier: Modifier) {
    val year = m.year ?: item.year?.toString()
    val rating = HeroLogic.ratingText(m.score())
    if (year == null && rating == null) return
    val k = (baseW.value / 150f).coerceIn(0.85f, 1.6f)
    Row(
        modifier.background(Brush.verticalGradient(listOf(Color.Transparent, Tok.Lift)))
            .padding(start = (8f * k).dp, end = (8f * k).dp, top = (14f * k).dp, bottom = (6f * k).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (year != null) Text(raw = true, text = year, color = Tok.TextMid, fontSize = (12f * k).sp, maxLines = 1)
        Spacer(Modifier.weight(1f))
        if (rating != null) {
            AppIcon(AIcon.Star, Accent1, size = (11f * k).dp)
            Spacer(Modifier.width((3f * k).dp))
            Text(raw = true, text = rating, color = Tok.TextHi, fontSize = (12f * k).sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
