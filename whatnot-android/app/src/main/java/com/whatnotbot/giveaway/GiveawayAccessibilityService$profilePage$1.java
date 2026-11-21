package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$profilePage$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$profilePage$1 INSTANCE = new GiveawayAccessibilityService$profilePage$1();

   GiveawayAccessibilityService$profilePage$1() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var3 = var1.isVisibleToUser();
      boolean var2 = false;
      Boolean var6 = false;
      if (!var3) {
         return var6;
      } else {
         CharSequence var5 = var1.getText();
         CharSequence var4 = var5;
         if (var5 == null) {
            var4 = var1.getContentDescription();
         }

         if (var4 != null) {
            String var7 = var4.toString();
            if (var7 != null) {
               String var8 = StringsKt.trim(var7).toString();
               if (var8 != null) {
                  if (StringsKt.equals(var8, "Shows", true) || StringsKt.equals(var8, "Reviews", true) || StringsKt.contains(var8, "Followers", true)) {
                     var2 = true;
                  }

                  return var2;
               }
            }
         }

         return var6;
      }
   }
}
