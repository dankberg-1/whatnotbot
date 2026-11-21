package com.whatnotbot.giveaway

import android.content.Context
import android.content.SharedPreferences

/**
 * What the bot has measured on each stream, kept across restarts: rolls it was present for
 * while entered, how many people were in them, how many giveaways it entered there, and
 * how long the host takes to post the next giveaway after a roll.
 *
 * Until now every figure came from simulations with assumed numbers. These are the real
 * ones - they tune the repost wait per host, stand in for an unread entry count when
 * weighing clashing rolls, and are shown in the app so weak streams can be switched off.
 */
object StreamStats {

    class Stats(
        /** Rolls the bot was present for while entered in the giveaway. */
        var rollsAttended: Int = 0,
        /** Sum and number of entry counts read just before those rolls. */
        var entrantSum: Long = 0,
        var entrantSamples: Int = 0,
        /** Giveaways entered on this stream. */
        var entries: Int = 0,
        /** Rolls watched after which nothing was posted within the wait. */
        var noReposts: Int = 0,
        /** Recent times from a roll to the next giveaway appearing, in ms. */
        val repostDelays: MutableList<Long> = mutableListOf(),
        /**
         * Entry counts read on this host's giveaways whose post time the bot knew, by age:
         * the recent counts at 0-20s, 20-40s and so on. How fast this host's crowd comes in.
         */
        val curve: MutableMap<Int, MutableList<Int>> = mutableMapOf()
    ) {
        val averageEntrants: Int?
            get() = if (entrantSamples > 0) (entrantSum / entrantSamples).toInt() else null

        /** A typical repost time, once there are enough to go on. */
        val typicalRepostMs: Long?
            get() = if (repostDelays.size >= MIN_REPOST_SAMPLES) {
                repostDelays.sorted()[repostDelays.size / 2]
            } else {
                null
            }
    }

    private const val KEY_STATS = "stream_stats"

    /** Repost times remembered per stream; older ones drop off as the host's habits change. */
    private const val REPOSTS_REMEMBERED = 8

    /** Repost times needed before the wait is tuned to them. */
    const val MIN_REPOST_SAMPLES = 3

    private var prefs: SharedPreferences? = null
    private var cache: MutableMap<String, Stats>? = null

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext
            .getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun get(link: String): Stats = all().getOrPut(link) { Stats() }

    /** Rolls attended on every stream there is a record of, current or since removed. */
    fun totalRollsAttended(): Int = all().values.sumOf { it.rollsAttended }

    /** Forgets every stream's measurements, saved ones too: the bot starts learning afresh. */
    fun clear() {
        cache = mutableMapOf()
        prefs?.edit()?.remove(KEY_STATS)?.apply()
    }

    /** Forgets everything held in memory - for the simulator, which runs many sessions. */
    fun resetMemory() {
        cache = mutableMapOf()
    }

    fun recordRoll(link: String, entrants: Int?) = update(link) {
        rollsAttended++
        if (entrants != null && entrants > 0) {
            entrantSum += entrants
            entrantSamples++
        }
    }

    fun recordRepost(link: String, delayMs: Long) = update(link) {
        repostDelays.add(delayMs)
        while (repostDelays.size > REPOSTS_REMEMBERED) repostDelays.removeAt(0)
    }

    fun recordNoRepost(link: String) = update(link) { noReposts++ }

    fun recordEntry(link: String) = update(link) { entries++ }

    /** How wide each step of a host's count curve is. */
    const val CURVE_STEP_MS = 20 * 1000L

    /** Steps in the curve: a giveaway's whole five minutes. */
    private const val CURVE_STEPS = (Rotation.ROLL_AT_MS / CURVE_STEP_MS).toInt()

    /** Counts remembered per step; older ones drop off as the host's crowd changes. */
    private const val CURVE_REMEMBERED = 8

    /** Counts at a step needed before the step can rule an age out. */
    const val MIN_CURVE_SAMPLES = 3

    /**
     * Room around a host's past counts: a crowd this much bigger or smaller, and a few
     * entries. A tighter allowance got roll times wrong in the simulator when one giveaway
     * drew half again the crowd of the host's last few.
     */
    var CURVE_SLACK = 0.6
        internal set
    var CURVE_SLACK_ENTRIES = 3
        internal set

    /** Room on either side of an age read off the curve. */
    var CURVE_MARGIN_MS = 8 * 1000L
        internal set

    /** A count [ageMs] into one of this host's giveaways, the post seen going up. */
    fun recordCount(link: String, ageMs: Long, count: Int) {
        val step = (ageMs / CURVE_STEP_MS).toInt()
        if (step !in 0 until CURVE_STEPS) return
        update(link) {
            val counts = curve.getOrPut(step) { mutableListOf() }
            counts.add(count)
            while (counts.size > CURVE_REMEMBERED) counts.removeAt(0)
        }
    }

    /** Counts read on one giveaway, by age, once its post time is known: one per step. */
    fun recordCounts(link: String, counts: List<Pair<Long, Int>>) {
        val byStep = counts.filter { it.first in 0 until Rotation.ROLL_AT_MS }
            .groupBy { (it.first / CURVE_STEP_MS).toInt() }
        if (byStep.isEmpty()) return
        update(link) {
            for ((step, readings) in byStep) {
                val kept = curve.getOrPut(step) { mutableListOf() }
                kept.add(readings.last().second)
                while (kept.size > CURVE_REMEMBERED) kept.removeAt(0)
            }
        }
    }

    /**
     * How long a giveaway of this host showing [count] entries has been up, from what its
     * past giveaways showed at each age. Entries only ever go up, so a count above
     * everything seen at some age means older than that age, and one below everything seen
     * at some age means younger - with room for a bigger or smaller crowd. Ages with too
     * few counts to go on rule nothing out. Null when nothing is ruled out, or the counts
     * disagree.
     */
    fun ageRange(link: String, count: Int): LongRange? {
        val curve = get(link).curve
        var older = 0
        var younger = CURVE_STEPS
        for (step in 0 until CURVE_STEPS) {
            val counts = curve[step]?.takeIf { it.size >= MIN_CURVE_SAMPLES } ?: continue
            // A count read somewhere in this step: past it, at least the step's start; short
            // of it, at most the step's end.
            if (count > counts.max() * (1 + CURVE_SLACK) + CURVE_SLACK_ENTRIES) older = maxOf(older, step)
            if (count < counts.min() * (1 - CURVE_SLACK) - CURVE_SLACK_ENTRIES) younger = minOf(younger, step + 1)
        }
        if (older >= younger || (older == 0 && younger == CURVE_STEPS)) return null
        // A few seconds either way: the ages were measured from a roll seen to a second or so.
        return maxOf(0L, older * CURVE_STEP_MS - CURVE_MARGIN_MS)..younger * CURVE_STEP_MS + CURVE_MARGIN_MS
    }

    private fun update(link: String, change: Stats.() -> Unit) {
        get(link).change()
        save()
    }

    private fun all(): MutableMap<String, Stats> {
        cache?.let { return it }
        val loaded = mutableMapOf<String, Stats>()
        (prefs?.getString(KEY_STATS, "") ?: "").lines().forEach { line ->
            val f = line.split('\t')
            if (f.size < 7) return@forEach
            loaded[f[0]] = Stats(
                rollsAttended = f[1].toIntOrNull() ?: 0,
                entrantSum = f[2].toLongOrNull() ?: 0,
                entrantSamples = f[3].toIntOrNull() ?: 0,
                entries = f[4].toIntOrNull() ?: 0,
                noReposts = f[5].toIntOrNull() ?: 0,
                repostDelays = f[6].split(',').mapNotNull { it.toLongOrNull() }.toMutableList(),
                curve = f.getOrNull(7).orEmpty().split('|').mapNotNull { part ->
                    val step = part.substringBefore(':').toIntOrNull() ?: return@mapNotNull null
                    step to part.substringAfter(':').split(',').mapNotNull { it.toIntOrNull() }.toMutableList()
                }.toMap(mutableMapOf())
            )
        }
        cache = loaded
        return loaded
    }

    private fun save() {
        val text = all().entries.joinToString("\n") { (link, s) ->
            listOf(
                link,
                s.rollsAttended,
                s.entrantSum,
                s.entrantSamples,
                s.entries,
                s.noReposts,
                s.repostDelays.joinToString(","),
                s.curve.entries.joinToString("|") { (step, counts) -> "$step:" + counts.joinToString(",") }
            ).joinToString("\t")
        }
        prefs?.edit()?.putString(KEY_STATS, text)?.apply()
    }
}
