package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

public final class FollowedStart {
    public static final long BACK_MS = 20000;
    public static final long BACK_WAIT_MS = 3000;
    public static final long FRONT_WAIT_MS = 8000;
    public static final long GIVE_UP_MS = 30000;
    public static final long HOME_AGAIN_MS = 12000;
    public static final long HOME_BUTTON_MS = 4000;
    public static final int OPENS_MAX = 4;
    public static final long SETTLE_MS = 1500;
    private long frontSince;
    private boolean homeAgain;
    private boolean homeOpened;
    private int opens;
    private long stepAt;
    private long tabSince;
    private boolean triedBack;
    private boolean triedHome;

    public enum Act {
        WAIT,
        OPEN_HOME,
        BACK_OUT_OF_STREAM,
        PRESS_TAB,
        PRESS_HOME,
        BACK,
        NO_WHATNOT,
        NO_TAB;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Act> getEntries() {
            return $ENTRIES;
        }
    }

    public static final class Seen {
        private final boolean home;
        private final boolean stream;
        private final boolean tab;
        private final boolean whatnot;

        public Seen(boolean whatnot, boolean tab, boolean home, boolean stream) {
            this.whatnot = whatnot;
            this.tab = tab;
            this.home = home;
            this.stream = stream;
        }

        public /* synthetic */ Seen(boolean z, boolean z2, boolean z3, boolean z4, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(z, (i & 2) != 0 ? false : z2, (i & 4) != 0 ? false : z3, (i & 8) != 0 ? false : z4);
        }

        public final boolean getHome() {
            return this.home;
        }

        public final boolean getStream() {
            return this.stream;
        }

        public final boolean getTab() {
            return this.tab;
        }

        public final boolean getWhatnot() {
            return this.whatnot;
        }
    }

    public final boolean getHomeOpened() {
        return this.homeOpened;
    }

    public final int getOpens() {
        return this.opens;
    }

    public final long frontFor(long now) {
        if (this.frontSince == 0) {
            return 0L;
        }
        return now - this.frontSince;
    }

    public final Act begin(Seen seen, long now) {
        Intrinsics.checkNotNullParameter(seen, "seen");
        this.stepAt = now;
        this.frontSince = 0L;
        this.tabSince = 0L;
        this.triedHome = false;
        this.homeAgain = false;
        this.triedBack = false;
        return (seen.getWhatnot() && seen.getStream()) ? Act.BACK_OUT_OF_STREAM : openHome(now);
    }

    public final Act step(Seen seen, long now) {
        Intrinsics.checkNotNullParameter(seen, "seen");
        boolean whatnot = seen.getWhatnot();
        long j = SETTLE_MS;
        if (!whatnot) {
            this.frontSince = 0L;
            this.tabSince = 0L;
            if (this.homeOpened) {
                j = 8000;
            }
            long wait = j;
            return now - this.stepAt < wait ? Act.WAIT : this.opens >= 4 ? Act.NO_WHATNOT : openHome(now);
        }
        if (this.frontSince == 0) {
            this.frontSince = now;
        }
        long front = now - this.frontSince;
        if (seen.getTab()) {
            if (this.tabSince == 0) {
                this.tabSince = now;
            }
            return now - this.tabSince >= SETTLE_MS ? Act.PRESS_TAB : Act.WAIT;
        }
        this.tabSince = 0L;
        if (!this.homeOpened && front >= 3000) {
            return openHome(now);
        }
        if (front >= 30000) {
            return Act.NO_TAB;
        }
        if (front >= 20000 && !this.triedBack) {
            this.triedBack = true;
            return Act.BACK;
        }
        if (front >= 12000 && !this.homeAgain) {
            this.homeAgain = true;
            this.opens++;
            return Act.OPEN_HOME;
        }
        if (front >= 4000 && !this.triedHome && seen.getHome()) {
            this.triedHome = true;
            return Act.PRESS_HOME;
        }
        if (front >= 4000 && !this.triedHome && seen.getStream()) {
            this.triedHome = true;
            return Act.BACK_OUT_OF_STREAM;
        }
        return Act.WAIT;
    }

    private final Act openHome(long now) {
        this.homeOpened = true;
        this.opens++;
        this.stepAt = now;
        return Act.OPEN_HOME;
    }
}
