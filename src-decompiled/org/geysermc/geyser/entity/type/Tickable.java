package org.geysermc.geyser.entity.type;

public interface Tickable {
   default void drawTick() {
   }

   void tick();
}
