package org.geysermc.geyser.item.components;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;

public enum Rarity {
   COMMON("common", 'f'),
   UNCOMMON("uncommon", 'e'),
   RARE("rare", 'b'),
   EPIC("epic", 'd');

   private final String name;
   private final char color;
   private static final Rarity[] VALUES = values();

   private Rarity(final String name, char chatColor) {
      this.name = name;
      this.color = chatColor;
   }

   @NonNull
   public static Rarity fromId(Integer id) {
      return VALUES.length > id ? VALUES[id] : VALUES[0];
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public char getColor() {
      return this.color;
   }
}
