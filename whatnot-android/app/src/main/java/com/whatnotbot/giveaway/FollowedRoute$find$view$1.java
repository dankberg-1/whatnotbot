package com.whatnotbot.giveaway;

import kotlin.Metadata;
import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Lambda;

final class FollowedRoute$find$view$1 extends Lambda<CharSequence> implements Function1<Integer, CharSequence> {
   final List<FollowedHosts.Label> $labels;

   FollowedRoute$find$view$1(List<FollowedHosts.Label> var1) {
      super(1);
      this.$labels = var1;
   }

   public final CharSequence invoke(Integer var1) {
      int var2 = this.$labels.get(var1).getLeft();
      var1 = this.$labels.get(var1).getTop();
      return var2 + "," + var1;
   }
}
