package com.whatnotbot.giveaway;


public final class BadgeReading {
    private final Integer count;
    private final boolean present;

    public BadgeReading(boolean present, Integer count) {
        this.present = present;
        this.count = count;
    }

    public final Integer getCount() {
        return this.count;
    }

    public final boolean getPresent() {
        return this.present;
    }
}
