package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$cardTexts$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$cardTexts$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4 && this.this$0.inCardPanel(var1)) {
         CharSequence var5 = var1.getText();
         boolean var2;
         if (var5 != null && !StringsKt.isBlank(var5)) {
            var2 = false;
         } else {
            var2 = true;
         }

         if (var2) {
            CharSequence var6 = var1.getContentDescription();
            if (var6 != null && !StringsKt.isBlank(var6)) {
               var2 = false;
            } else {
               var2 = true;
            }

            if (var2) {
               return var3;
            }
         }

         var3 = true;
      }

      return var3;
   }
}
