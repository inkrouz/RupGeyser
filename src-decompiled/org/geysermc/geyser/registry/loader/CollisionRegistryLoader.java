package org.geysermc.geyser.registry.loader;

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.translator.collision.CollisionRemapper;
import org.geysermc.geyser.translator.collision.OtherCollision;
import org.geysermc.geyser.translator.collision.SolidCollision;
import org.geysermc.geyser.util.AnnotationUtils;

public class CollisionRegistryLoader extends MultiResourceRegistryLoader<String, List<BlockCollision>> {
   public List<BlockCollision> load(Pair<String, String> input) {
      Map<Class<?>, CollisionRegistryLoader.CollisionInfo> annotationMap = new IdentityHashMap<>();

      for (Class<?> clazz : AnnotationUtils.getGeneratedClassesForAnnotation(CollisionRemapper.class.getName())) {
         GeyserImpl.getInstance().getLogger().debug("Found annotated collision translator: " + clazz.getCanonicalName());
         CollisionRemapper collisionRemapper = clazz.getAnnotation(CollisionRemapper.class);
         annotationMap.put(clazz, new CollisionRegistryLoader.CollisionInfo(collisionRemapper, Pattern.compile(collisionRemapper.regex())));
      }

      int[] indices;
      List<BoundingBox[]> collisionList;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input.value())) {
         NbtMap collisionData = (NbtMap)NbtUtils.createGZIPReader(stream).readTag();
         indices = collisionData.getIntArray("indices");
         collisionList = this.loadBoundingBoxes(collisionData.getList("shapes", NbtType.LIST));
      } catch (Exception var14) {
         throw new AssertionError("Unable to load collision data", var14);
      }

      List<BlockState> blockStates = BlockRegistries.BLOCK_STATES.get();
      ObjectArrayList<BlockCollision> collisions = new ObjectArrayList<>(blockStates.size());
      Map<BlockCollision, BlockCollision> collisionInstances = new Object2ObjectOpenHashMap<>();

      for (int i = 0; i < blockStates.size(); i++) {
         BlockState state = blockStates.get(i);
         if (state == null) {
            GeyserImpl.getInstance().getLogger().warning("Missing block state for Java block " + i);
         } else {
            BlockCollision newCollision = this.instantiateCollision(state, annotationMap, indices[i], collisionList);
            if (newCollision != null) {
               BlockCollision existingInstance = collisionInstances.get(newCollision);
               if (existingInstance != null) {
                  newCollision = existingInstance;
               } else {
                  collisionInstances.put(newCollision, newCollision);
               }
            }

            collisions.add(newCollision);
         }
      }

      collisions.trim();
      return collisions;
   }

   @Nullable
   private BlockCollision instantiateCollision(
      BlockState state, Map<Class<?>, CollisionRegistryLoader.CollisionInfo> annotationMap, int collisionIndex, List<BoundingBox[]> collisionList
   ) {
      String blockName = state.block().javaIdentifier().value();

      for (Entry<Class<?>, CollisionRegistryLoader.CollisionInfo> collisionRemappers : annotationMap.entrySet()) {
         Class<?> type = collisionRemappers.getKey();
         CollisionRegistryLoader.CollisionInfo collisionInfo = collisionRemappers.getValue();
         CollisionRemapper annotation = collisionInfo.collisionRemapper;
         if (collisionInfo.pattern.matcher(blockName).find()) {
            try {
               if (annotation.passDefaultBoxes()) {
                  BoundingBox[] defaultBoxes = collisionList.get(collisionIndex);
                  return (BlockCollision)type.getDeclaredConstructor(BlockState.class, BoundingBox[].class).newInstance(state, defaultBoxes);
               }

               return (BlockCollision)type.getDeclaredConstructor(BlockState.class).newInstance(state);
            } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException var12) {
               throw new RuntimeException(var12);
            }
         }
      }

      if (collisionIndex == 0) {
         return null;
      } else {
         return (BlockCollision)(collisionIndex == 1 ? new SolidCollision(state) : new OtherCollision(collisionList.get(collisionIndex)));
      }
   }

   private List<BoundingBox[]> loadBoundingBoxes(List<NbtList> collisionNode) {
      List<BoundingBox[]> collisions = new ObjectArrayList<>();

      for (int collisionIndex = 0; collisionIndex < collisionNode.size(); collisionIndex++) {
         NbtList<NbtList<Double>> boundingBoxArray = collisionNode.get(collisionIndex);
         BoundingBox[] boundingBoxes = new BoundingBox[boundingBoxArray.size()];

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

   public static class CollisionInfo {
      private final CollisionRemapper collisionRemapper;
      private final Pattern pattern;

      @Generated
      public CollisionInfo(final CollisionRemapper collisionRemapper, final Pattern pattern) {
         this.collisionRemapper = collisionRemapper;
         this.pattern = pattern;
      }
   }
}
