package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collection;
import java.util.Iterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$cardAfterTap$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   final BooleanRef $close;
   final BooleanRef $enter;
   final BooleanRef $entered;
   final GiveawayAccessibilityService this$0;

   GiveawayAccessibilityService$cardAfterTap$1(GiveawayAccessibilityService var1, BooleanRef var2, BooleanRef var3, BooleanRef var4) {
      super(1);
      this.this$0 = var1;
      this.$entered = var2;
      this.$enter = var3;
      this.$close = var4;
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      Boolean var8 = false;
      if (var4 && this.this$0.inCardPanel(var1)) {
         String var7;
         String var18;
         label106: {
            CharSequence var5 = var1.getText();
            var7 = "";
            if (var5 != null) {
               var18 = var5.toString();
               if (var18 != null) {
                  String var6 = StringsKt.trim(var18).toString();
                  var18 = var6;
                  if (var6 != null) {
                     break label106;
                  }
               }
            }

            var18 = "";
         }

         CharSequence var9 = var1.getContentDescription();
         String var19 = var7;
         if (var9 != null) {
            String var23 = var9.toString();
            var19 = var7;
            if (var23 != null) {
               var19 = StringsKt.trim(var23).toString();
               if (var19 == null) {
                  var19 = var7;
               }
            }
         }

         var4 = this.this$0.inTopPanel(var1);
         Iterable var10 = GiveawayAccessibilityService.ENTERED_LABELS;
         boolean var13;
         if (var10 instanceof Collection && ((Collection)var10).isEmpty()) {
            var13 = false;
         } else {
            Iterator var11 = var10.iterator();

            while (true) {
               if (!var11.hasNext()) {
                  var13 = false;
                  break;
               }

               var7 = (String)var11.next();
               if (!StringsKt.equals(var18, var7, true) && !StringsKt.equals(var19, var7, true)) {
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

         if (var13) {
            this.$entered.element = true;
         }

         Iterable var21 = GiveawayAccessibilityService.ENTER_LABELS;
         GiveawayAccessibilityService var12 = this.this$0;
         if (var21 instanceof Collection && ((Collection)var21).isEmpty()) {
            var13 = var3;
         } else {
            Iterator var22 = var21.iterator();

            while (true) {
               if (!var22.hasNext()) {
                  var13 = var3;
                  break;
               }

               String var24 = (String)var22.next();
               if ((var4 || var12.isLowerCardLabel(var24))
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

         if (var13) {
            this.$enter.element = true;
         }

         if (StringsKt.equals(var19, "Close", true) && var4) {
            this.$close.element = true;
         }

         return var8;
      } else {
         return var8;
      }
   }
}
