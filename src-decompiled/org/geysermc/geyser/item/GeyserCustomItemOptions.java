package org.geysermc.geyser.item;

import java.util.OptionalInt;
import org.geysermc.geyser.api.item.custom.CustomItemOptions;
import org.geysermc.geyser.api.util.TriState;

@Deprecated
public record GeyserCustomItemOptions(TriState unbreakable, OptionalInt customModelData, OptionalInt damagePredicate, boolean defaultItem)
   implements CustomItemOptions {
   public static class Builder implements CustomItemOptions.Builder {
      private TriState unbreakable = TriState.NOT_SET;
      private OptionalInt customModelData = OptionalInt.empty();
      private OptionalInt damagePredicate = OptionalInt.empty();
      private boolean defaultItem = false;

      public GeyserCustomItemOptions.Builder unbreakable(boolean unbreakable) {
         if (unbreakable) {
            this.unbreakable = TriState.TRUE;
         } else {
            this.unbreakable = TriState.FALSE;
         }

         return this;
      }

      public GeyserCustomItemOptions.Builder customModelData(int customModelData) {
         this.customModelData = OptionalInt.of(customModelData);
         return this;
      }

      public GeyserCustomItemOptions.Builder damagePredicate(int damagePredicate) {
         this.damagePredicate = OptionalInt.of(damagePredicate);
         return this;
      }

      public GeyserCustomItemOptions.Builder defaultItem(boolean defaultItem) {
         this.defaultItem = defaultItem;
         return this;
      }

      @Override
      public CustomItemOptions build() {
         return new GeyserCustomItemOptions(this.unbreakable, this.customModelData, this.damagePredicate, this.defaultItem);
      }
   }
}
