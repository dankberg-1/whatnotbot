package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;

/* synthetic */ class GiveawayAccessibilityService$startScanning$started$1 implements Function1<String, String> {
    final Object receiver;

    GiveawayAccessibilityService$startScanning$started$1(Object obj) {
        this.receiver = obj;
    }

    @Override // kotlin.jvm.functions.Function1
    public final String invoke(String p0) {
        Intrinsics.checkNotNullParameter(p0, "p0");
        return ((Streams) this.receiver).sellerFor(p0);
    }
}
