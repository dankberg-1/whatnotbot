package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$liveTile$3 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$liveTile$3 INSTANCE = new GiveawayAccessibilityService$liveTile$3();

   GiveawayAccessibilityService$liveTile$3() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4) {
         CharSequence var6 = var1.getText();
         CharSequence var5 = var6;
         if (var6 == null) {
            var5 = var1.getContentDescription();
         }

         boolean var2;
         label23: {
            if (var5 != null) {
               String var7 = var5.toString();
               if (var7 != null) {
                  String var8 = StringsKt.trim(var7).toString();
                  if (var8 != null && StringsKt.equals(var8, "Live", true)) {
                     var2 = true;
                     break label23;
                  }
               }
            }

            var2 = false;
         }

         if (var2) {
            var3 = true;
         }
      }

      return var3;
   }
}
