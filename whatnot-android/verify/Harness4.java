import android.graphics.Rect;
import android.view.accessibility.AccessibilityNodeInfo;
import java.lang.reflect.*;
import java.util.*;

/** One real stream screen from the old phone, stretched to a 1080-wide phone with a taller status bar: can the bot read it. */
public class Harness4 {
    public static void main(String[] a) throws Exception {
        float sc = Float.parseFloat(a[1]); int off = Integer.parseInt(a[2]);
        List<List<String[]>> screens = Harness3.screens(a[0]);
        Class<?> svc = Class.forName("com.whatnotbot.giveaway.GiveawayAccessibilityService");
        Object service = svc.getDeclaredConstructor().newInstance();
        for (int s = 1; s < screens.size(); s++) {
            List<String[]> rows = new ArrayList<>();
            for (String[] r : screens.get(s)) {
                String[] c = r.clone();
                c[5] = "" + Math.round(Integer.parseInt(r[5]) * sc); c[7] = "" + Math.round(Integer.parseInt(r[7]) * sc);
                c[6] = "" + (Math.round(Integer.parseInt(r[6]) * sc) + off); c[8] = "" + (Math.round(Integer.parseInt(r[8]) * sc) + off);
                rows.add(c);
            }
            Harness3.rnd = new Random(1);
            AccessibilityNodeInfo root = Harness3.build(rows, false);
            for (String m : new String[]{"readHeader", "cardTitle", "readBadge", "isCardOpen", "entryTarget", "hasChatBox"}) {
                Method mm = svc.getDeclaredMethod(m, AccessibilityNodeInfo.class); mm.setAccessible(true);
                System.out.println("screen " + s + " " + m + " -> " + Harness3.show(mm.invoke(service, root)));
            }
        }
    }
}
