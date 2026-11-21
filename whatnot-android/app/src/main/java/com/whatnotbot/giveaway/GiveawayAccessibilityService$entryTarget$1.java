package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collection;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$entryTarget$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$entryTarget$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4 && this.this$0.inCardPanel(var1)) {
         String var7;
         String var11;
         label67: {
            CharSequence var5 = var1.getText();
            var7 = "";
            if (var5 != null) {
               var11 = var5.toString();
               if (var11 != null) {
                  String var6 = StringsKt.trim(var11).toString();
                  var11 = var6;
                  if (var6 != null) {
                     break label67;
                  }
               }
            }

            var11 = "";
         }

         CharSequence var8 = var1.getContentDescription();
         String var12 = var7;
         if (var8 != null) {
            String var15 = var8.toString();
            var12 = var7;
            if (var15 != null) {
               var12 = StringsKt.trim(var15).toString();
               if (var12 == null) {
                  var12 = var7;
               }
            }
         }

         if (this.this$0.inTopPanel(var1)) {
            if (this.this$0.isEnterLabel(var11) || this.this$0.isEnterLabel(var12)) {
               var3 = true;
            }
         } else {
            Iterable var13 = GiveawayAccessibilityService.ENTER_LABELS;
            GiveawayAccessibilityService var9 = this.this$0;
            if (!(var13 instanceof Collection) || !((Collection)var13).isEmpty()) {
               for (String var16 : (Iterable<String>) var13) {
                  boolean var2;
                  if (!var9.isLowerCardLabel(var16)
                     || !StringsKt.equals(var11, var16, true) && !StringsKt.equals(var12, var16, true)) {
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
         }

         return var3;
      } else {
         return false;
      }
   }
}
