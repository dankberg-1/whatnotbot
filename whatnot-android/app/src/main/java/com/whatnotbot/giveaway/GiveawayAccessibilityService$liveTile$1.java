package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$liveTile$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$liveTile$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var3 = var1.isVisibleToUser();
      boolean var2 = false;
      if (!var3) {
         return false;
      } else {
         String var5;
         String var9;
         label32: {
            CharSequence var4 = var1.getText();
            var5 = "";
            if (var4 != null) {
               var9 = var4.toString();
               if (var9 != null) {
                  String var6 = StringsKt.trim(var9).toString();
                  var9 = var6;
                  if (var6 != null) {
                     break label32;
                  }
               }
            }

            var9 = "";
         }

         CharSequence var10 = var1.getContentDescription();
         String var7 = var5;
         if (var10 != null) {
            String var11 = var10.toString();
            var7 = var5;
            if (var11 != null) {
               var7 = StringsKt.trim(var11).toString();
               if (var7 == null) {
                  var7 = var5;
               }
            }
         }

         if (this.this$0.liveTileLabel.matches(var9)
            || this.this$0.liveTileLabel.matches(var7)) {
            var2 = true;
         }

         return var2;
      }
   }
}
