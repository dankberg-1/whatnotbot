package android.content;
import android.content.res.Resources;
/** Just enough of a context for the screen readers: a 720x1600 screen. */
public abstract class ContextWrapper extends Context {
    static final Resources RES = new Resources();
    public ContextWrapper(Context base) {}
    public ContextWrapper() {}
    public Resources getResources() { return RES; }
    public String getPackageName() { return "com.whatnotbot.giveaway"; }
    public Context getApplicationContext() { return this; }
    public Context getBaseContext() { return this; }
    public java.io.File getExternalFilesDir(String type) { return null; }
}
