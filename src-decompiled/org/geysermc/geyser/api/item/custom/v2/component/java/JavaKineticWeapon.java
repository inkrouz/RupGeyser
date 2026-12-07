package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.jspecify.annotations.Nullable;

public interface JavaKineticWeapon {
   @NonNegative
   int delayTicks();

   @Nullable
   JavaKineticWeapon.Condition dismountConditions();

   static JavaKineticWeapon.Builder builder() {
      return GeyserApi.api().provider(JavaKineticWeapon.Builder.class);
   }

   static JavaKineticWeapon.Condition condition(@NonNegative int maxDurationTicks) {
      return condition(maxDurationTicks, 0.0F, 0.0F);
   }

   static JavaKineticWeapon.Condition condition(@NonNegative int maxDurationTicks, float minSpeed, float minRelativeSpeed) {
      return JavaKineticWeapon.Condition.builder(maxDurationTicks).minSpeed(minSpeed).minRelativeSpeed(minRelativeSpeed).build();
   }

   public interface Builder extends GenericBuilder<JavaKineticWeapon> {
      @This
      JavaKineticWeapon.Builder delayTicks(@NonNegative int delayTicks);

      @This
      default JavaKineticWeapon.Builder dismountConditions(JavaKineticWeapon.Condition.Builder dismountConditions) {
         return this.dismountConditions(dismountConditions.build());
      }

      @This
      JavaKineticWeapon.Builder dismountConditions(@Nullable JavaKineticWeapon.Condition dismountConditions);

      JavaKineticWeapon build();
   }

   public interface Condition {
      @NonNegative
      int maxDurationTicks();

      float minSpeed();

      float minRelativeSpeed();

      static JavaKineticWeapon.Condition.Builder builder(@NonNegative int maxDurationTicks) {
         return GeyserApi.api().provider(JavaKineticWeapon.Condition.Builder.class, maxDurationTicks);
      }

      public interface Builder extends GenericBuilder<JavaKineticWeapon.Condition> {
         @This
         JavaKineticWeapon.Condition.Builder minSpeed(float minSpeed);

         @This
         JavaKineticWeapon.Condition.Builder minRelativeSpeed(float minRelativeSpeed);

         JavaKineticWeapon.Condition build();
      }
   }
}
