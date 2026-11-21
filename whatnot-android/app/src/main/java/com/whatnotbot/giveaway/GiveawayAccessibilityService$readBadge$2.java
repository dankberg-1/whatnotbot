package com.whatnotbot.giveaway;

import kotlin.Metadata;
import android.view.accessibility.AccessibilityNodeInfo;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.text.StringsKt;

final class GiveawayAccessibilityService$readBadge$2 extends Lambda<Boolean> implements Function1<AccessibilityNodeInfo, Boolean> {
   public static final GiveawayAccessibilityService$readBadge$2 INSTANCE = new GiveawayAccessibilityService$readBadge$2();

   GiveawayAccessibilityService$readBadge$2() {
      super(1);
   }

   public final Boolean invoke(AccessibilityNodeInfo node) {
      Intrinsics.checkNotNullParameter(node, "node");
      CharSequence raw = node.getText();
      String text = raw == null ? "" : StringsKt.trim(raw.toString()).toString();
      if (text.length() == 0) return false;
      for (int k = 0; k < text.length(); k++) {
         if (!Character.isDigit(text.charAt(k))) return false;
      }
      return true;
   }
}
