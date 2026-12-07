package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaAttackRange {
   @IntRange(
      from = 0L,
      to = 64L
   )
   float minReach();

   @IntRange(
      from = 0L,
      to = 64L
   )
   float maxReach();

   @IntRange(
      from = 0L,
      to = 64L
   )
   float minCreativeReach();

   @IntRange(
      from = 0L,
      to = 64L
   )
   float maxCreativeReach();

   @IntRange(
      from = 0L,
      to = 1L
   )
   float hitboxMargin();

   static JavaAttackRange.Builder builder() {
      return GeyserApi.api().provider(JavaAttackRange.Builder.class);
   }

   public interface Builder extends GenericBuilder<JavaAttackRange> {
      @This
      JavaAttackRange.Builder minReach(@IntRange(from = 0L,to = 64L) float minReach);

      @This
      JavaAttackRange.Builder maxReach(@IntRange(from = 0L,to = 64L) float maxReach);

      @This
      JavaAttackRange.Builder minCreativeReach(@IntRange(from = 0L,to = 64L) float minCreativeReach);

      @This
      JavaAttackRange.Builder maxCreativeReach(@IntRange(from = 0L,to = 64L) float maxCreativeReach);

      @This
      JavaAttackRange.Builder hitboxMargin(@IntRange(from = 0L,to = 1L) float hitboxMargin);

      JavaAttackRange build();
   }
}
