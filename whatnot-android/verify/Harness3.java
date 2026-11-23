import android.graphics.Rect;
import android.view.accessibility.AccessibilityNodeInfo;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Feeds real and mutated Whatnot screens to every screen-reading method of the service, printing results, to compare two builds. */
public class Harness3 {
    static final String[] VOCAB = {"Giveaway", "1,189 Entries", "12 Entries", "0 Entries", "Enter Giveaway", "Follow Host & Enter Giveaway",
        "You're in the Giveaway", "You’re in the Giveaway", "Close", "Giveaway Winner 🎉", "joe won the giveaway", "LIVE · 1.2K", "Live • 88",
        "Say something…", "Continue in app", "Show ended", "This show has ended", "Leave", "joehollywood", "wethehobby", "Followed Hosts",
        "For You", "7:30 PM", "Tomorrow 9:00 PM", "Terms & Conditions", "A HOLLYWOOD x KREAM GIVEAWAY  #3", "GIVEAWAY #12", "123",
        "Giveaway 45", "giveaway", "Buy Now", "Shop", "Home", "Search Whatnot", "Not now", "Got it", "Live", "Starting soon", "Share"};
    static Random rnd;

    static List<List<String[]>> screens(String log) throws Exception {
        List<List<String[]>> out = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(log));
        Pattern node = Pattern.compile("^( +)(\\S+)(.*?)Rect\\((-?\\d+), (-?\\d+) - (-?\\d+), (-?\\d+)\\)\\s*$");
        List<String[]> cur = null;
        for (String l : lines) {
            if (l.contains("--- node dump") || l.contains("--- probe")) { cur = new ArrayList<>(); out.add(cur); continue; }
            if (cur == null) continue;
            Matcher m = node.matcher(l);
            if (!m.matches()) { if (!l.startsWith(" ")) cur = null; continue; }
            String rest = m.group(3);
            cur.add(new String[]{String.valueOf(m.group(1).length()), m.group(2), field(rest, "text"), field(rest, "desc"),
                String.valueOf(rest.contains("clickable=true")), m.group(4), m.group(5), m.group(6), m.group(7), String.valueOf(rest.contains("scrolls"))});
        }
        return out;
    }

    static String field(String s, String k) {
        Matcher m = Pattern.compile(k + "='(.*?)'(?= \\w+=| Rect| clickable| ?$| picked| scrolls| id=| extras=)").matcher(s);
        return m.find() && !m.group(1).isEmpty() ? m.group(1) : null;
    }

    static AccessibilityNodeInfo build(List<String[]> rows, boolean mutate) {
        AccessibilityNodeInfo root = new AccessibilityNodeInfo();
        root.bounds = new Rect(0, 0, 720, 1600);
        Deque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[]{-1, root});
        for (String[] r : rows) {
            if (mutate && rnd.nextInt(12) == 0) continue;
            AccessibilityNodeInfo n = new AccessibilityNodeInfo();
            n.cls = "android.widget." + r[1];
            n.text = r[2]; n.desc = r[3]; n.clickable = Boolean.parseBoolean(r[4]); n.scrollable = Boolean.parseBoolean(r[9]);
            n.bounds = new Rect(Integer.parseInt(r[5]), Integer.parseInt(r[6]), Integer.parseInt(r[7]), Integer.parseInt(r[8]));
            if (mutate) {
                int k = rnd.nextInt(14);
                if (k == 0) n.text = VOCAB[rnd.nextInt(VOCAB.length)];
                if (k == 1) n.desc = VOCAB[rnd.nextInt(VOCAB.length)];
                if (k == 2) n.clickable = !n.clickable;
                if (k == 3) n.visible = false;
                if (k == 4) { int dy = rnd.nextInt(400) - 200; n.bounds.top += dy; n.bounds.bottom += dy; }
            }
            int depth = Integer.parseInt(r[0]);
            while (stack.size() > 1 && (int) stack.peek()[0] >= depth) stack.pop();
            AccessibilityNodeInfo p = (AccessibilityNodeInfo) stack.peek()[1];
            n.parent = p; p.kids.add(n);
            stack.push(new Object[]{depth, n});
        }
        if (mutate) {
            int extra = rnd.nextInt(4);
            for (int i = 0; i < extra; i++) {
                AccessibilityNodeInfo n = new AccessibilityNodeInfo();
                n.text = rnd.nextBoolean() ? VOCAB[rnd.nextInt(VOCAB.length)] : null;
                n.desc = n.text == null ? VOCAB[rnd.nextInt(VOCAB.length)] : null;
                n.clickable = rnd.nextBoolean();
                int x = rnd.nextInt(700), y = rnd.nextInt(1500);
                n.bounds = new Rect(x, y, x + 20 + rnd.nextInt(300), y + 20 + rnd.nextInt(100));
                AccessibilityNodeInfo p = root.kids.isEmpty() || rnd.nextBoolean() ? root : root.kids.get(rnd.nextInt(root.kids.size()));
                n.parent = p; p.kids.add(n);
            }
        }
        return root;
    }

    static void collect(AccessibilityNodeInfo n, List<AccessibilityNodeInfo> all) { all.add(n); for (AccessibilityNodeInfo k : n.kids) collect(k, all); }

    static String show(Object o) {
        if (o == null) return "null";
        if (o instanceof Object[]) return Arrays.deepToString((Object[]) o);
        if (o instanceof kotlin.Pair) return "(" + show(((kotlin.Pair<?, ?>) o).getFirst()) + "," + show(((kotlin.Pair<?, ?>) o).getSecond()) + ")";
        if (o instanceof Collection) { StringBuilder b = new StringBuilder("["); for (Object x : (Collection<?>) o) b.append(show(x)).append(','); return b.append(']').toString(); }
        String s = o.toString();
        if (s.matches(".*\\$?\\w+@[0-9a-f]+$")) {
            StringBuilder b = new StringBuilder(o.getClass().getSimpleName()).append('{');
            for (Field f : o.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                try { b.append(f.getName()).append('=').append(show(f.get(o))).append(' '); } catch (Exception e) { b.append("?"); }
            }
            return b.append('}').toString();
        }
        return s;
    }

    public static void main(String[] a) throws Exception {
        Class<?> svc = Class.forName("com.whatnotbot.giveaway.GiveawayAccessibilityService");
        Object service = svc.getDeclaredConstructor().newInstance();
        List<Method> ms = new ArrayList<>();
        for (Method m : svc.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 0 || p[0] != AccessibilityNodeInfo.class || m.isSynthetic() || m.getName().contains("$")) continue;
            boolean ok = true;
            for (int i = 1; i < p.length; i++) if (!(p[i] == boolean.class || p[i] == int.class || p[i] == String.class || p[i] == long.class)) ok = false;
            if (ok) { m.setAccessible(true); ms.add(m); }
        }
        ms.sort(Comparator.comparing(m -> m.getName() + m.getParameterCount()));
        StringBuilder out = new StringBuilder();
        for (Method m : ms) out.append("method ").append(m.getName()).append(Arrays.toString(m.getParameterTypes())).append('\n');
        List<List<String[]>> real = screens(a[0]);
        int variants = Integer.parseInt(a[1]);
        for (int s = 0; s < real.size(); s++) {
            for (int v = 0; v <= variants; v++) {
                rnd = new Random(s * 100_000L + v);
                AccessibilityNodeInfo root = build(real.get(s), v > 0);
                List<AccessibilityNodeInfo> all = new ArrayList<>();
                collect(root, all);
                out.append("=== screen ").append(s).append(" variant ").append(v).append(" nodes ").append(all.size()).append('\n');
                for (Method m : ms) {
                    for (int pick = 0; pick < 3; pick++) {
                        AccessibilityNodeInfo target = pick == 0 ? root : all.get(rnd.nextInt(all.size()));
                        Object[] args = new Object[m.getParameterCount()];
                        args[0] = target;
                        Class<?>[] p = m.getParameterTypes();
                        for (int i = 1; i < p.length; i++) {
                            args[i] = p[i] == boolean.class ? (Object) rnd.nextBoolean() : p[i] == int.class ? (Object) rnd.nextInt(4)
                                : p[i] == long.class ? (Object) (long) rnd.nextInt(5000) : VOCAB[rnd.nextInt(VOCAB.length)];
                        }
                        AccessibilityNodeInfo.actions.setLength(0);
                        String r;
                        try { r = show(m.invoke(service, args)); } catch (InvocationTargetException e) { r = "THREW " + e.getCause(); }
                        out.append(m.getName()).append(pick).append(" -> ").append(r).append(AccessibilityNodeInfo.actions.length() > 0 ? " ACTIONS " + AccessibilityNodeInfo.actions.toString().replace('\n', ';') : "").append('\n');
                    }
                }
            }
        }
        System.out.print(out);
    }
}
