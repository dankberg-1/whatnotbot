package com.whatnotbot.giveaway;

import android.content.SharedPreferences.Editor;
import java.util.Iterator;
import kotlin.Metadata;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import com.whatnotbot.giveaway.Rotation;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

public final class BotState {
    private static final long HOUR_MS = 3600000;
    private static final String KEY_BOT_ACTIVE = "bot_active";
    private static final String KEY_MODE = "rotation_mode";
    private static final String KEY_RUN_FOR_HOURS = "run_for_hours";
    private static final String KEY_SESSION_END = "session_end";
    private static final String KEY_SESSION_ENTERED = "session_entered_start";
    private static final String KEY_SESSION_ROLLS = "session_rolls_start";
    private static final String KEY_SESSION_START = "session_start";
    private static HudBoard appBoard;
    private static HudBoard board;
    private static long lastEventAt;
    private static long nextCheckAt;
    private static SharedPreferences prefs;
    public static final BotState INSTANCE = new BotState();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final Set<Function0<Unit>> listeners = new LinkedHashSet();
    private static Phase phase = Phase.IDLE;
    private static String lastEvent = "";
    private static String detail = "";
    private static List<HudLine> hud = CollectionsKt.emptyList();
    private static final Set<Function0<Unit>> hudListeners = new LinkedHashSet();

    public enum Phase {
        IDLE,
        WATCHING,
        ENTERING,
        COOLDOWN;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Phase> getEntries() {
            return $ENTRIES;
        }
    }

    public enum Tone {
        ALERT,
        ACTIVE,
        INFO,
        GOOD,
        WARN,
        MUTED,
        NEXT,
        PLAIN;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Tone> getEntries() {
            return $ENTRIES;
        }
    }

    private BotState() {
    }

    public final Phase getPhase() {
        return phase;
    }

    public final String getLastEvent() {
        return lastEvent;
    }

    public final long getLastEventAt() {
        return lastEventAt;
    }

    public final long getNextCheckAt() {
        return nextCheckAt;
    }

    public final String getDetail() {
        return detail;
    }

    public static final /* data */ class HudLine {
        private final boolean big;
        private final boolean bold;
        private final String text;
        private final Tone tone;

        public static /* synthetic */ HudLine copy$default(HudLine hudLine, String str, Tone tone, boolean z, boolean z2, int i, Object obj) {
            if ((i & 1) != 0) {
                str = hudLine.text;
            }
            if ((i & 2) != 0) {
                tone = hudLine.tone;
            }
            if ((i & 4) != 0) {
                z = hudLine.bold;
            }
            if ((i & 8) != 0) {
                z2 = hudLine.big;
            }
            return hudLine.copy(str, tone, z, z2);
        }

        
        public final String component1() {
            return this.text;
        }

        
        public final Tone component2() {
            return this.tone;
        }

        
        public final boolean component3() {
            return this.bold;
        }

        
        public final boolean component4() {
            return this.big;
        }

        public final HudLine copy(String text, Tone tone, boolean bold, boolean big) {
            Intrinsics.checkNotNullParameter(text, "text");
            Intrinsics.checkNotNullParameter(tone, "tone");
            return new HudLine(text, tone, bold, big);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HudLine)) {
                return false;
            }
            HudLine hudLine = (HudLine) other;
            return Intrinsics.areEqual(this.text, hudLine.text) && this.tone == hudLine.tone && this.bold == hudLine.bold && this.big == hudLine.big;
        }

        public int hashCode() {
            return (((((this.text.hashCode() * 31) + this.tone.hashCode()) * 31) + Boolean.hashCode(this.bold)) * 31) + Boolean.hashCode(this.big);
        }

        public String toString() {
            return "HudLine(text=" + this.text + ", tone=" + this.tone + ", bold=" + this.bold + ", big=" + this.big + ")";
        }

        public HudLine(String text, Tone tone, boolean bold, boolean big) {
            Intrinsics.checkNotNullParameter(text, "text");
            Intrinsics.checkNotNullParameter(tone, "tone");
            this.text = text;
            this.tone = tone;
            this.bold = bold;
            this.big = big;
        }

        public /* synthetic */ HudLine(String str, Tone tone, boolean z, boolean z2, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, tone, (i & 4) != 0 ? false : z, (i & 8) != 0 ? false : z2);
        }

        public final String getText() {
            return this.text;
        }

        public final Tone getTone() {
            return this.tone;
        }

        public final boolean getBold() {
            return this.bold;
        }

        public final boolean getBig() {
            return this.big;
        }
    }

    public static final /* data */ class HudBar {
        private final boolean bold;
        private final String clock;
        private final float fraction;
        private final boolean here;
        private final String name;
        private final String note;
        private final float opens;
        private final boolean solid;
        private final String tag;
        private final Tone tone;
        private final boolean window;

        
        public final String component1() {
            return this.name;
        }

        
        public final boolean component10() {
            return this.solid;
        }

        
        public final boolean component11() {
            return this.here;
        }

        
        public final String component2() {
            return this.clock;
        }

        
        public final float component3() {
            return this.fraction;
        }

        
        public final Tone component4() {
            return this.tone;
        }

        
        public final boolean component5() {
            return this.bold;
        }

        
        public final String component6() {
            return this.note;
        }

        
        public final float component7() {
            return this.opens;
        }

        
        public final String component8() {
            return this.tag;
        }

        
        public final boolean component9() {
            return this.window;
        }

        public final HudBar copy(String name, String clock, float fraction, Tone tone, boolean bold, String note, float opens, String tag, boolean window, boolean solid, boolean here) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(clock, "clock");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(tag, "tag");
            return new HudBar(name, clock, fraction, tone, bold, note, opens, tag, window, solid, here);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HudBar)) {
                return false;
            }
            HudBar hudBar = (HudBar) other;
            return Intrinsics.areEqual(this.name, hudBar.name) && Intrinsics.areEqual(this.clock, hudBar.clock) && Float.compare(this.fraction, hudBar.fraction) == 0 && this.tone == hudBar.tone && this.bold == hudBar.bold && Intrinsics.areEqual(this.note, hudBar.note) && Float.compare(this.opens, hudBar.opens) == 0 && Intrinsics.areEqual(this.tag, hudBar.tag) && this.window == hudBar.window && this.solid == hudBar.solid && this.here == hudBar.here;
        }

        public int hashCode() {
            return (((((((((((((((((((this.name.hashCode() * 31) + this.clock.hashCode()) * 31) + Float.hashCode(this.fraction)) * 31) + this.tone.hashCode()) * 31) + Boolean.hashCode(this.bold)) * 31) + (this.note == null ? 0 : this.note.hashCode())) * 31) + Float.hashCode(this.opens)) * 31) + this.tag.hashCode()) * 31) + Boolean.hashCode(this.window)) * 31) + Boolean.hashCode(this.solid)) * 31) + Boolean.hashCode(this.here);
        }

        public String toString() {
            return "HudBar(name=" + this.name + ", clock=" + this.clock + ", fraction=" + this.fraction + ", tone=" + this.tone + ", bold=" + this.bold + ", note=" + this.note + ", opens=" + this.opens + ", tag=" + this.tag + ", window=" + this.window + ", solid=" + this.solid + ", here=" + this.here + ")";
        }

        public HudBar(String name, String clock, float fraction, Tone tone, boolean bold, String note, float opens, String tag, boolean window, boolean solid, boolean here) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(clock, "clock");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(tag, "tag");
            this.name = name;
            this.clock = clock;
            this.fraction = fraction;
            this.tone = tone;
            this.bold = bold;
            this.note = note;
            this.opens = opens;
            this.tag = tag;
            this.window = window;
            this.solid = solid;
            this.here = here;
        }

        public /* synthetic */ HudBar(String str, String str2, float f, Tone tone, boolean z, String str3, float f2, String str4, boolean z2, boolean z3, boolean z4, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, str2, f, tone, z, (i & 32) != 0 ? null : str3, (i & 64) != 0 ? 0.0f : f2, (i & 128) != 0 ? "" : str4, (i & 256) != 0 ? false : z2, (i & 512) != 0 ? false : z3, (i & 1024) != 0 ? false : z4);
        }

        public final String getName() {
            return this.name;
        }

        public final String getClock() {
            return this.clock;
        }

        public final float getFraction() {
            return this.fraction;
        }

        public final Tone getTone() {
            return this.tone;
        }

        public final boolean getBold() {
            return this.bold;
        }

        public final String getNote() {
            return this.note;
        }

        public final float getOpens() {
            return this.opens;
        }

        public final String getTag() {
            return this.tag;
        }

        public final boolean getWindow() {
            return this.window;
        }

        public final boolean getSolid() {
            return this.solid;
        }

        public final boolean getHere() {
            return this.here;
        }
    }

    public static final /* data */ class HudBoard {
        private final String action;
        private final String clock;
        private final String detail;
        private final Float fraction;
        private final String next;
        private final Tone nextTone;
        private final List<HudBar> rows;
        private final Tone tone;

        
        public final String component1() {
            return this.action;
        }

        
        public final String component2() {
            return this.clock;
        }

        
        public final Float component3() {
            return this.fraction;
        }

        
        public final Tone component4() {
            return this.tone;
        }

        public final List<HudBar> component5() {
            return this.rows;
        }

        
        public final String component6() {
            return this.detail;
        }

        
        public final String component7() {
            return this.next;
        }

        
        public final Tone component8() {
            return this.nextTone;
        }

        public final HudBoard copy(String action, String clock, Float fraction, Tone tone, List<HudBar> rows, String detail, String next, Tone nextTone) {
            Intrinsics.checkNotNullParameter(action, "action");
            Intrinsics.checkNotNullParameter(clock, "clock");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(rows, "rows");
            Intrinsics.checkNotNullParameter(detail, "detail");
            Intrinsics.checkNotNullParameter(next, "next");
            Intrinsics.checkNotNullParameter(nextTone, "nextTone");
            return new HudBoard(action, clock, fraction, tone, rows, detail, next, nextTone);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HudBoard)) {
                return false;
            }
            HudBoard hudBoard = (HudBoard) other;
            return Intrinsics.areEqual(this.action, hudBoard.action) && Intrinsics.areEqual(this.clock, hudBoard.clock) && Intrinsics.areEqual((Object) this.fraction, (Object) hudBoard.fraction) && this.tone == hudBoard.tone && Intrinsics.areEqual(this.rows, hudBoard.rows) && Intrinsics.areEqual(this.detail, hudBoard.detail) && Intrinsics.areEqual(this.next, hudBoard.next) && this.nextTone == hudBoard.nextTone;
        }

        public int hashCode() {
            return (((((((((((((this.action.hashCode() * 31) + this.clock.hashCode()) * 31) + (this.fraction == null ? 0 : this.fraction.hashCode())) * 31) + this.tone.hashCode()) * 31) + this.rows.hashCode()) * 31) + this.detail.hashCode()) * 31) + this.next.hashCode()) * 31) + this.nextTone.hashCode();
        }

        public String toString() {
            return "HudBoard(action=" + this.action + ", clock=" + this.clock + ", fraction=" + this.fraction + ", tone=" + this.tone + ", rows=" + this.rows + ", detail=" + this.detail + ", next=" + this.next + ", nextTone=" + this.nextTone + ")";
        }

        public HudBoard(String action, String clock, Float fraction, Tone tone, List<HudBar> rows, String detail, String next, Tone nextTone) {
            Intrinsics.checkNotNullParameter(action, "action");
            Intrinsics.checkNotNullParameter(clock, "clock");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(rows, "rows");
            Intrinsics.checkNotNullParameter(detail, "detail");
            Intrinsics.checkNotNullParameter(next, "next");
            Intrinsics.checkNotNullParameter(nextTone, "nextTone");
            this.action = action;
            this.clock = clock;
            this.fraction = fraction;
            this.tone = tone;
            this.rows = rows;
            this.detail = detail;
            this.next = next;
            this.nextTone = nextTone;
        }

        public /* synthetic */ HudBoard(String str, String str2, Float f, Tone tone, List list, String str3, String str4, Tone tone2, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, str2, f, tone, list, (i & 32) != 0 ? "" : str3, (i & 64) != 0 ? "" : str4, (i & 128) != 0 ? Tone.MUTED : tone2);
        }

        public final String getAction() {
            return this.action;
        }

        public final String getClock() {
            return this.clock;
        }

        public final Float getFraction() {
            return this.fraction;
        }

        public final Tone getTone() {
            return this.tone;
        }

        public final List<HudBar> getRows() {
            return this.rows;
        }

        public final String getDetail() {
            return this.detail;
        }

        public final String getNext() {
            return this.next;
        }

        public final Tone getNextTone() {
            return this.nextTone;
        }
    }

    public final List<HudLine> getHud() {
        return hud;
    }

    public final HudBoard getBoard() {
        return board;
    }

    public final HudBoard getAppBoard() {
        return appBoard;
    }

    public static /* synthetic */ void setHud$default(BotState botState, List list, HudBoard hudBoard, HudBoard hudBoard2, int i, Object obj) {
        if ((i & 2) != 0) {
            hudBoard = null;
        }
        if ((i & 4) != 0) {
            hudBoard2 = hudBoard;
        }
        botState.setHud(list, hudBoard, hudBoard2);
    }

    public final void setHud(List<HudLine> lines, HudBoard board2, HudBoard appBoard2) {
        Intrinsics.checkNotNullParameter(lines, "lines");
        if (Intrinsics.areEqual(hud, lines) && Intrinsics.areEqual(board, board2) && Intrinsics.areEqual(appBoard, appBoard2)) {
            return;
        }
        hud = lines;
        board = board2;
        appBoard = appBoard2;
        mainHandler.post(new Runnable() { // from class: com.whatnotbot.giveaway.BotState$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                BotState.setHud$lambda$0();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setHud$lambda$0() {
        for (Function0 listener : CollectionsKt.toList(hudListeners)) {
            listener.invoke();
        }
    }

    public final void addHudListener(Function0<Unit> listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        hudListeners.add(listener);
    }

    public final void removeHudListener(Function0<Unit> listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        hudListeners.remove(listener);
    }

    public final void setDetail(String text) {
        Intrinsics.checkNotNullParameter(text, "text");
        if (Intrinsics.areEqual(detail, text)) {
            return;
        }
        detail = text;
        notifyListeners();
    }

    public final void init(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (prefs != null) {
            return;
        }
        prefs = context.getApplicationContext().getSharedPreferences(MainActivity.PREFS_NAME, 0);
    }

    public final boolean isActive() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null) {
            return sharedPreferences.getBoolean(KEY_BOT_ACTIVE, false);
        }
        return false;
    }

    public final int getGiveawaysEntered() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null) {
            return sharedPreferences.getInt(MainActivity.KEY_GIVEAWAY_COUNT, 0);
        }
        return 0;
    }

    public final long getSessionStartedAt() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null) {
            return sharedPreferences.getLong(KEY_SESSION_START, 0L);
        }
        return 0L;
    }

    public final long getSessionEndedAt() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null) {
            return sharedPreferences.getLong(KEY_SESSION_END, 0L);
        }
        return 0L;
    }

    public final int getRunForHours() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null) {
            return sharedPreferences.getInt(KEY_RUN_FOR_HOURS, 0);
        }
        return 0;
    }

    public final void setRunForHours(int value) {
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putInt;
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null && (edit = sharedPreferences.edit()) != null && (putInt = edit.putInt(KEY_RUN_FOR_HOURS, value)) != null) {
            putInt.apply();
        }
        notifyListeners();
    }

    private static Rotation.Mode modeMemory = Rotation.Mode.ORIGINAL;

    public final Rotation.Mode getMode() {
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences == null) {
            return modeMemory;
        }
        if (sharedPreferences != null) {
            Rotation.Mode mode = null;
            String name = sharedPreferences.getString(KEY_MODE, null);
            if (name != null) {
                Rotation.Mode[] values = Rotation.Mode.values();
                int length = values.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        break;
                    }
                    Rotation.Mode mode2 = values[i];
                    if (Intrinsics.areEqual(mode2.name(), name)) {
                        mode = mode2;
                        break;
                    }
                    i++;
                }
                if (mode != null) {
                    return mode;
                }
            }
        }
        return Rotation.Mode.ORIGINAL;
    }

    public final void setMode(Rotation.Mode value) {
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putString;
        Intrinsics.checkNotNullParameter(value, "value");
        modeMemory = value;
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null && (edit = sharedPreferences.edit()) != null && (putString = edit.putString(KEY_MODE, value.name())) != null) {
            putString.apply();
        }
        notifyListeners();
    }

    public final long getStopAt() {
        if (!isActive() || getRunForHours() <= 0 || getSessionStartedAt() <= 0) {
            return 0L;
        }
        return getSessionStartedAt() + (getRunForHours() * 3600000);
    }

    public final int getSessionEntered() {
        int giveawaysEntered = getGiveawaysEntered();
        SharedPreferences sharedPreferences = prefs;
        return RangesKt.coerceAtLeast(giveawaysEntered - (sharedPreferences != null ? sharedPreferences.getInt(KEY_SESSION_ENTERED, 0) : 0), 0);
    }

    public final int getSessionRolls() {
        int i = StreamStats.INSTANCE.totalRollsAttended();
        SharedPreferences sharedPreferences = prefs;
        return RangesKt.coerceAtLeast(i - (sharedPreferences != null ? sharedPreferences.getInt(KEY_SESSION_ROLLS, 0) : 0), 0);
    }

    public static /* synthetic */ void setActive$default(BotState botState, boolean z, boolean z2, int i, Object obj) {
        if ((i & 2) != 0) {
            z2 = false;
        }
        botState.setActive(z, z2);
    }

    public final void setActive(boolean active, boolean session) {
        SharedPreferences.Editor putLong;
        SharedPreferences.Editor putLong2;
        SharedPreferences.Editor putInt;
        SharedPreferences.Editor edit;
        if (isActive() == active) {
            return;
        }
        SharedPreferences sharedPreferences = prefs;
        SharedPreferences.Editor editor = (sharedPreferences == null || (edit = sharedPreferences.edit()) == null) ? null : edit.putBoolean(KEY_BOT_ACTIVE, active);
        if (session && active) {
            if (editor != null && (putLong = editor.putLong(KEY_SESSION_START, System.currentTimeMillis())) != null && (putLong2 = putLong.putLong(KEY_SESSION_END, 0L)) != null && (putInt = putLong2.putInt(KEY_SESSION_ENTERED, getGiveawaysEntered())) != null) {
                putInt.putInt(KEY_SESSION_ROLLS, StreamStats.INSTANCE.totalRollsAttended());
            }
        } else if (session && editor != null) {
            editor.putLong(KEY_SESSION_END, System.currentTimeMillis());
        }
        if (editor != null) {
            editor.apply();
        }
        if (!active) {
            phase = Phase.IDLE;
        }
        notifyListeners();
    }

    public final void endSession() {
        SharedPreferences sharedPreferences;
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putLong;
        if (getSessionStartedAt() > 0 && getSessionEndedAt() == 0 && (sharedPreferences = prefs) != null && (edit = sharedPreferences.edit()) != null && (putLong = edit.putLong(KEY_SESSION_END, System.currentTimeMillis())) != null) {
            putLong.apply();
        }
        notifyListeners();
    }

    public final int recordEntry() {
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putInt;
        int total = getGiveawaysEntered() + 1;
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null && (edit = sharedPreferences.edit()) != null && (putInt = edit.putInt(MainActivity.KEY_GIVEAWAY_COUNT, total)) != null) {
            putInt.apply();
        }
        notifyListeners();
        return total;
    }

    public final void resetCount() {
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putInt;
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences != null && (edit = sharedPreferences.edit()) != null && (putInt = edit.putInt(MainActivity.KEY_GIVEAWAY_COUNT, 0)) != null) {
            putInt.apply();
        }
        notifyListeners();
    }

    public final void resetCounts() {
        SharedPreferences.Editor editor;
        SharedPreferences.Editor putLong;
        SharedPreferences.Editor putLong2;
        SharedPreferences.Editor edit;
        SharedPreferences.Editor putInt;
        SharedPreferences.Editor putInt2;
        SharedPreferences sharedPreferences = prefs;
        if (sharedPreferences == null || (edit = sharedPreferences.edit()) == null || (putInt = edit.putInt(MainActivity.KEY_GIVEAWAY_COUNT, 0)) == null || (putInt2 = putInt.putInt(KEY_SESSION_ENTERED, 0)) == null) {
            editor = null;
        } else {
            editor = putInt2.putInt(KEY_SESSION_ROLLS, StreamStats.INSTANCE.totalRollsAttended());
        }
        if (isActive()) {
            if (editor != null && (putLong2 = editor.putLong(KEY_SESSION_START, System.currentTimeMillis())) != null) {
                putLong2.putLong(KEY_SESSION_END, 0L);
            }
        } else if (editor != null && (putLong = editor.putLong(KEY_SESSION_START, 0L)) != null) {
            putLong.putLong(KEY_SESSION_END, 0L);
        }
        if (editor != null) {
            editor.apply();
        }
        notifyListeners();
    }

    public static /* synthetic */ void setPhase$default(BotState botState, Phase phase2, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = null;
        }
        botState.setPhase(phase2, str);
    }

    public final void setPhase(Phase newPhase, String event) {
        Intrinsics.checkNotNullParameter(newPhase, "newPhase");
        boolean changed = (newPhase == phase && event == null) ? false : true;
        phase = newPhase;
        if (event != null) {
            lastEvent = event;
            lastEventAt = System.currentTimeMillis();
        }
        if (changed) {
            notifyListeners();
        }
    }

    public final void setWaiting(long until) {
        phase = Phase.COOLDOWN;
        nextCheckAt = until;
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
        mainHandler.post(new Runnable() { // from class: com.whatnotbot.giveaway.BotState$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BotState.notifyListeners$lambda$3();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void notifyListeners$lambda$3() {
        for (Function0 listener : CollectionsKt.toList(listeners)) {
            listener.invoke();
        }
    }
}
