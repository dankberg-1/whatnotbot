package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$clickClose$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$clickClose$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      if (var1.isVisibleToUser() && var1.isClickable() && this.this$0.inTopPanel(var1)) {
         CharSequence var3 = var1.getContentDescription();
         String var4;
         if (var3 != null) {
            var4 = var3.toString();
         } else {
            var4 = null;
         }

         boolean var2 = true;
         if (StringsKt.equals(var4, "Close", true)) {
            return var2;
         }
      }

      boolean var5 = false;
      return var5;
   }
}
