package org.geysermc.geyser.api.item.custom;

import java.util.OptionalInt;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.TriState;

@Deprecated
public interface CustomItemOptions {
   TriState unbreakable();

   OptionalInt customModelData();

   OptionalInt damagePredicate();

   boolean defaultItem();

   default boolean hasCustomItemOptions() {
      return this.unbreakable() != TriState.NOT_SET || this.customModelData().isPresent() || this.damagePredicate().isPresent();
   }

   static CustomItemOptions.Builder builder() {
      return GeyserApi.api().provider(CustomItemOptions.Builder.class);
   }

   public interface Builder {
      CustomItemOptions.Builder unbreakable(boolean unbreakable);

      CustomItemOptions.Builder customModelData(int customModelData);

      CustomItemOptions.Builder damagePredicate(int damagePredicate);

      CustomItemOptions.Builder defaultItem(boolean defaultItem);

      CustomItemOptions build();
   }
}
