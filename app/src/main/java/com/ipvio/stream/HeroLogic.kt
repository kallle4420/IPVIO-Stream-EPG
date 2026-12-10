package com.ipvio.stream

/**
 * T-155: rules of the fixed hero (Home, Movies, Series) and of the Live TV hero. Pure logic, no Android imports,
 * covered by JVM tests.
 */
object HeroLogic {
    /** Part of the content height the fixed hero takes. The same on every tab, so the hero never moves or resizes. */
    const val HEIGHT_FRACTION = 0.5f

    /** Smallest and largest hero height in design points (very small or very tall windows). */
    const val MIN_DP = 300
    const val MAX_DP = 620

    /** Live TV hero: part of the hero width used by the channel picture on the right. */
    const val LIVE_VIDEO_FRACTION = 0.5f

    /** Fixed hero is used: setting on, a tab with title rows (Home, Movies, Series) and not "Weak device". */
    fun fixedOn(setting: Boolean, tab: Int, reduceVisuals: Boolean): Boolean = setting && tab in 0..2 && !reduceVisuals

    /** Live TV hero is used: setting on and not "Weak device" (the hero would play a second video). */
    fun liveOn(setting: Boolean, reduceVisuals: Boolean): Boolean = setting && !reduceVisuals

    /** Hero height in design points for a content area [contentDp] design points high. */
    fun heightDp(contentDp: Int): Int = (contentDp * HEIGHT_FRACTION).toInt().coerceIn(MIN_DP, MAX_DP)

    /**
     * Kind a focused title must have to be shown in the hero of [tab]: Movies only movies, Series only series. Home shows
     * every kind (live channels too). A title focused on another tab is not carried over.
     */
    fun accepts(tab: Int, kind: Kind): Boolean = when (tab) {
        1 -> kind == Kind.MOVIE
        2 -> kind == Kind.SERIES
        else -> true
    }

    /** Index of the next featured title of the slideshow (wraps around); 0 for an empty list. */
    fun nextIndex(idx: Int, size: Int): Int = if (size <= 0) 0 else (idx + 1) % size

    /** Minutes left of a show from [nowSec] to [endSec], never below 0. */
    fun minutesLeft(nowSec: Long, endSec: Long): Long = ((endSec - nowSec).coerceAtLeast(0) + 59) / 60

    /** Rating on a card: one decimal ("7.4"), null without a rating above 0. */
    fun ratingText(score: Double?): String? {
        if (score == null || score.isNaN() || score <= 0.0) return null
        val r = Math.round(score.coerceAtMost(10.0) * 10).toInt()
        return "${r / 10}.${r % 10}"
    }

    /** Whole minutes left of a stored position (ms) in a known length (ms); null when the length is unknown or reached. */
    fun remainingMin(posMs: Long, durMs: Long): Long? {
        if (durMs <= 0 || posMs >= durMs) return null
        return ((durMs - posMs.coerceAtLeast(0)) + 59_999) / 60_000
    }
}
