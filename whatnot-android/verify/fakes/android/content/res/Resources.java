package android.content.res;
import android.util.DisplayMetrics;
public class Resources {
    final DisplayMetrics dm = new DisplayMetrics();
    public Resources() { dm.widthPixels = 720; dm.heightPixels = 1600; dm.density = 2.0f; dm.densityDpi = 320; dm.scaledDensity = 2.0f; }
    public DisplayMetrics getDisplayMetrics() { return dm; }
    public String getString(int id) { return "str" + id; }
    public String getString(int id, Object... a) { return "str" + id + java.util.Arrays.toString(a); }
    public int getIdentifier(String n, String t, String p) { return 0; }
}
