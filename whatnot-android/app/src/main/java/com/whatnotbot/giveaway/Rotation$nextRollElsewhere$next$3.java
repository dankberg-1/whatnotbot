package com.whatnotbot.giveaway;

import kotlin.Metadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

final class Rotation$nextRollElsewhere$next$3 extends Lambda<Comparable<?>> implements Function1<Rotation.Slot, Comparable<?>> {
   public static final Rotation$nextRollElsewhere$next$3 INSTANCE = new Rotation$nextRollElsewhere$next$3();

   Rotation$nextRollElsewhere$next$3() {
      super(1);
   }

   public final Comparable<?> invoke(Rotation.Slot var1) {
      Intrinsics.checkNotNullParameter(var1, "it");
      return var1.rollBy();
   }
}
