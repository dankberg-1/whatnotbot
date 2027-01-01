package com.whatnotbot.giveaway

import android.content.Context
import android.content.SharedPreferences

/**
 * The streams the bot rotates between: seller usernames or show links, added by the user.
 *
 * With fewer than two links the bot stays on whatever stream is open, exactly as before.
 * With two or more it rotates: a giveaway has to be watched when it rolls, and it rolls
 * 5:00 after it is posted, so once the bot has seen a giveaway posted it knows when it
 * must be back on that stream and can spend the time in between on the others.
 *
 * Each line is a link, optionally followed by a name and a `*`, e.g.
 * `https://whatnot.com/live/abc Wethehobby *`. The name is shown in the HUD and the log;
 * without one the seller's name is read off the stream. The `*` stars the stream: one
 * known for big prizes, whose roll always wins when two clash.
 */
object Streams {

    data class Entry(val link: String, val starred: Boolean, val name: String? = null)

    private const val KEY_LINKS = "stream_links"

    /**
     * Up to this many streams. Sellers go offline for hours between shows, so a long run
     * wants more of them listed than the bot can serve at once - up to 25 for sellers who
     * go live once a day.
     */
    const val MAX_STREAMS = 30

    /** Channel names read off each stream, by link, so the app can show which is which. */
    private const val KEY_SELLERS = "stream_sellers"

    /** Links switched off with their checkbox: kept in the list, left out of the rotation. */
    private const val KEY_DISABLED = "stream_disabled"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext
            .getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** Every saved link, switched on or off, in list order. */
    val allEntries: List<Entry>
        get() = parse(prefs?.getString(KEY_LINKS, "") ?: "")

    /** The links switched on, in rotation order - what the bot rotates between. */
    val entries: List<Entry>
        get() {
            if (fromFollowed) {
                if (HostBook.auto) {
                    val active = HostBook.active().toSet()
                    if (active.isNotEmpty()) return followedEntries.filter { it.link in active }
                }
                return followedEntries
            }
            if (HostBook.auto) {
                val active = HostBook.active().toSet()
                if (active.isNotEmpty()) return listEntries.filter { it.link in active }
            }
            return listEntries
        }

    /** The links in the user's own list switched on, whichever the bot is using. */
    val listEntries: List<Entry>
        get() {
            val off = disabled()
            return allEntries.filter { it.link !in off }
        }

    /** Where the streams come from: "list" (the user's own) or "followed" (Whatnot's Followed Hosts). */
    private const val KEY_SOURCE = "stream_source"

    /** The followed hosts last found live, in the order Followed Hosts listed them. */
    private const val KEY_FOLLOWED = "followed_live"

    /** How many live followed hosts the bot rotates between. */
    const val FOLLOWED_COUNT = 8

    /**
     * How many live followed hosts to read off Followed Hosts: [FOLLOWED_COUNT], or with the
     * bot managing hosts [HostBook.targetActive] - past about 10, more hosts means fewer rolls.
     */
    val followedCount: Int
        get() = if (HostBook.auto) HostBook.targetActive() else FOLLOWED_COUNT

    /** The followed hosts last found live, as streams. */
    val followedEntries: List<Entry>
        get() = followed.map { Entry(profileLink(it), false, it) }

    /** The hosts the bot works from in the mode it is in: the followed ones found live, or the list's switched on. */
    val pool: List<Entry>
        get() = if (fromFollowed) followedEntries else listEntries

    /**
     * Rotate between the first [FOLLOWED_COUNT] live hosts on Whatnot's Followed Hosts page
     * instead of the list. The list is kept, for switching back.
     */
    var fromFollowed: Boolean
        get() = prefs?.let { it.getString(KEY_SOURCE, null) == "followed" } ?: fromFollowedMemory
        set(value) {
            fromFollowedMemory = value
            prefs?.edit()?.putString(KEY_SOURCE, if (value) "followed" else "list")?.apply()
        }

    /** Kept here when there is no phone storage: the simulator and tests. */
    private var fromFollowedMemory = false
    private var followedMemory: List<String> = emptyList()

    /** The usernames of the followed hosts last found live. */
    var followed: List<String>
        get() = prefs?.let { p -> (p.getString(KEY_FOLLOWED, "") ?: "").lines().filter { USERNAME.matches(it) } } ?: followedMemory
        set(value) {
            followedMemory = value
            prefs?.edit()?.putString(KEY_FOLLOWED, value.joinToString("\n"))?.apply()
        }

    fun isEnabled(link: String): Boolean = link !in disabled()

    fun setEnabled(link: String, enabled: Boolean) {
        val off = disabled().toMutableSet()
        if (enabled) off.remove(link) else off.add(link)
        prefs?.edit()?.putString(KEY_DISABLED, off.joinToString("\n"))?.apply()
    }

    private fun disabled(): Set<String> =
        (prefs?.getString(KEY_DISABLED, "") ?: "").lines().filter { it.isNotBlank() }.toSet()

    /** The saved links, in rotation order. The first is the home stream. */
    val links: List<String>
        get() = entries.map { it.link }

    val rotating: Boolean
        get() = links.size >= 2

    /** The raw text as the user entered it, for the edit box. */
    val rawText: String
        get() = prefs?.getString(KEY_LINKS, "") ?: ""

    /** The channel name the bot read on this link's stream, if it has been there. */
    fun sellerFor(link: String): String? =
        sellers()[link]?.takeIf { isSellerName(it) } ?: profileName(link)

    /** A Whatnot username: what can follow `whatnot.com/user/`. */
    private val USERNAME = Regex("""[A-Za-z0-9_.-]{2,40}""")

    private val PROFILE_PATH = Regex("""whatnot\.com/user/([A-Za-z0-9_.-]+)""", RegexOption.IGNORE_CASE)

    /** Promo lines, labels and banners the top strip can carry that are not a seller's name. */
    private val NOT_A_NAME = listOf(
        "offer", "shipping", "support", "bundl", "follower", "following", "giveaway",
        "welcome", "subscribe", "http", "www.", "email", " starts", "entries", "viewer"
    )

    fun profileLink(username: String): String = "https://www.whatnot.com/user/$username"

    /** The seller a profile link is for, or null for a show link. */
    fun profileName(link: String): String? = PROFILE_PATH.find(link)?.groupValues?.get(1)

    /**
     * Whether text read from the top of the screen can be a seller's name - a handle like
     * `wethehobby` or a short display name like `Cardboard 47`, not a promo banner, a label,
     * or a sentence. The browse page's "Search Whatnot" once got saved as a name, and a
     * stream's "This seller offers Weekly Bundling" banner did too. A rejected name falls
     * back to the username from the link (see [sellerFor]), so being strict here only changes
     * the label shown, never which host is which.
     */
    fun isSellerName(text: String): Boolean {
        val t = text.trim()
        if (t.length !in 2..28) return false
        if (t.startsWith("Search", ignoreCase = true)) return false
        if (t.any { it in ":/$@!?•|" }) return false
        if (t.split(Regex("\\s+")).size > 4) return false
        val low = t.lowercase()
        return NOT_A_NAME.none { low.contains(it) }
    }

    /** Empties the list: every stream, the names read off them, and which were switched off. */
    fun clear() {
        prefs?.edit()?.remove(KEY_LINKS)?.remove(KEY_SELLERS)?.remove(KEY_DISABLED)?.apply()
    }

    fun rememberSeller(link: String, seller: String) {
        if (!isSellerName(seller)) return
        val all = sellers()
        if (all[link] == seller) return
        all[link] = seller
        prefs?.edit()
            ?.putString(KEY_SELLERS, all.entries.joinToString("\n") { "${it.key}\t${it.value}" })
            ?.apply()
    }

    private fun sellers(): MutableMap<String, String> =
        (prefs?.getString(KEY_SELLERS, "") ?: "")
            .lines()
            .mapNotNull { line -> line.split('\t').takeIf { it.size == 2 }?.let { it[0] to it[1] } }
            .toMap(mutableMapOf())

    /** What [add] did with what was typed. */
    enum class AddResult { ADDED, DUPLICATE, FULL, INVALID }

    /** Adds one stream - a username or show link, with an optional name and `*` - at the end. */
    fun add(input: String): AddResult {
        val entry = parse(input.trim()).firstOrNull() ?: return AddResult.INVALID
        val all = allEntries
        if (all.any { it.link.equals(entry.link, ignoreCase = true) }) return AddResult.DUPLICATE
        if (all.size >= MAX_STREAMS) return AddResult.FULL
        write(all + entry)
        return AddResult.ADDED
    }

    fun remove(link: String) {
        write(allEntries.filter { it.link != link })
        setEnabled(link, true)
    }

    fun setStarred(link: String, starred: Boolean) {
        write(allEntries.map { if (it.link == link) it.copy(starred = starred) else it })
    }

    /** The list back as it was, for Undo. */
    fun restore(rawText: String) {
        prefs?.edit()?.putString(KEY_LINKS, rawText)?.apply()
    }

    /** One line per stream, in the form [parse] reads: username or link, name, star. */
    private fun write(entries: List<Entry>) {
        val text = entries.joinToString("\n") { e ->
            listOfNotNull(profileName(e.link) ?: e.link, e.name, "*".takeIf { e.starred }).joinToString(" ")
        }
        prefs?.edit()?.putString(KEY_LINKS, text)?.apply()
    }

    /** Saves the edit box's text and returns how many usable links it held. */
    fun save(text: String): Int {
        prefs?.edit()?.putString(KEY_LINKS, text.trim())?.apply()
        return parse(text).size
    }

    /**
     * One stream per line: a show link, or the seller's username (`cardboard47` or
     * `@cardboard47`), optionally followed or preceded by a name and a `*`. A username
     * becomes the seller's profile link - the same for every show they run, where a show
     * link is new each time. Lines with neither are ignored.
     */
    private fun parse(text: String): List<Entry> =
        text.lines()
            .mapNotNull { line ->
                val words = line.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
                val link = words
                    .map { it.trim('*') }
                    .firstOrNull { it.startsWith("http://", true) || it.startsWith("https://", true) }
                if (link == null) {
                    // A username first, then any name for it.
                    val user = words.firstOrNull()?.trim('*')?.removePrefix("@")
                        ?.takeIf { USERNAME.matches(it) } ?: return@mapNotNull null
                    val name = words.drop(1).joinToString(" ").replace("*", "")
                        .trim(' ', '-', '–', '—', ':', '|', '"', '\'').ifEmpty { null }
                    return@mapNotNull Entry(profileLink(user), line.contains('*'), name)
                }
                val name = words
                    .filter { it.trim('*') != link }
                    .joinToString(" ")
                    .replace("*", "")
                    .trim(' ', '-', '–', '—', ':', '|', '"', '\'')
                    .ifEmpty { null }
                Entry(link, line.contains('*'), name)
            }
            .distinctBy { it.link }
            .take(MAX_STREAMS)
}
