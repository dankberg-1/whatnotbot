import com.whatnotbot.giveaway.*;
import java.util.*;

/** Fuzzes the Followed Hosts readers and drives the Followed Hosts route, printing everything, to compare two builds. */
public class Harness2 {
    static StringBuilder out = new StringBuilder();
    static Random rnd;
    static String[] WORDS = {"Home", "For You", "Followed Hosts", "Sports Cards", "LIVE · 1.2K", "Live • 345", "live·12k", "7:30 PM", "10:05 am", "345", "1.2K", "88", "Giveaway", "Shop", "@cardz", "Search Whatnot"};

    static String name() {
        String[] base = {"wethehobby", "joehollywood", "elite_rips", "adudehits", "bleacher.breaks", "game-corps", "x1", "12345", "home", "followed"};
        return base[rnd.nextInt(base.length)] + (rnd.nextInt(3) == 0 ? String.valueOf(rnd.nextInt(99)) : "");
    }

    static List<FollowedHosts.Label> screen(int w, int h) {
        List<FollowedHosts.Label> l = new ArrayList<>();
        int tiles = 1 + rnd.nextInt(6);
        for (int i = 0; i < tiles; i++) {
            int col = i % 2, row = i / 2;
            int left = 20 + col * (w / 2) + rnd.nextInt(30), top = 300 + row * 420 + rnd.nextInt(40);
            l.add(new FollowedHosts.Label(name(), left + rnd.nextInt(40), top, left + 200, top + 30));
            String live = rnd.nextInt(4) == 0 ? WORDS[7 + rnd.nextInt(2)] : WORDS[4 + rnd.nextInt(3)];
            l.add(new FollowedHosts.Label(live, left + rnd.nextInt(20) - 10, top + 30 + rnd.nextInt(40), left + 150, top + 70 + rnd.nextInt(40)));
            if (rnd.nextBoolean()) l.add(new FollowedHosts.Label(WORDS[9 + rnd.nextInt(3)], left + 100, top + 40, left + 160, top + 70));
        }
        int noise = rnd.nextInt(5);
        for (int i = 0; i < noise; i++) {
            int left = rnd.nextInt(w), top = rnd.nextInt(h);
            l.add(new FollowedHosts.Label(rnd.nextBoolean() ? WORDS[rnd.nextInt(WORDS.length)] : name(), left, top, left + 80, top + 30));
        }
        Collections.shuffle(l, rnd);
        return l;
    }

    public static void main(String[] a) {
        rnd = new Random(42);
        FollowedHosts f = FollowedHosts.INSTANCE;
        for (int k = 0; k < 4000; k++) {
            int w = 720 + rnd.nextInt(400), h = 1400 + rnd.nextInt(800);
            List<FollowedHosts.Label> l = screen(w, h);
            out.append(k).append(" marks=").append(f.liveMarks(l, w, h))
               .append(" live=").append(f.liveHosts(l, w, h))
               .append(" coming=").append(f.comingHosts(l, w, h));
            for (FollowedHosts.Label x : l) {
                out.append(" [").append(x.getText()).append(" L").append(f.isLive(x.getText())).append(" H").append(f.hasLive(x.getText()))
                   .append(" of=").append(f.liveLabelOf(x.getText(), l, w, h)).append(']');
            }
            String header = rnd.nextBoolean() ? name() + " | 5.0 | 1d" : (rnd.nextBoolean() ? "@" + name() : WORDS[rnd.nextInt(WORDS.length)]);
            out.append(" header=").append(f.hostFromHeader(rnd.nextInt(10) == 0 ? null : header)).append('\n');
        }
        route();
        System.out.print(out);
    }

    // A Followed Hosts page: a grid of tiles, scrolled; tapping a host's tile opens their stream.
    static void route() {
        for (int seed = 1; seed <= 40; seed++) {
            rnd = new Random(seed);
            int n = 3 + rnd.nextInt(14);
            List<String> hosts = new ArrayList<>();
            for (int i = 0; i < n; i++) hosts.add("host" + i + "_" + rnd.nextInt(9));
            final int W = 720, H = 1600;
            final int[] offset = {0};
            final boolean[] onPage = {rnd.nextInt(4) != 0};
            final String[] stream = {null};
            final long[] now = {0};
            final boolean stuck = rnd.nextInt(5) == 0;
            final boolean tabNeeded = rnd.nextInt(3) == 0;
            final boolean[] tab = {!tabNeeded};
            final List<FollowedHosts.Label> shown = new ArrayList<>();
            FollowedRoute.PageLook look = new FollowedRoute.PageLook() {
                public Boolean canScroll(boolean down) { return rnd.nextInt(6) == 0 ? null : (down ? offset[0] < n * 210 : offset[0] > 0); }
                public boolean chatBox() { return stream[0] != null; }
                public int getHeight() { return H; }
                public int getWidth() { return W; }
                public List<FollowedHosts.Label> labels() {
                    shown.clear();
                    if (!onPage[0] || stream[0] != null) return shown;
                    shown.add(new FollowedHosts.Label("Followed Hosts", 212, 244, 347, 267));
                    if (!tab[0]) return shown;
                    for (int i = 0; i < n; i++) {
                        int top = 420 + (i / 2) * 420 - offset[0], left = 20 + (i % 2) * 360;
                        if (top < 400 || top > H - 200) continue;
                        shown.add(new FollowedHosts.Label(hosts.get(i), left + 50, top, left + 250, top + 30));
                        shown.add(new FollowedHosts.Label("LIVE · " + (i + 1) + "K", left, top + 40, left + 120, top + 80));
                    }
                    return shown;
                }
                public void pressShow(int label, boolean tap) {
                    out.append(now[0]).append(" press ").append(label).append(tap).append('\n');
                    if (label < 0 || label >= shown.size()) return;
                    String text = shown.get(label).getText();
                    int idx = label > 0 && text.startsWith("LIVE") ? hosts.indexOf(shown.get(label - 1).getText()) : hosts.indexOf(text);
                    if (idx >= 0 && rnd.nextInt(5) != 0) stream[0] = hosts.get(idx);
                }
                public void pressTab() { out.append(now[0]).append(" tab\n"); tab[0] = true; }
                public void scroll(boolean down, int way) {
                    out.append(now[0]).append(" scroll ").append(down).append(way).append('\n');
                    if (stuck && way == 0) return;
                    offset[0] = Math.max(0, Math.min(n * 210, offset[0] + (down ? 700 : -700)));
                }
                public String streamHost() { return stream[0]; }
                public boolean tabShown() { return onPage[0] && stream[0] == null; }
            };
            FollowedRoute.RouteHands hands = new FollowedRoute.RouteHands() {
                public void dump(String why) { out.append(now[0]).append(" dump ").append(why).append('\n'); }
                public void log(String m) { out.append(now[0]).append(" log ").append(m).append('\n'); }
                public boolean openHome() { out.append(now[0]).append(" home\n"); onPage[0] = true; stream[0] = null; offset[0] = 0; return true; }
                public boolean openProfile(String host) { out.append(now[0]).append(" profile ").append(host).append('\n'); return true; }
                public void pressBack() { out.append(now[0]).append(" back\n"); if (stream[0] != null) { stream[0] = null; onPage[0] = rnd.nextInt(3) != 0; } }
            };
            FollowedRoute r = new FollowedRoute(hands, () -> hosts);
            out.append("=== route ").append(seed).append(" hosts ").append(hosts).append('\n');
            for (int target = 0; target < Math.min(n, 6); target++) {
                String host = hosts.get(rnd.nextInt(n));
                now[0] += 1000;
                out.append(now[0]).append(" start ").append(host).append(" -> ").append(r.start(host, look, now[0])).append('\n');
                for (int t = 0; t < 120 && r.getActive(); t++) {
                    now[0] += 500;
                    r.tick(look, now[0]);
                }
                out.append(now[0]).append(" end active=").append(r.getActive()).append(" host=").append(r.getHost())
                   .append(" failures=").append(r.getFailures()).append(" givenUp=").append(r.getGivenUp()).append(" on=").append(stream[0]).append('\n');
                if (stream[0] != null && stream[0].equals(host)) r.stop(true);
                if (rnd.nextInt(4) == 0) r.notOnPage(List.of(hosts.get(0)), now[0]);
            }
        }
    }
}
