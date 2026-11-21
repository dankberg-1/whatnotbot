package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collection;
import java.util.Iterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$isCardOpen$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$isCardOpen$1(GiveawayAccessibilityService var1) {
      super(1);
      this.this$0 = var1;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var3 = var1.isVisibleToUser();
      boolean var4 = false;
      if (var3 && this.this$0.inCardPanel(var1)) {
         String var8;
         String var18;
         label104: {
            CharSequence var6 = var1.getText();
            var8 = "";
            if (var6 != null) {
               var18 = var6.toString();
               if (var18 != null) {
                  String var7 = StringsKt.trim(var18).toString();
                  var18 = var7;
                  if (var7 != null) {
                     break label104;
                  }
               }
            }

            var18 = "";
         }

         CharSequence var9 = var1.getContentDescription();
         String var19 = var8;
         if (var9 != null) {
            String var23 = var9.toString();
            var19 = var8;
            if (var23 != null) {
               var19 = StringsKt.trim(var23).toString();
               if (var19 == null) {
                  var19 = var8;
               }
            }
         }

         boolean var5 = this.this$0.inTopPanel(var1);
         Iterable var20 = GiveawayAccessibilityService.ENTER_LABELS;
         GiveawayAccessibilityService var10 = this.this$0;
         boolean var13;
         if (var20 instanceof Collection && ((Collection)var20).isEmpty()) {
            var13 = false;
         } else {
            Iterator var21 = var20.iterator();

            while (true) {
               if (!var21.hasNext()) {
                  var13 = false;
                  break;
               }

               String var24 = (String)var21.next();
               if ((var5 || var10.isLowerCardLabel(var24))
                  && (StringsKt.equals(var18, var24, true) || StringsKt.equals(var19, var24, true))) {
                  var13 = true;
               } else {
                  var13 = false;
               }

               if (var13) {
                  var13 = true;
                  break;
               }
            }
         }

         if (!var13) {
            Iterable var11 = GiveawayAccessibilityService.ENTERED_LABELS;
            if (var11 instanceof Collection && ((Collection)var11).isEmpty()) {
               var13 = false;
            } else {
               Iterator var22 = var11.iterator();

               while (true) {
                  if (!var22.hasNext()) {
                     var13 = false;
                     break;
                  }

                  String var12 = (String)var22.next();
                  if (!StringsKt.equals(var18, var12, true) && !StringsKt.equals(var19, var12, true)) {
                     var13 = false;
                  } else {
                     var13 = true;
                  }

                  if (var13) {
                     var13 = true;
                     break;
                  }
               }
            }

            if (!var13) {
               if (!StringsKt.equals(var19, "Close", true)) {
                  return var4;
               }

               if (!var5) {
                  return var4;
               }
            }
         }

         var3 = true;
         return var3;
      } else {
         return false;
      }
   }
}
