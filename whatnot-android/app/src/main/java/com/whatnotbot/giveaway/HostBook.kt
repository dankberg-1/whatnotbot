package com.whatnotbot.giveaway

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * How each host in the list has done, kept across runs, and - when the user switches it on -
 * the bot managing which of them it rotates between.
 *
 * Grades, from what the bot saw:
 * - BEST: posts the next giveaway within 15s of a roll. The bot sees the new one go up, so
 *   its roll time is exact, 5:00 later. These pay most.
 * - GOOD: posts the next one within a minute of a roll.
 * - SLOW: a minute or more between giveaways, or no next one after rolls. The bot only ever
 *   gets a time range on these, and ranges clash with each other.
 * - NEW: not enough seen yet to tell.
 * - OFFLINE: not live on the last [OFFLINE_STREAK] looks.
 * - LOCKED: its giveaways could not be entered [LOCKED_AFTER] times and never once could
 *   (buyers only, followers only, or country restricted).
 * - NO GIVEAWAYS: live on [NO_GIVEAWAY_LOOKS] looks and no giveaway up on any of them.
 *
 * Managing hosts: the bot rotates between at most [ACTIVE_MAX] of the hosts switched on in
 * the list - or, on Followed Hosts, reads the first [ACTIVE_MAX] live there, skipping hosts set
 * aside. OFFLINE, LOCKED and NO GIVEAWAYS hosts are set aside for a while, then tried
 * again from scratch; their place goes to the next best host in the list. A SLOW host is
 * swapped for an untried or better host waiting outside the target. The target is [targetActive]:
 * [ACTIVE_TARGET] in either mode, from a list of at most [ACTIVE_MAX].
 * A host the bot is in a giveaway on is never swapped out.
 */
object HostBook {

    enum class Grade(val word: String, val rank: Int) {
        BEST("BEST", 0),
        GOOD("GOOD", 1),
        NEW("NEW", 2),
        SLOW("SLOW", 3),
        OFFLINE("OFFLINE", 4),
        NO_GIVEAWAYS("NO GIVEAWAYS", 5),
        LOCKED("LOCKED", 6);

        val dropped: Boolean get() = this == OFFLINE || this == NO_GIVEAWAYS || this == LOCKED
    }

    data class Verdict(val grade: Grade, val why: String)

    class Record(
        // Since the bot first saw this host.
        var looks: Int = 0,
        var offline: Int = 0,
        var giveaways: Int = 0,
        var attended: Int = 0,
        var exact: Int = 0,
        var missed: Int = 0,
        var blocked: Int = 0,
        var entered: Int = 0,
        var presentMs: Long = 0,
        // Since its last trial began: what set-asides are judged on.
        var tLooks: Int = 0,
        var tOffline: Int = 0,
        var tGiveaways: Int = 0,
        var tBlocked: Int = 0,
        var offlineStreak: Int = 0,
        // Set aside by the bot until then, and why.
        var benchedUntil: Long = 0,
        var benchWhy: String = "",
        var benchedTimes: Int = 0
    )

    /** This run's counts per host, for the report. */
    class RunCounts(var attended: Int = 0, var missed: Int = 0, var giveaways: Int = 0, var looks: Int = 0, var offline: Int = 0)

    /** The most hosts the bot will ever rotate between, and the size of the list it manages. */
    const val ACTIVE_MAX = 16

    /**
     * How many it actually rotates between while managing, in either mode. Both modes do best
     * with about 10: past that the bot spends more time travelling and entering than waiting
     * for rolls it can catch, so more hosts means fewer rolls. Simulated on the user's host
     * mix, Original went 30.5/29.6/28.6 rolls an hour at 8/10/16 hosts, and on fast-reposting
     * hosts 42.5/43.9/39.6; Fast & Furious fell harder (26.1/26.4/21.0 and 41.2/41.6/32.7).
     */
    const val ACTIVE_TARGET = 10

    /** The active-host target the bot rotates while managing. */
    fun targetActive(): Int = ACTIVE_TARGET
    const val OFFLINE_STREAK = 2
    const val LOCKED_AFTER = 3
    const val NO_GIVEAWAY_LOOKS = 6
    const val BEST_REPOST_MS = 15_000L
    const val GOOD_REPOST_MS = 60_000L
    const val SLOW_AFTER_NO_REPOSTS = 3

    const val OFFLINE_BENCH_MS = 60 * 60_000L
    const val NO_GIVEAWAY_BENCH_MS = 2 * 60 * 60_000L
    const val LOCKED_BENCH_MS = 24 * 60 * 60_000L

    /** How often the managed list is looked over. */
    const val REVIEW_MS = 30_000L

    private const val KEY_BOOK = "host_book"
    private const val KEY_ACTIVE = "host_active"
    private const val KEY_AUTO = "host_auto"

    private var prefs: SharedPreferences? = null
    private var cache: MutableMap<String, Record>? = null
    private var activeCache: MutableList<String>? = null
    private var autoMemory = false
    val run = mutableMapOf<String, RunCounts>()
    var runStartedAt = 0L
        private set

    /** Times on the phone's wall clock, for set-asides that outlast a restart. */
    var clock: () -> Long = { System.currentTimeMillis() }

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** The user's switch: let the bot add and drop hosts from the list on its own. */
    var auto: Boolean
        get() = prefs?.getBoolean(KEY_AUTO, false) ?: autoMemory
        set(value) {
            autoMemory = value
            prefs?.edit()?.putBoolean(KEY_AUTO, value)?.apply()
        }

    fun get(link: String): Record = all().getOrPut(link) { Record() }
    private fun runOf(link: String) = run.getOrPut(link) { RunCounts() }

    fun startRun() {
        run.clear()
        runStartedAt = clock()
    }

    fun resetMemory() {
        cache = mutableMapOf()
        activeCache = mutableListOf()
        run.clear()
    }

    fun clear() {
        cache = mutableMapOf()
        activeCache = mutableListOf()
        run.clear()
        runStartedAt = 0L
        prefs?.edit()?.remove(KEY_BOOK)?.remove(KEY_ACTIVE)?.apply()
    }

    // ---- What the rotation saw ----

    fun live(link: String) = update(link) {
        looks++; tLooks++; offlineStreak = 0
        runOf(link).looks++
    }

    fun offline(link: String) = update(link) {
        looks++; tLooks++; offline++; tOffline++; offlineStreak++
        runOf(link).looks++; runOf(link).offline++
    }

    fun giveaway(link: String) = update(link) {
        giveaways++; tGiveaways++
        runOf(link).giveaways++
    }

    fun attended(link: String, exactTime: Boolean) = update(link) {
        attended++
        if (exactTime) exact++
        runOf(link).attended++
    }

    fun missed(link: String) = update(link) {
        missed++
        runOf(link).missed++
    }

    fun blocked(link: String) = update(link) { blocked++; tBlocked++ }

    fun entered(link: String) = update(link) { entered++ }

    /** Time on the stream, added up and saved now and then rather than every second. */
    private val unsavedPresent = mutableMapOf<String, Long>()
    fun present(link: String, ms: Long) {
        if (ms <= 0) return
        val r = get(link)
        r.presentMs += ms
        val pending = (unsavedPresent[link] ?: 0L) + ms
        if (pending >= 60_000L) {
            unsavedPresent[link] = 0L
            save()
        } else {
            unsavedPresent[link] = pending
        }
    }

    // ---- Grades ----

    fun verdict(link: String): Verdict {
        val r = get(link)
        val s = StreamStats.get(link)
        val liveLooks = r.tLooks - r.tOffline
        if (r.offlineStreak >= OFFLINE_STREAK) {
            return Verdict(Grade.OFFLINE, "not live on the last ${r.offlineStreak} looks")
        }
        if (r.tBlocked >= LOCKED_AFTER && r.entered == 0 && r.attended == 0) {
            return Verdict(Grade.LOCKED, "could not enter its giveaways ${r.tBlocked} times, never once could (buyers, followers or country only)")
        }
        if (liveLooks >= NO_GIVEAWAY_LOOKS && r.tGiveaways == 0) {
            return Verdict(Grade.NO_GIVEAWAYS, "live on $liveLooks looks, no giveaway up on any")
        }
        val typical = s.typicalRepostMs
        if (typical != null) {
            val secs = typical / 1000
            return when {
                typical <= BEST_REPOST_MS -> Verdict(Grade.BEST, "posts the next giveaway ${secs}s after a roll: exact roll times")
                typical <= GOOD_REPOST_MS -> Verdict(Grade.GOOD, "posts the next giveaway ${secs}s after a roll")
                else -> Verdict(Grade.SLOW, "${secs}s from a roll to the next giveaway: only time ranges")
            }
        }
        if (s.noReposts >= SLOW_AFTER_NO_REPOSTS) {
            return Verdict(Grade.SLOW, "no next giveaway soon after ${s.noReposts} rolls: only time ranges")
        }
        val reposts = s.repostDelays.size
        return Verdict(
            Grade.NEW,
            "not enough seen yet: $reposts of ${StreamStats.MIN_REPOST_SAMPLES} repost times measured" +
                if (s.noReposts > 0) ", ${s.noReposts} rolls with no repost" else ""
        )
    }

    // ---- Managing the list ----

    @JvmOverloads
    fun benched(link: String, now: Long = clock()): Boolean = get(link).benchedUntil > now

    /** The links the bot rotates between while managing: switched on, not set aside, at most [ACTIVE_MAX]. */
    fun active(): List<String> = activeList().toList()

    private fun activeList(): MutableList<String> {
        activeCache?.let { return it }
        val loaded = (prefs?.getString(KEY_ACTIVE, "") ?: "").lines().filter { it.isNotBlank() }.toMutableList()
        activeCache = loaded
        return loaded
    }

    private fun saveActive() {
        prefs?.edit()?.putString(KEY_ACTIVE, activeList().joinToString("\n"))?.apply()
    }

    /**
     * Looks the list over: sets aside hosts graded OFFLINE, LOCKED or NO GIVEAWAYS, takes
     * back ones whose time aside is up, fills empty places with the best host waiting, and
     * swaps one SLOW host for a better one waiting. Hosts in [busy] - in a giveaway, or the
     * stream the bot is on - stay. Returns what changed, in plain lines for the log.
     */
    @JvmOverloads
    fun review(pool: List<Streams.Entry>, busy: Set<String>, name: (String) -> String, now: Long = clock()): List<String> {
        val said = mutableListOf<String>()
        val links = pool.map { it.link }
        val starred = pool.filter { it.starred }.map { it.link }.toSet()
        var changed = false

        for (link in links) {
            val r = get(link)
            if (r.benchedUntil in 1..now) {
                r.benchedUntil = 0
                r.benchWhy = ""
                r.tLooks = 0; r.tOffline = 0; r.tGiveaways = 0; r.tBlocked = 0; r.offlineStreak = 0
                said += "Hosts: ${name(link)} back in the list to try again"
                changed = true
            }
        }
        // Hosts that would be left waiting: someone to take an offline host's place.
        val target = targetActive()
        var spare = links.count { !benched(it, now) } - target
        for (link in links) {
            if (benched(link, now) || link in busy) continue
            val v = verdict(link)
            if (!v.grade.dropped) continue
            // A host that is only idle - OFFLINE, or live with no giveaways up - keeps its place
            // unless another host is waiting to take it. Better to keep rotating it than to shrink
            // the rotation below the target and sit on a handful of streams. Only LOCKED hosts,
            // whose giveaways can never be entered, are set aside even with nothing to replace them.
            if (v.grade != Grade.LOCKED && spare <= 0) continue
            spare--
            val r = get(link)
            val ms = when (v.grade) {
                Grade.OFFLINE -> OFFLINE_BENCH_MS
                Grade.NO_GIVEAWAYS -> NO_GIVEAWAY_BENCH_MS
                else -> LOCKED_BENCH_MS
            }
            r.benchedUntil = now + ms
            r.benchWhy = "${v.grade.word}: ${v.why}"
            r.benchedTimes++
            said += "Hosts: dropped ${name(link)} for ${hoursText(ms)} - ${v.grade.word}, ${v.why}"
            changed = true
        }

        val active = activeList()
        val before = active.toList()
        active.retainAll { it in links && !benched(it, now) }
        val waiting = links.filter { it !in active && !benched(it, now) }
            .sortedWith(compareBy({ if (it in starred) 0 else 1 }, { verdict(it).grade.rank }, { links.indexOf(it) }))
            .toMutableList()
        // Starred hosts always rotate.
        for (link in waiting.filter { it in starred }) {
            if (active.size >= target) {
                val out = active.filter { it !in busy && it !in starred }.maxByOrNull { verdict(it).grade.rank } ?: break
                active.remove(out)
            }
            active.add(link)
            waiting.remove(link)
        }
        while (active.size < target && waiting.isNotEmpty()) active.add(waiting.removeAt(0))
        // Over the target (e.g. the mode changed to a smaller one): drop the weakest, keeping
        // hosts the bot is on and starred ones.
        while (active.size > target) {
            val out = active.filter { it !in busy && it !in starred }.maxByOrNull { verdict(it).grade.rank }
                ?: active.firstOrNull { it !in busy } ?: break
            active.remove(out)
        }
        // One swap a look-over: the slowest host out for a better one waiting.
        val slowest = active.filter { it !in busy && it !in starred }
            .filter { verdict(it).grade == Grade.SLOW }
            .maxByOrNull { links.indexOf(it) }
        val better = waiting.firstOrNull { verdict(it).grade.rank < Grade.SLOW.rank }
        if (slowest != null && better != null) {
            active.remove(slowest)
            active.add(better)
            said += "Hosts: swapped out ${name(slowest)} (SLOW: ${verdict(slowest).why}) for ${name(better)} (${verdict(better).grade.word})"
        }
        // Rotation order follows the list.
        active.sortBy { links.indexOf(it) }
        if (active != before) {
            saveActive()
            val added = active.filter { it !in before }
            if (added.isNotEmpty() && before.isNotEmpty()) {
                said += "Hosts: rotating now ${active.size} - added ${added.joinToString { name(it) }}"
            }
        }
        if (changed) save()
        return said
    }

    /**
     * [review] on the hosts of the mode the bot is in. On Followed Hosts a host set aside also
     * leaves the hosts found live, so the next reading of the page brings in another.
     */
    fun reviewNow(busy: Set<String>, name: (String) -> String): List<String> {
        val said = review(Streams.pool, busy, name)
        if (Streams.fromFollowed) {
            val keep = Streams.followed.filter { !benched(Streams.profileLink(it)) }
            if (keep.size != Streams.followed.size) Streams.followed = keep
        }
        return said
    }

    /** The links of every host there is a record of. */
    fun known(): List<String> = all().keys.toList()

    /** [report] for the mode the bot is in. */
    fun reportNow(name: (String) -> String): String {
        if (!Streams.fromFollowed) return report(Streams.listEntries, Streams.allEntries, name, Streams.followed)
        val pool = Streams.followedEntries
        val now = clock()
        val asideFollowed = known().filter { it !in pool.map { e -> e.link } && Streams.profileName(it) != null && get(it).benchedUntil > now }
            .map { Streams.Entry(it, false, Streams.profileName(it)) }
        return report(pool, pool + asideFollowed, name, emptyList(), followedMode = true)
    }

    // ---- The report ----

    /** The text file saved at the end of a run: recommended changes, then every host. */
    fun report(
        pool: List<Streams.Entry>,
        everyListed: List<Streams.Entry>,
        name: (String) -> String,
        followedLive: List<String>,
        followedMode: Boolean = false
    ): String {
        val now = clock()
        val day = SimpleDateFormat("EEE d MMM yyyy, HH:mm", Locale.getDefault())
        val time = SimpleDateFormat("HH:mm", Locale.getDefault())
        val on = pool.map { it.link }.toSet()
        val lines = mutableListOf<String>()
        lines += "GIVEAWAY BOT - HOST REPORT"
        lines += "Saved ${day.format(Date(now))}"
        if (runStartedAt > 0) {
            lines += "This run: ${day.format(Date(runStartedAt))} to ${time.format(Date(now))} (${minutes(now - runStartedAt)})"
        }
        lines += "Hosts from: " + if (followedMode) "Whatnot's Followed Hosts (the first ${Streams.followedCount} live)" else "your list"
        lines += "Managing hosts for you: " + if (auto) "ON - rotating up to ${targetActive()} at a time" else "OFF - nothing was changed, these are suggestions"
        lines += ""

        val graded = everyListed.map { it to verdict(it.link) }

        if (!followedMode) {
            lines += "WHO TO STAR"
            lines += "  (A star pins a host so it always rotates. Star your BEST hosts - the ones with"
            lines += "   exact roll times - and leave the rest unstarred so they never crowd a BEST host out.)"
            val best = graded.filter { it.second.grade == Grade.BEST }
            val toStar = best.filter { !it.first.starred }
            val starredBest = best.filter { it.first.starred }
            val wrongStar = graded.filter { it.first.starred && it.second.grade != Grade.BEST }
            if (best.isEmpty()) {
                lines += "  No host is graded BEST yet - run longer (3 repost times needed), or star the GOOD hosts below."
            }
            if (toStar.isNotEmpty()) {
                lines += "  STAR these (BEST, not starred yet):"
                for ((e, v) in toStar) lines += "    ${name(e.link)} - ${v.why}"
            }
            if (starredBest.isNotEmpty()) {
                lines += "  Already starred, keep them (BEST):"
                for ((e, _) in starredBest) lines += "    ${name(e.link)}"
            }
            if (wrongStar.isNotEmpty()) {
                lines += "  UNSTAR these (starred but graded lower - they pin a slot a BEST host could use):"
                for ((e, v) in wrongStar) lines += "    ${name(e.link)} - ${v.grade.word}: ${v.why}"
            }
            if (best.isNotEmpty() && toStar.isEmpty() && wrongStar.isEmpty()) {
                lines += "  Your stars are spot on - every BEST host is starred and nothing else is."
            }
            lines += ""
        }

        lines += "RECOMMENDED CHANGES"
        val recs = mutableListOf<String>()
        for ((e, v) in graded.filter { it.second.grade.dropped }) {
            val r = get(e.link)
            val back = if (r.benchedUntil > now) " (set aside by the bot until ${time.format(Date(r.benchedUntil))})" else ""
            val what = if (followedMode) "UNFOLLOW" else "REMOVE "
            recs += "  $what ${name(e.link)} - ${v.grade.word}: ${v.why}$back"
        }
        for ((e, v) in graded.filter { it.second.grade == Grade.SLOW }) {
            recs += "  REPLACE ${name(e.link)} - SLOW: ${v.why}"
        }
        if (followedMode) {
            for ((e, v) in graded.filter { it.second.grade == Grade.BEST }) {
                recs += "  KEEP    ${name(e.link)} - BEST: ${v.why}"
            }
        }
        for ((e, v) in graded.filter { it.second.grade.rank <= Grade.GOOD.rank && it.first.link !in on }) {
            recs += "  SWITCH ON ${name(e.link)} - ${v.grade.word}: ${v.why}"
        }
        val listedNames = everyListed.mapNotNull { Streams.profileName(it.link)?.lowercase(Locale.US) }.toSet()
        val toAdd = followedLive.filter { it.lowercase(Locale.US) !in listedNames }
        if (toAdd.isNotEmpty()) {
            recs += "  ADD     ${toAdd.joinToString()} - live on your Followed Hosts, not in your list yet"
        }
        if (!followedMode && everyListed.size < targetActive()) {
            recs += "  ADD     ${targetActive() - everyListed.size} more hosts - the list has ${everyListed.size}, the bot does best with about ${targetActive()} in ${if (BotState.INSTANCE.getMode() == Rotation.Mode.FAST_FURIOUS) "Fast & Furious" else "Original"} mode. Pick hosts who put the next giveaway up within seconds of a roll"
        }
        if (recs.isEmpty()) recs += "  None. Every host is doing its part."
        lines += recs
        lines += ""

        lines += "EVERY HOST, BEST FIRST"
        lines += "  (rolls = rolls attended while entered; exact = of those, roll time known to the second;"
        lines += "   missed = rolls missed while entered; looks = times the bot opened the host)"
        for ((e, v) in graded.sortedWith(compareBy({ it.second.grade.rank }, { -get(it.first.link).attended }))) {
            val r = get(e.link)
            val s = StreamStats.get(e.link)
            val ru = run[e.link]
            val state = when {
                e.link !in on && followedMode -> "not on Followed Hosts' live list now"
                e.link !in on -> "switched off by you"
                r.benchedUntil > now -> "set aside until ${time.format(Date(r.benchedUntil))}"
                auto && e.link !in activeList() -> "waiting for a place"
                else -> "rotating"
            }
            lines += ""
            lines += "  ${name(e.link)}${if (e.starred) " *" else ""} - ${v.grade.word} - $state"
            lines += "    why: ${v.why}"
            lines += "    all runs: rolls ${r.attended} (exact ${r.exact}), missed ${r.missed}, giveaways seen ${r.giveaways}, " +
                "looks ${r.looks} (offline ${r.offline}), on the stream ${minutes(r.presentMs)}"
            val reposts = s.repostDelays.sorted()
            lines += "    next giveaway after a roll: " + if (reposts.isEmpty()) "not measured yet" else
                reposts.joinToString(", ") { "${it / 1000}s" } + if (s.noReposts > 0) "; none soon after ${s.noReposts} rolls" else ""
            s.averageEntrants?.let { lines += "    people in its giveaways: about $it" }
            if (r.blocked > 0) lines += "    could not enter: ${r.blocked} times"
            if (ru != null) {
                lines += "    this run: rolls ${ru.attended}, missed ${ru.missed}, giveaways seen ${ru.giveaways}, looks ${ru.looks} (offline ${ru.offline})"
            }
        }
        lines += ""
        lines += "HOW GRADES ARE GIVEN"
        lines += "  BEST          posts the next giveaway within 15s of a roll. The bot sees it go up, so the roll time is exact."
        lines += "  GOOD          posts the next giveaway within 1 minute of a roll."
        lines += "  NEW           not enough seen yet (3 repost times needed)."
        lines += "  SLOW          over 1 minute to the next giveaway, or none after 3 rolls. Only a 4-minute time range, which clashes with others."
        lines += "  OFFLINE       not live on the last $OFFLINE_STREAK looks. Set aside 1 hour when managing."
        lines += "  NO GIVEAWAYS  live on $NO_GIVEAWAY_LOOKS looks with no giveaway up. Set aside 2 hours when managing."
        lines += "  LOCKED        giveaways could not be entered $LOCKED_AFTER times, never once could. Set aside 24 hours when managing."
        lines += "  Repost times come from every run; the rest of a grade from what was seen since the host was last set aside."
        return lines.joinToString("\n")
    }

    /** A short line for the app's list. */
    fun listLine(link: String): String {
        val v = verdict(link)
        val r = get(link)
        val now = clock()
        val time = SimpleDateFormat("HH:mm", Locale.getDefault())
        val aside = if (r.benchedUntil > now) " · set aside until ${time.format(Date(r.benchedUntil))}" else ""
        return v.grade.word + aside
    }

    private fun minutes(ms: Long): String {
        val m = ms / 60_000L
        return if (m >= 60) "${m / 60}h ${m % 60}m" else "${m}m"
    }

    private fun hoursText(ms: Long): String =
        if (ms >= 60 * 60_000L) "${ms / (60 * 60_000L)} hour" + (if (ms >= 2 * 60 * 60_000L) "s" else "") else "${ms / 60_000L} min"

    private fun update(link: String, change: Record.() -> Unit) {
        get(link).change()
        save()
    }

    private fun all(): MutableMap<String, Record> {
        cache?.let { return it }
        val loaded = mutableMapOf<String, Record>()
        (prefs?.getString(KEY_BOOK, "") ?: "").lines().forEach { line ->
            val f = line.split('\t')
            if (f.size < 2) return@forEach
            val n = f[1].split(',').map { it.toLongOrNull() ?: 0L }
            fun i(k: Int) = n.getOrElse(k) { 0L }
            loaded[f[0]] = Record(
                looks = i(0).toInt(), offline = i(1).toInt(), giveaways = i(2).toInt(), attended = i(3).toInt(),
                exact = i(4).toInt(), missed = i(5).toInt(), blocked = i(6).toInt(), entered = i(7).toInt(),
                presentMs = i(8), tLooks = i(9).toInt(), tOffline = i(10).toInt(), tGiveaways = i(11).toInt(),
                tBlocked = i(12).toInt(), offlineStreak = i(13).toInt(), benchedUntil = i(14), benchedTimes = i(15).toInt(),
                benchWhy = f.getOrNull(2).orEmpty()
            )
        }
        cache = loaded
        return loaded
    }

    private fun save() {
        val p = prefs ?: return
        val text = all().entries.joinToString("\n") { (link, r) ->
            val n = listOf(
                r.looks, r.offline, r.giveaways, r.attended, r.exact, r.missed, r.blocked, r.entered, r.presentMs,
                r.tLooks, r.tOffline, r.tGiveaways, r.tBlocked, r.offlineStreak, r.benchedUntil, r.benchedTimes
            ).joinToString(",")
            "$link\t$n\t${r.benchWhy.replace('\t', ' ').replace('\n', ' ')}"
        }
        p.edit().putString(KEY_BOOK, text).apply()
    }
}
