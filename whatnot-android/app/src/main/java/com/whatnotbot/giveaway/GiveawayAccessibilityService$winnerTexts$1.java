package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collection;
import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

final class GiveawayAccessibilityService$winnerTexts$1 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$winnerTexts$1 INSTANCE = new GiveawayAccessibilityService$winnerTexts$1();

   GiveawayAccessibilityService$winnerTexts$1() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo var1) {
      Intrinsics.checkNotNullParameter(var1, "node");
      boolean var4 = var1.isVisibleToUser();
      boolean var3 = false;
      if (var4) {
         Iterable var6 = CollectionsKt.listOfNotNull(new CharSequence[]{var1.getText(), var1.getContentDescription()});
         boolean var8;
         if (var6 instanceof Collection && ((Collection)var6).isEmpty()) {
            var8 = false;
         } else {
            Iterator var5 = var6.iterator();

            while (true) {
               if (!var5.hasNext()) {
                  var8 = false;
                  break;
               }

               CharSequence var7 = (CharSequence)var5.next();
               if (var7.length() <= 80 && GiveawayAccessibilityService.WINNER_WORD.containsMatchIn(var7)) {
                  var8 = true;
               } else {
                  var8 = false;
               }

               if (var8) {
                  var8 = true;
                  break;
               }
            }
         }

         if (var8) {
            var3 = true;
         }
      }

      return var3;
   }
}
