package org.geysermc.geyser.registry.loader;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.BlockRegistries;

public class BlockShapeRegistryLoader implements RegistryLoader<String, List<BoundingBox[]>> {
   public List<BoundingBox[]> load(String input) {
      int[] indices;
      List<BoundingBox[]> unmappedCollisionList;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input)) {
         NbtMap collisionData = (NbtMap)NbtUtils.createGZIPReader(stream).readTag();
         indices = collisionData.getIntArray("indices");
         unmappedCollisionList = this.loadBoundingBoxes(collisionData.getList("shapes", NbtType.LIST));
      } catch (Exception var10) {
         throw new AssertionError("Unable to load collision data", var10);
      }

      List<BlockState> blockStates = BlockRegistries.BLOCK_STATES.get();
      ObjectArrayList<BoundingBox[]> collisions = new ObjectArrayList<>(blockStates.size());

      for (int i = 0; i < blockStates.size(); i++) {
         BlockState state = blockStates.get(i);
         if (state == null) {
            GeyserImpl.getInstance().getLogger().warning("Missing block state for Java block " + i);
            collisions.add(null);
         } else {
            collisions.add(unmappedCollisionList.get(indices[i]));
         }
      }

      collisions.trim();
      return collisions;
   }

   private List<BoundingBox[]> loadBoundingBoxes(List<NbtList> collisionNode) {
      List<BoundingBox[]> collisions = new ObjectArrayList<>();

      for (NbtList nbtList : collisionNode) {
         NbtList<NbtList<Double>> boundingBoxArray = nbtList;
         BoundingBox[] boundingBoxes = new BoundingBox[nbtList.size()];

         for (int i = 0; i < boundingBoxArray.size(); i++) {
            NbtList<Double> boxProperties = boundingBoxArray.get(i);
            boundingBoxes[i] = new BoundingBox(
               boxProperties.get(0), boxProperties.get(1), boxProperties.get(2), boxProperties.get(3), boxProperties.get(4), boxProperties.get(5)
            );
         }

         Arrays.sort(boundingBoxes, Comparator.comparingDouble(BoundingBox::getMiddleY));
         collisions.add(boundingBoxes);
      }

      return collisions;
   }
}
