package org.geysermc.geyser.platform.spigot.world.manager;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.data.MappingData;
import com.viaversion.viaversion.api.protocol.ProtocolPathEntry;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.List;
import java.util.Objects;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.GeyserSpigotPlugin;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.GeyserSession;

public class GeyserSpigotLegacyNativeWorldManager extends GeyserSpigotNativeWorldManager {
   private final Int2IntMap oldToNewBlockId;

   public GeyserSpigotLegacyNativeWorldManager(GeyserSpigotPlugin plugin, boolean isPaper) {
      super(plugin, isPaper);
      IntList allBlockStates = this.adapter.getAllBlockStates();
      this.oldToNewBlockId = new Int2IntOpenHashMap(allBlockStates.size());
      ProtocolVersion serverVersion = plugin.getServerProtocolVersion();
      List<ProtocolPathEntry> protocolList = Via.getManager()
         .getProtocolManager()
         .getProtocolPath(GameProtocol.getJavaProtocolVersion(), serverVersion.getVersion());
      Objects.requireNonNull(protocolList, "protocolList cannot be null");

      for (int oldBlockId : allBlockStates) {
         int newBlockId = oldBlockId;

         for (int i = protocolList.size() - 1; i >= 0; i--) {
            MappingData mappingData = protocolList.get(i).protocol().getMappingData();
            if (mappingData != null) {
               newBlockId = mappingData.getNewBlockStateId(newBlockId);
            }
         }

         this.oldToNewBlockId.put(oldBlockId, newBlockId);
      }
   }

   @Override
   public int getBlockAt(GeyserSession session, int x, int y, int z) {
      int nativeBlockId = super.getBlockAt(session, x, y, z);
      return this.oldToNewBlockId.getOrDefault(nativeBlockId, nativeBlockId);
   }

   @Override
   public boolean isLegacy() {
      return true;
   }
}
