package org.geysermc.geyser.entity.type;

public interface Leashable {
   void setLeashHolderBedrockId(long bedrockId);

   long leashHolderBedrockId();

   default boolean canBeLeashed() {
      return true;
   }

   default boolean isLeashed() {
      return this.leashHolderBedrockId() != -1L;
   }
}
