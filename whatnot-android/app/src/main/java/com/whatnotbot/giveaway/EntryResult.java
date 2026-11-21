package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

public final class EntryResult {
    private final boolean blocked;
    private final boolean entryFailed;
    private final boolean failed;
    private final CardState firstCard;
    private final boolean inGiveaway;
    private final boolean interrupted;
    private final long readAt;
    private final String title;
    private final boolean unverified;

    public EntryResult(boolean inGiveaway, CardState firstCard, boolean failed, boolean interrupted, boolean blocked, boolean entryFailed, boolean unverified, String title, long readAt) {
        Intrinsics.checkNotNullParameter(firstCard, "firstCard");
        this.inGiveaway = inGiveaway;
        this.firstCard = firstCard;
        this.failed = failed;
        this.interrupted = interrupted;
        this.blocked = blocked;
        this.entryFailed = entryFailed;
        this.unverified = unverified;
        this.title = title;
        this.readAt = readAt;
    }

    public /* synthetic */ EntryResult(boolean z, CardState cardState, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6, String str, long j, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(z, cardState, (i & 4) != 0 ? false : z2, (i & 8) != 0 ? false : z3, (i & 16) != 0 ? !z : z4, (i & 32) != 0 ? false : z5, (i & 64) != 0 ? false : z6, (i & 128) != 0 ? null : str, (i & 256) != 0 ? 0L : j);
    }

    public final boolean getInGiveaway() {
        return this.inGiveaway;
    }

    public final CardState getFirstCard() {
        return this.firstCard;
    }

    public final boolean getFailed() {
        return this.failed;
    }

    public final boolean getInterrupted() {
        return this.interrupted;
    }

    public final boolean getBlocked() {
        return this.blocked;
    }

    public final boolean getEntryFailed() {
        return this.entryFailed;
    }

    public final boolean getUnverified() {
        return this.unverified;
    }

    public final String getTitle() {
        return this.title;
    }

    public final long getReadAt() {
        return this.readAt;
    }
}
