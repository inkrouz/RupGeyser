package org.geysermc.geyser.api.util;

import org.jspecify.annotations.Nullable;

public enum CreativeCategory {
   ALL("all", 0),
   CONSTRUCTION("construction", 1),
   NATURE("nature", 2),
   EQUIPMENT("equipment", 3),
   ITEMS("items", 4),
   ITEM_COMMAND_ONLY("item_command_only", 5),
   NONE("none", 6);

   private final String bedrockName;
   private final int id;

   private CreativeCategory(String bedrockName, int id) {
      this.bedrockName = bedrockName;
      this.id = id;
   }

   public String bedrockName() {
      return this.bedrockName;
   }

   public int id() {
      return this.id;
   }

   @Nullable
   public static CreativeCategory fromName(String name) {
      for (CreativeCategory category : values()) {
         if (category.bedrockName.equals(name)) {
            return category;
         }
      }

      return null;
   }
}
