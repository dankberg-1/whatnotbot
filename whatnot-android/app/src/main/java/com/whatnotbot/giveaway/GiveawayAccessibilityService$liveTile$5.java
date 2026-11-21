package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$liveTile$5 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$liveTile$5 INSTANCE = new GiveawayAccessibilityService$liveTile$5();

   GiveawayAccessibilityService$liveTile$5() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "it");
      boolean var5 = var1.isVisibleToUser();
      boolean var4 = false;
      boolean var3 = var4;
      if (var5) {
         CharSequence var7 = var1.getText();
         CharSequence var6 = var7;
         if (var7 == null) {
            var6 = var1.getContentDescription();
         }

         boolean var2;
         if (var6 != null && !StringsKt.isBlank(var6)) {
            var2 = false;
         } else {
            var2 = true;
         }

         var3 = var4;
         if (!var2) {
            var3 = true;
         }
      }

      return var3;
   }
}
