package org.geysermc.geyser.session.cache;

import java.util.Map;
import java.util.WeakHashMap;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.GlobalPos;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.LodestoneTracker;

public final class LodestoneCache {
   private final Map<GeyserItemStack, LodestoneCache.LodestonePos> activeLodestones = new WeakHashMap<>();
   private final Int2ObjectMap<LodestoneCache.LodestonePos> lodestones = new Int2ObjectOpenHashMap<>();
   private int id = 1;

   public void cacheInventoryItem(GeyserItemStack itemStack, LodestoneTracker tracker) {
      GlobalPos position = tracker.getPos();
      if (position != null) {
         int x = position.getX();
         int y = position.getY();
         int z = position.getZ();
         Key dim = position.getDimension();

         for (LodestoneCache.LodestonePos pos : this.activeLodestones.values()) {
            if (pos.equals(x, y, z, dim)) {
               this.activeLodestones.put(itemStack, pos);
               return;
            }
         }

         for (LodestoneCache.LodestonePos posx : this.lodestones.values()) {
            if (posx.equals(x, y, z, dim)) {
               this.activeLodestones.put(itemStack, posx);
               return;
            }
         }

         this.activeLodestones.put(itemStack, new LodestoneCache.LodestonePos(this.id++, x, y, z, dim));
      }
   }

   public int store(LodestoneTracker tracker) {
      GlobalPos position = tracker.getPos();
      if (position == null) {
         return 0;
      } else {
         int x = position.getX();
         int y = position.getY();
         int z = position.getZ();
         Key dim = position.getDimension();

         for (LodestoneCache.LodestonePos pos : this.activeLodestones.values()) {
            if (pos.equals(x, y, z, dim)) {
               return pos.id;
            }
         }

         for (Int2ObjectMap.Entry<LodestoneCache.LodestonePos> entry : this.lodestones.int2ObjectEntrySet()) {
            if (entry.getValue().equals(x, y, z, dim)) {
               return entry.getIntKey();
            }
         }

         this.lodestones.put(this.id, new LodestoneCache.LodestonePos(this.id, x, y, z, dim));
         return this.id++;
      }
   }

   @Nullable
   public LodestoneCache.LodestonePos getPos(int id) {
      LodestoneCache.LodestonePos pos = this.lodestones.remove(id);
      if (pos != null) {
         return pos;
      } else {
         for (LodestoneCache.LodestonePos activePos : this.activeLodestones.values()) {
            if (activePos.id == id) {
               return activePos;
            }
         }

         return null;
      }
   }

   public void clear() {
      this.activeLodestones.clear();
      this.lodestones.clear();
   }

   public static record LodestonePos(int id, int x, int y, int z, Key dimension) {
      boolean equals(int x, int y, int z, Key dimension) {
         return this.x == x && this.y == y && this.z == z && this.dimension.equals(dimension);
      }
   }
}
