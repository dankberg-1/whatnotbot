import com.whatnotbot.giveaway.*;
import java.util.*;
import kotlin.jvm.functions.Function1;

/** Drives the rotation through a simulated hour and prints every decision, for comparing two builds. */
public class Harness {
    static final long T0 = 1_000_000L, ROLL = 300_000L;
    static StringBuilder out = new StringBuilder();
    static long now;

    static class Host {
        String name; long gapMin, gapMax; boolean ended;
        long postAt = -1, rollAt = -1, lastRoll = -1, coverUntil = -1, offlineFrom = Long.MAX_VALUE, offlineTo = Long.MAX_VALUE; int id = 0; boolean locked;
        Host(String n, long a, long b, boolean e) { name = n; gapMin = a; gapMax = b; ended = e; }
    }

    public static void main(String[] a) {
        int seeds = Integer.parseInt(a[0]), minutes = Integer.parseInt(a[1]);
        for (int seed = 1; seed <= seeds; seed++) run(seed, minutes);
        System.out.print(out);
    }

    static void run(int seed, int minutes) {
        StreamStats.INSTANCE.resetMemory();
        HostBook.INSTANCE.resetMemory();
        Random rnd = new Random(seed);
        long[][] habits = {{1000, 10000}, {60000, 300000}, {10000, 40000}, {1000, 60000}, {2400000, 5400000}, {60000, 300000}, {5000, 20000}, {30000, 90000}};
        List<Host> hosts = new ArrayList<>();
        List<Streams.Entry> entries = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Host h = new Host("host" + i, habits[i][0], habits[i][1], i == 4 && seed % 2 == 0);
            if (seed % 3 == 0 && i == 6) { h.offlineFrom = T0 + 600_000; h.offlineTo = T0 + 2_400_000; }
            // first giveaway posted some time in the 5 minutes before the start, or soon after
            h.postAt = T0 - rnd.nextInt(300_000) + (rnd.nextBoolean() ? 0 : 200_000);
            h.rollAt = h.postAt + ROLL; h.id = 1;
            hosts.add(h);
            boolean profiles = seed % 2 == 1;
            entries.add(new Streams.Entry(profiles ? "https://www.whatnot.com/user/" + h.name : "https://www.whatnot.com/live/s" + i, i == 2, profiles ? null : h.name));
        }
        final Host[] on = {null};
        final long[] loadedAt = {0};
        final boolean[] entryPending = {false};
        final boolean[] onProfile = {false};
        final Set<String> entered = new HashSet<>();
        out.append("=== seed ").append(seed).append('\n');
        RotationEnv env = new RotationEnv() {
            public boolean busy() { return false; }
            public void closeEndedPopup() {}
            public void dumpScreen(String why) { out.append(t()).append(" DUMP ").append(why).append('\n'); }
            public void log(String m) { out.append(t()).append(' ').append(m).append('\n'); }
            public boolean openLink(String link) {
                if (link.contains("/user/")) {
                    int i = Integer.parseInt(link.substring(link.lastIndexOf('t') + 1));
                    on[0] = hosts.get(i); onProfile[0] = true;
                } else {
                    int i = Integer.parseInt(link.substring(link.lastIndexOf('s') + 1));
                    on[0] = hosts.get(i); onProfile[0] = false;
                }
                loadedAt[0] = now + 3000 + rnd.nextInt(1500);
                out.append(t()).append(" OPEN ").append(on[0].name).append(onProfile[0] ? " profile" : "").append('\n');
                return true;
            }
            public boolean openLiveShow(int attempt) {
                if (!onProfile[0] || on[0] == null || offline(on[0])) return false;
                onProfile[0] = false; loadedAt[0] = now + 2500 + rnd.nextInt(1500);
                out.append(t()).append(" LIVESHOW ").append(on[0].name).append(" try ").append(attempt).append('\n');
                return true;
            }
            public void pressBack() { out.append(t()).append(" BACK\n"); }
            public void rememberSeller(String link, String seller) {}
            public void startEntry() { entryPending[0] = true; }
        };
        Rotation rot = new Rotation(env);
        rot.setMode(System.getProperty("mode","FAST_FURIOUS").equals("ORIGINAL") ? Rotation.Mode.ORIGINAL : Rotation.Mode.FAST_FURIOUS);
        Function1<String, String> seller = l -> null;
        now = T0;
        out.append(rot.start(entries, seller)).append('\n');
        long end = T0 + minutes * 60_000L;
        for (now = T0; now < end; now += 1000) {
            for (Host h : hosts) {
                if (now >= h.rollAt && h.rollAt > 0) {
                    String key = h.name + "#" + h.id;
                    boolean present = on[0] == h && now >= loadedAt[0];
                    out.append(t()).append(" WORLD roll ").append(key).append(entered.contains(key) ? (present ? " attended" : " missed") : " not-in").append('\n');
                    h.lastRoll = h.rollAt; h.rollAt = -1;
                    h.postAt = now + h.gapMin + (long) (rnd.nextDouble() * (h.gapMax - h.gapMin));
                }
                if (h.rollAt < 0 && now >= h.postAt) {
                    h.id++; h.rollAt = h.postAt + ROLL; h.locked = rnd.nextInt(20) == 0;
                    if (rnd.nextInt(10) == 0) h.coverUntil = -2;
                }
                if (h.coverUntil == -2 && h.rollAt > 0 && now >= h.postAt + 120_000) h.coverUntil = now + 8000 + rnd.nextInt(6000);
            }
            Host h = on[0];
            boolean loaded = h != null && now >= loadedAt[0] && !onProfile[0] && !offline(h);
            boolean profileShown = h != null && now >= loadedAt[0] && onProfile[0];
            final Host cur = h;
            Screen screen = new Screen() {
                public BadgeReading badge() {
                    if (!loaded || cur.ended || cur.rollAt < 0 || now < cur.postAt || now < cur.coverUntil) return new BadgeReading(false, null);
                    return new BadgeReading(true, (int) Math.min(400, (now - cur.postAt) / 1000 * 3));
                }
                public Boolean badgeSaysIn() {
                    if (!loaded || cur.rollAt < 0 || (now / 7000) % 3 == 0) return null;
                    return entered.contains(cur.name + "#" + cur.id);
                }
                public boolean chatBox() { return loaded && !cur.ended; }
                public boolean ended() { return loaded && cur.ended; }
                public String header() { return loaded ? cur.name + " | 5.0" : null; }
                public boolean infoPage() { return false; }
                public ProfileView profile() {
                    if (!profileShown) return null;
                    boolean live = !offline(cur) && !cur.ended;
                    return new ProfileView(live, false, false, live ? List.of() : List.of(new ListedShow("Tomorrow 9:00 PM", 3_600_000L)));
                }
                public boolean showsName(String n) { return false; }
                public String strayGiveawayLabels() { return null; }
                public List<String> winnerTexts() {
                    return loaded && cur.lastRoll > 0 && now - cur.lastRoll < 6000 ? List.of("Giveaway Winner 🎉") : List.of();
                }
            };
            rot.tick(screen, now);
            if ((now - T0) % 5000 == 0) {
                out.append(t()).append(" BOARD ").append(rot.board(now)).append('\n');
                out.append(t()).append(" SCORE ").append(rot.scoreboard(now, entered.size())).append('\n');
                out.append(t()).append(" ACTION ").append(rot.action(now)).append('\n');
            }
            if (entryPending[0]) {
                entryPending[0] = false;
                now += 3000;
                boolean up = loaded && cur.rollAt > 0 && now < cur.rollAt && !cur.locked;
                boolean failed = up && rnd.nextInt(25) == 0;
                if (failed) up = false;
                if (up) entered.add(cur.name + "#" + cur.id);
                out.append(t()).append(" ENTRY ").append(up ? cur.name + "#" + cur.id : "none").append('\n');
                boolean blocked = loaded && cur.rollAt > 0 && cur.locked;
                rot.entryFinished(new EntryResult(up, up || blocked || failed ? CardState.LIVE : CardState.SPENT, false, false, blocked, failed, false,
                        up ? "GIVEAWAY #" + cur.id : null, now), now);
            }
        }
        out.append(rot.getStats().report()).append('\n');
    }

    static boolean offline(Host h) { return now >= h.offlineFrom && now < h.offlineTo; }

    static String t() { long s = (now - T0) / 1000; return String.format("%02d:%02d", s / 60, s % 60); }
}
