package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

public final /* data */ class ListedShow {
    private final long inMs;
    private final String label;

    public static /* synthetic */ ListedShow copy$default(ListedShow listedShow, String str, long j, int i, Object obj) {
        if ((i & 1) != 0) {
            str = listedShow.label;
        }
        if ((i & 2) != 0) {
            j = listedShow.inMs;
        }
        return listedShow.copy(str, j);
    }

    
    public final String component1() {
        return this.label;
    }

    
    public final long component2() {
        return this.inMs;
    }

    public final ListedShow copy(String label, long inMs) {
        Intrinsics.checkNotNullParameter(label, "label");
        return new ListedShow(label, inMs);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ListedShow)) {
            return false;
        }
        ListedShow listedShow = (ListedShow) other;
        return Intrinsics.areEqual(this.label, listedShow.label) && this.inMs == listedShow.inMs;
    }

    public int hashCode() {
        return (this.label.hashCode() * 31) + Long.hashCode(this.inMs);
    }

    public String toString() {
        return "ListedShow(label=" + this.label + ", inMs=" + this.inMs + ")";
    }

    public ListedShow(String label, long inMs) {
        Intrinsics.checkNotNullParameter(label, "label");
        this.label = label;
        this.inMs = inMs;
    }

    public final long getInMs() {
        return this.inMs;
    }

    public final String getLabel() {
        return this.label;
    }
}
