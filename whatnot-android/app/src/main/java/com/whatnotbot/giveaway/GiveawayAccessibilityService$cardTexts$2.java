package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$cardTexts$2 extends Lambda<CharSequence> implements Function1<AccessibilityNodeInfo, CharSequence> {
   public static final GiveawayAccessibilityService$cardTexts$2 INSTANCE = new GiveawayAccessibilityService$cardTexts$2();

   GiveawayAccessibilityService$cardTexts$2() {
      super(1);
   }

   public final CharSequence invoke(AccessibilityNodeInfo var1) {
      String var4;
      String var5;
      label39: {
         Intrinsics.checkNotNullParameter(var1, "node");
         CharSequence var3 = var1.getText();
         var5 = "";
         if (var3 != null) {
            String var6 = var3.toString();
            if (var6 != null) {
               String var7 = StringsKt.trim(var6).toString();
               if (var7 != null) {
                  boolean var2;
                  if (var7.length() > 0) {
                     var2 = true;
                  } else {
                     var2 = false;
                  }

                  if (!var2) {
                     var7 = null;
                  }

                  var4 = var7;
                  if (var7 != null) {
                     break label39;
                  }
               }
            }
         }

         var3 = var1.getContentDescription();
         if (var3 != null) {
            String var9 = var3.toString();
            if (var9 != null) {
               var4 = StringsKt.trim(var9).toString();
               break label39;
            }
         }

         var4 = "";
      }

      var4 = StringsKt.take(var4, 40);
      String var10 = var5;
      if (var1.isClickable()) {
         var10 = "*";
      }

      return "'" + var4 + "'" + var10;
   }
}
