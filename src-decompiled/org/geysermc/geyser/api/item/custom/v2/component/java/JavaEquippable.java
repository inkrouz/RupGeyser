package org.geysermc.geyser.api.item.custom.v2.component.java;

import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.GenericBuilder;

public interface JavaEquippable {
   JavaEquippable.EquipmentSlot slot();

   static JavaEquippable.Builder builder() {
      return GeyserApi.api().provider(JavaEquippable.Builder.class);
   }

   static JavaEquippable of(JavaEquippable.EquipmentSlot slot) {
      return builder().slot(slot).build();
   }

   public interface Builder extends GenericBuilder<JavaEquippable> {
      @This
      JavaEquippable.Builder slot(JavaEquippable.EquipmentSlot slot);

      JavaEquippable build();
   }

   public static enum EquipmentSlot {
      HEAD,
      CHEST,
      LEGS,
      FEET,
      BODY,
      SADDLE;
   }
}
