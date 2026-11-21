package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collection;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$entryTarget$2 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$entryTarget$2(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4 && this.this$0.inCardPanel(var1)) {
         String var6;
         String var10;
         label54: {
            CharSequence var5 = var1.getText();
            var6 = "";
            if (var5 != null) {
               var10 = var5.toString();
               if (var10 != null) {
                  String var7 = StringsKt.trim(var10).toString();
                  var10 = var7;
                  if (var7 != null) {
                     break label54;
                  }
               }
            }

            var10 = "";
         }

         CharSequence var13 = var1.getContentDescription();
         String var8 = var6;
         if (var13 != null) {
            String var14 = var13.toString();
            var8 = var6;
            if (var14 != null) {
               var8 = StringsKt.trim(var14).toString();
               if (var8 == null) {
                  var8 = var6;
               }
            }
         }

         Iterable var11 = GiveawayAccessibilityService.ENTERED_LABELS;
         if (!(var11 instanceof Collection) || !((Collection)var11).isEmpty()) {
            for (String var12 : (Iterable<String>) var11) {
               boolean var2;
               if (!StringsKt.equals(var10, var12, true) && !StringsKt.equals(var8, var12, true)) {
                  var2 = false;
               } else {
                  var2 = true;
               }

               if (var2) {
                  var3 = true;
                  break;
               }
            }
         }

         return var3;
      } else {
         return false;
      }
   }
}
