package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum CardState {
    LIVE,
    SPENT,
    UNKNOWN;

    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

    public static EnumEntries<CardState> getEntries() {
        return $ENTRIES;
    }
}
