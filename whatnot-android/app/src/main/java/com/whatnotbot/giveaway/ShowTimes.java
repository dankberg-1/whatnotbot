package com.whatnotbot.giveaway;

import kotlin.Metadata;
import java.util.Calendar;
import java.util.TimeZone;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

public final class ShowTimes {
    public static final ShowTimes INSTANCE = new ShowTimes();
    private static final Regex START = new Regex("(?i)\\b(today|tomorrow)\\b[\\s,]*(?:at\\s+)?(\\d{1,2}):(\\d{2})\\s*([ap])\\.?\\s?m\\b");

    private ShowTimes() {
    }

    public static /* synthetic */ Long startsIn$default(ShowTimes showTimes, String str, long j, TimeZone timeZone, int i, Object obj) {
        if ((i & 4) != 0) {
            timeZone = TimeZone.getDefault();
            Intrinsics.checkNotNullExpressionValue(timeZone, "getDefault(...)");
        }
        return showTimes.startsIn(str, j, timeZone);
    }

    public final Long startsIn(String label, long nowMs, TimeZone zone) {
        Intrinsics.checkNotNullParameter(label, "label");
        Intrinsics.checkNotNullParameter(zone, "zone");
        MatchResult m = START.find(label, 0);
        if (m == null) {
            return null;
        }
        int hour = Integer.parseInt(m.getGroupValues().get(2));
        int minute = Integer.parseInt(m.getGroupValues().get(3));
        if (!(1 <= hour && hour < 13) || minute > 59) {
            return null;
        }
        Calendar $this$startsIn_u24lambda_u240 = Calendar.getInstance(zone);
        $this$startsIn_u24lambda_u240.setTimeInMillis(nowMs);
        if (StringsKt.equals(m.getGroupValues().get(1), "tomorrow", true)) {
            $this$startsIn_u24lambda_u240.add(6, 1);
        }
        $this$startsIn_u24lambda_u240.set(11, (hour % 12) + (StringsKt.equals(m.getGroupValues().get(4), "p", true) ? 12 : 0));
        $this$startsIn_u24lambda_u240.set(12, minute);
        $this$startsIn_u24lambda_u240.set(13, 0);
        $this$startsIn_u24lambda_u240.set(14, 0);
        return Long.valueOf($this$startsIn_u24lambda_u240.getTimeInMillis() - nowMs);
    }
}
