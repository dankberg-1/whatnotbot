package android.content.res;
import android.util.DisplayMetrics;
public class Resources {
    final DisplayMetrics dm = new DisplayMetrics();
    public Resources() { dm.widthPixels = Integer.getInteger("w", 720); dm.heightPixels = Integer.getInteger("h", 1600); dm.density = 2.0f; dm.densityDpi = 320; dm.scaledDensity = 2.0f; }
    public int getDimensionPixelSize(int id) { return Integer.getInteger("sb", 48); }
    public DisplayMetrics getDisplayMetrics() { return dm; }
    public String getString(int id) { return "str" + id; }
    public String getString(int id, Object... a) { return "str" + id + java.util.Arrays.toString(a); }
    public int getIdentifier(String n, String t, String p) { return Integer.getInteger("sb", 0) > 0 && n.equals("status_bar_height") ? 1 : 0; }
}
