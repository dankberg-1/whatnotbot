package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

final class GiveawayAccessibilityService$readBadge$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$readBadge$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "it");
      return this.this$0.isGiveawayBadge(var1);
   }
}
