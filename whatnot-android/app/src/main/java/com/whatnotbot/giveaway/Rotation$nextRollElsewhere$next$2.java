package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

final class Rotation$nextRollElsewhere$next$2 extends Lambda<Comparable<?>> implements Function1<Rotation.Slot, Comparable<?>> {
   final long $now;

   Rotation$nextRollElsewhere$next$2(long var1) {
      super(1);
      this.$now = var1;
   }

   public final Comparable<?> invoke(Rotation.Slot var1) {
      Intrinsics.checkNotNullParameter(var1, "it");
      long var4 = this.$now;
      Long var6 = var1.windowFrom();
      long var2;
      if (var6 != null) {
         var2 = var6;
      } else {
         var2 = this.$now;
      }

      return Math.max(var4, var2);
   }
}
