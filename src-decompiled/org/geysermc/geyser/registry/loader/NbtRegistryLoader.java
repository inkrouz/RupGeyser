package org.geysermc.geyser.registry.loader;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.geysermc.geyser.GeyserImpl;

public class NbtRegistryLoader implements RegistryLoader<String, NbtMap> {
   public NbtMap load(String input) {
      try {
         NbtMap var3;
         try (NBTInputStream nbtInputStream = NbtUtils.createNetworkReader(GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input), true, true)) {
            var3 = (NbtMap)nbtInputStream.readTag();
         }

         return var3;
      } catch (Exception var7) {
         throw new AssertionError("Failed to load registrations for " + input, var7);
      }
   }
}
