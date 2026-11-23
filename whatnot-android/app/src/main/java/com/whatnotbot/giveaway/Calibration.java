package com.whatnotbot.giveaway;

import android.content.SharedPreferences.Editor;
import java.util.Iterator;
import kotlin.Metadata;
import kotlin.Pair;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;

public final class Calibration {
    private static final String KEY_PREFIX = "calibration_";
    private static boolean capturing;
    private static Target nextTarget;
    private static SharedPreferences prefs;
    public static final Calibration INSTANCE = new Calibration();
    /** Built-in positions, measured on a phone 720 pixels wide; scaled to this phone's width. */
    private static final Map<Target, Point> DEFAULTS = MapsKt.mapOf(TuplesKt.to(Target.OPEN, new Point(642, 279)), TuplesKt.to(Target.ENTER, new Point(394, 336)), TuplesKt.to(Target.DISMISS, new Point(644, 251)));
    private static final int DEFAULTS_WIDTH = 720;

    /** This phone's screen, in pixels. */
    private static int screenW = DEFAULTS_WIDTH;
    private static int screenH = 1600;

    /** Where a position the bot uses comes from. */
    public enum Source {
        /** Recorded on this phone. */
        MEASURED,
        /** Recorded on a phone with a different screen: not used. */
        OTHER_SCREEN,
        /** Nothing recorded: the built-in position, scaled to this screen. */
        DEFAULT
    }
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final Set<Function0<Unit>> listeners = new LinkedHashSet();

    public enum Target {
        OPEN,
        ENTER,
        DISMISS;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Target> getEntries() {
            return $ENTRIES;
        }
    }

    private Calibration() {
    }

    public final boolean getCapturing() {
        return capturing;
    }

    public final Target getNextTarget() {
        return nextTarget;
    }

    public final void init(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (prefs != null) {
            return;
        }
        prefs = context.getApplicationContext().getSharedPreferences(MainActivity.PREFS_NAME, 0);
        android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
        if (dm != null && dm.widthPixels > 0) {
            screenW = dm.widthPixels;
            screenH = dm.heightPixels;
        }
    }

    public final int getScreenW() {
        return screenW;
    }

    public final int getScreenH() {
        return screenH;
    }

    /** The built-in position for [target], scaled from a 720-pixel-wide screen to this one. */
    public final Point defaultPoint(Target target) {
        Point p = DEFAULTS.get(target);
        return new Point(p.x * screenW / DEFAULTS_WIDTH, p.y * screenW / DEFAULTS_WIDTH);
    }

    /** The screen width a position was recorded on, or -1 if none recorded or recorded before sizes were kept. */
    public final int recordedWidth(Target target) {
        return prefs == null ? -1 : prefs.getInt(KEY_PREFIX + target.name() + "_w", -1);
    }

    public final int recordedHeight(Target target) {
        return prefs == null ? -1 : prefs.getInt(KEY_PREFIX + target.name() + "_h", -1);
    }

    public final Source source(Target target) {
        if (prefs == null || prefs.getInt(KEY_PREFIX + target.name() + "_x", -1) < 0) {
            return Source.DEFAULT;
        }
        int w = recordedWidth(target);
        // Recorded before screen sizes were kept (app-45 or earlier): it may be another phone's,
        // copied over with the app's data, so it is not trusted.
        if (w < 0) {
            return Source.OTHER_SCREEN;
        }
        return w == screenW && recordedHeight(target) == screenH ? Source.MEASURED : Source.OTHER_SCREEN;
    }

    /** Saves [target]'s position as recorded on this phone. */
    public final void save(Target target, int x, int y) {
        if (prefs == null) {
            return;
        }
        prefs.edit()
            .putInt(KEY_PREFIX + target.name() + "_x", x)
            .putInt(KEY_PREFIX + target.name() + "_y", y)
            .putInt(KEY_PREFIX + target.name() + "_w", screenW)
            .putInt(KEY_PREFIX + target.name() + "_h", screenH)
            .apply();
        notifyListeners();
    }

    /** Recording on or off, and the step it is on: set by the recorder, which pauses the bot. */
    public final void setRecording(boolean on, Target step) {
        capturing = on;
        nextTarget = on ? step : null;
        notifyListeners();
    }

    public final Point point(Target target) {
        Intrinsics.checkNotNullParameter(target, "target");
        SharedPreferences saved = prefs;
        if (saved == null || source(target) != Source.MEASURED) {
            return defaultPoint(target);
        }
        int x = saved.getInt(KEY_PREFIX + target.name() + "_x", -1);
        int y = saved.getInt(KEY_PREFIX + target.name() + "_y", -1);
        return (x < 0 || y < 0) ? defaultPoint(target) : new Point(x, y);
    }

    public final boolean isCaptured(Target target) {
        Intrinsics.checkNotNullParameter(target, "target");
        return source(target) == Source.MEASURED;
    }

    public final boolean isCalibrated() {
        for (Target target : Target.values()) {
            if (!INSTANCE.isCaptured(target)) {
                return false;
            }
        }
        return true;
    }

    public final void begin() {
        capturing = true;
        nextTarget = Target.OPEN;
        notifyListeners();
    }

    public final void cancel() {
        capturing = false;
        nextTarget = null;
        notifyListeners();
    }

    public final Target record(int x, int y) {
        SharedPreferences.Editor edit;
        Target target = nextTarget;
        if (target == null) {
            return null;
        }
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null && (edit = sharedPreferences.edit()) != null) {
            SharedPreferences.Editor putInt = edit.putInt(KEY_PREFIX + target.name() + "_x", x);
            if (putInt != null) {
                SharedPreferences.Editor putInt2 = putInt.putInt(KEY_PREFIX + target.name() + "_y", y);
                if (putInt2 != null) {
                    putInt2.apply();
                }
            }
        }
        nextTarget = (Target) CollectionsKt.firstOrNull(ArraysKt.drop(Target.values(), target.ordinal() + 1));
        if (nextTarget == null) {
            capturing = false;
        }
        notifyListeners();
        return target;
    }

    public final void reset() {
        SharedPreferences sharedPreferences = prefs;
        SharedPreferences.Editor editor = sharedPreferences != null ? sharedPreferences.edit() : null;
        if (editor == null) {
            return;
        }
        for (Target target : Target.values()) {
            editor.remove(KEY_PREFIX + target.name() + "_x");
            editor.remove(KEY_PREFIX + target.name() + "_y");
            editor.remove(KEY_PREFIX + target.name() + "_w");
            editor.remove(KEY_PREFIX + target.name() + "_h");
        }
        editor.apply();
        capturing = false;
        nextTarget = null;
        notifyListeners();
    }

    public final void addListener(Function0<Unit> listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        listeners.add(listener);
    }

    public final void removeListener(Function0<Unit> listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        listeners.remove(listener);
    }

    private final void notifyListeners() {
        mainHandler.post(new Runnable() { // from class: com.whatnotbot.giveaway.Calibration$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Calibration.notifyListeners$lambda$2();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void notifyListeners$lambda$2() {
        Iterable $this$forEach$iv = CollectionsKt.toList(listeners);
        for (Object element$iv : $this$forEach$iv) {
            Function0 it = (Function0) element$iv;
            it.invoke();
        }
    }
}
