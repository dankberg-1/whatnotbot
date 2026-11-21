package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$profileLoading$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$profileLoading$1 INSTANCE = new GiveawayAccessibilityService$profileLoading$1();

   GiveawayAccessibilityService$profileLoading$1() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4) {
         boolean var2;
         label35: {
            CharSequence var5 = var1.getClassName();
            if (var5 != null) {
               String var10 = var5.toString();
               if (var10 != null && StringsKt.endsWith(var10, "ProgressBar", false)) {
                  var2 = true;
                  break label35;
               }
            }

            var2 = false;
         }

         if (!var2) {
            label27: {
               CharSequence var6 = var1.getContentDescription();
               if (var6 != null) {
                  String var7 = var6.toString();
                  if (var7 != null) {
                     String var8 = StringsKt.trim(var7).toString();
                     if (var8 != null && StringsKt.startsWith(var8, "Loading", true)) {
                        var2 = true;
                        break label27;
                     }
                  }
               }

               var2 = false;
            }

            if (!var2) {
               return var3;
            }
         }

         var3 = true;
      }

      return var3;
   }
}
