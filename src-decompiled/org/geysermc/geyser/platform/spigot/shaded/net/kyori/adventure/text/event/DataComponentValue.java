package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.nbt.api.BinaryTagHolder;

public interface DataComponentValue {
   static DataComponentValue.Removed removed() {
      return RemovedDataComponentValueImpl.REMOVED;
   }

   public interface Removed extends DataComponentValue {
   }

   public interface TagSerializable extends DataComponentValue {
      BinaryTagHolder asBinaryTag();
   }
}
