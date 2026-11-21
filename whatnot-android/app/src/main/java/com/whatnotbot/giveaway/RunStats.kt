package com.whatnotbot.giveaway

/**
 * Everything one run of the rotation did, measured, to show where rolls are lost: every
 * roll attended or missed and what the bot knew of its time, the gaps between rolls, where
 * the time went, reposts caught and missed, entries, loads, and how many rolls it had timed
 * at once. Pure Kotlin: the simulator reads the same figures.
 */
class RunStats {

    /** What the bot knew of a roll's time when it came. */
    enum class Known(val label: String) {
        SURE("SURE (seen going up)"),
        TIMED("TIMED (window 1 min or less)"),
        WINDOW("WINDOW (wider)"),
        ANY("no post time (up when found)")
    }

    var startedAt = 0L
        private set
    private var lastTickAt = 0L

    val attended = mutableMapOf<Known, Int>()
    val missed = mutableMapOf<Known, Int>()
    /** Missed rolls by why: at another roll at the time, or elsewhere. */
    val missedWhy = mutableMapOf<String, Int>()
    val missedNames = mutableMapOf<String, Int>()

    private val rollTimes = mutableListOf<Long>()
    /** How long the bot sat on a stream before each roll it attended. */
    private val waits = mutableListOf<Long>()

    var repostsSeen = 0
        private set
    var repostsMissed = 0
        private set
    private var repostDelaySum = 0L

    var entries = 0
        private set
    var entryFailures = 0
        private set
    var cardChecks = 0
        private set

    var loads = 0
        private set
    var loadFailures = 0
        private set
    private var loadSum = 0L
    private var loadMax = 0L

    var offlineLooks = 0
        private set

    /** Time by what the bot was doing, ms. */
    val time = mutableMapOf<String, Long>()

    private var timedSamples = 0L
    private var sureSum = 0L
    private var timedSum = 0L
    private var inSum = 0L

    fun start(now: Long) {
        if (startedAt == 0L) startedAt = now
        lastTickAt = now
    }

    fun tick(now: Long, doing: String, sure: Int, timed: Int, inRolls: Int) {
        if (startedAt == 0L) start(now)
        val dt = (now - lastTickAt).coerceIn(0L, 5_000L)
        lastTickAt = now
        time[doing] = (time[doing] ?: 0L) + dt
        timedSamples++
        sureSum += sure
        timedSum += timed
        inSum += inRolls
    }

    /** A roll attended at [at], or at a time not known if 0 - left out of the gaps between rolls. */
    fun attended(known: Known, at: Long, waitedMs: Long) {
        attended[known] = (attended[known] ?: 0) + 1
        if (at > 0) rollTimes += at
        if (waitedMs in 0..ROLL_MAX_WAIT_MS) waits += waitedMs
    }

    fun missed(known: Known, name: String, why: String) {
        missed[known] = (missed[known] ?: 0) + 1
        missedWhy[why] = (missedWhy[why] ?: 0) + 1
        missedNames[name] = (missedNames[name] ?: 0) + 1
    }

    /** Whether a roll at [at] came while the bot was at another roll it attended. */
    fun clashed(at: Long): Boolean = rollTimes.any { kotlin.math.abs(it - at) <= CLASH_MS }

    fun repostSeen(delayMs: Long) { repostsSeen++; repostDelaySum += delayMs }
    fun repostMissed() { repostsMissed++ }
    fun entered() { entries++ }
    fun entryFailed() { entryFailures++ }
    fun cardChecked() { cardChecks++ }
    fun loaded(ms: Long) { loads++; loadSum += ms; loadMax = maxOf(loadMax, ms) }
    fun loadFailed() { loadFailures++ }
    fun offline() { offlineLooks++ }

    val attendedTotal: Int get() = attended.values.sum()
    val missedTotal: Int get() = missed.values.sum()

    /** The run's figures in plain lines, for the app and the log. */
    fun report(): String {
        // Time running, pauses left out.
        val ran = time.values.sum().coerceAtLeast(1L)
        val hours = ran / 3_600_000.0
        fun pct(part: Int, whole: Int) = if (whole > 0) "${part * 100 / whole}%" else "-"
        fun clock(ms: Long): String {
            val s = (ms + 500) / 1000
            return if (s >= 3600) "${s / 3600}h ${s % 3600 / 60}m" else "%d:%02d".format(s / 60, s % 60)
        }
        val gaps = rollTimes.sorted().zipWithNext { a, b -> b - a }
        val lines = mutableListOf<String>()
        lines += "Ran ${clock(ran)}"
        lines += "Rolls attended $attendedTotal (" + "%.1f".format(attendedTotal / hours) + " an hour), " +
            "missed while entered $missedTotal - attended ${pct(attendedTotal, attendedTotal + missedTotal)}"
        lines += "Attended, by what it knew: " + Known.values().joinToString { "${it.label} ${attended[it] ?: 0}" }
        lines += "Missed, by what it knew: " + Known.values().joinToString { "${it.label} ${missed[it] ?: 0}" }
        if (missedWhy.isNotEmpty()) lines += "Missed, why: " + missedWhy.entries.joinToString { "${it.key} ${it.value}" }
        if (missedNames.isNotEmpty()) {
            lines += "Missed most on: " + missedNames.entries.sortedByDescending { it.value }.take(5)
                .joinToString { "${it.key} ${it.value}" }
        }
        if (gaps.isNotEmpty()) {
            lines += "Time between rolls attended: average ${clock(gaps.average().toLong())}, " +
                "shortest ${clock(gaps.min())}, longest ${clock(gaps.max())}, " +
                "over 5 min ${gaps.count { it > 300_000L }} times"
        }
        if (waits.isNotEmpty()) {
            lines += "Time sat on a stream before each roll: average ${clock(waits.average().toLong())}, " +
                "longest ${clock(waits.max())}"
        }
        if (timedSamples > 0) {
            lines += "In rolls at once: average " + "%.1f".format(inSum.toDouble() / timedSamples) +
                ", of them SURE " + "%.1f".format(sureSum.toDouble() / timedSamples) +
                ", TIMED " + "%.1f".format(timedSum.toDouble() / timedSamples)
        }
        lines += "Reposts caught ${repostsSeen} of ${repostsSeen + repostsMissed}" +
            (if (repostsSeen > 0) ", average ${clock(repostDelaySum / repostsSeen)} after the roll" else "")
        lines += "Entries $entries, entries that did not go in $entryFailures, card checks $cardChecks"
        lines += "Stream loads $loads" + (if (loads > 0) ", average " + "%.1f".format(loadSum / loads / 1000.0) +
            "s, slowest " + "%.1f".format(loadMax / 1000.0) + "s" else "") +
            ", failed $loadFailures, sellers found offline $offlineLooks"
        val total = time.values.sum().coerceAtLeast(1L)
        lines += "Time spent: " + time.entries.sortedByDescending { it.value }.take(8)
            .joinToString { "${it.key} ${it.value * 100 / total}%" }
        return lines.joinToString("\n")
    }

    companion object {
        /** Two rolls this close count as a clash: the bot could be at only one. */
        const val CLASH_MS = 30_000L
        private const val ROLL_MAX_WAIT_MS = 10 * 60_000L
    }
}
