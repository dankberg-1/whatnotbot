package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

final class Rotation$nextRollRow$next$2 extends Lambda<Comparable<?>> implements Function1<Rotation.Slot, Comparable<?>> {
   final long $now;

   Rotation$nextRollRow$next$2(long var1) {
      super(1);
      this.$now = var1;
   }

   public final Comparable<?> invoke(Rotation.Slot var1) {
      Intrinsics.checkNotNullParameter(var1, "it");
      Long var2 = var1.windowFrom();
      if (var2 == null) {
         var2 = this.$now;
      }

      return var2;
   }
}
