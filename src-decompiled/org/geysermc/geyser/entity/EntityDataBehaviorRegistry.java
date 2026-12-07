package org.geysermc.geyser.entity;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataType;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataTypes;
import org.geysermc.geyser.api.entity.data.types.Hitbox;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.impl.entity.HitboxImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.session.GeyserSession;

public final class EntityDataBehaviorRegistry {
   public static final Set<EntityDataType<?>> TRACKED_ENTITY_DATA;
   private static final Map<GeyserEntityDataType<?>, EntityDataBehaviorRegistry.EntityDataBehavior<?>> BEHAVIORS;
   private static final GeyserLogger logger = GeyserImpl.getInstance().getLogger();

   private static <T> void register(
      Map<GeyserEntityDataType<?>, EntityDataBehaviorRegistry.EntityDataBehavior<?>> map,
      Set<EntityDataType<?>> tracked,
      GeyserEntityDataType<T> type,
      EntityDataType<T> bedrockType
   ) {
      map.put(type, new EntityDataBehaviorRegistry.EntityDataBehavior<T>() {
         @Override
         public void set(@NonNull Entity entity, @Nullable T value) {
            entity.getMetadata().updateOverride(bedrockType, value);
         }

         @Nullable
         @Override
         public T value(@NonNull Entity entity) {
            return entity.getMetadata().value(bedrockType);
         }

         @Nullable
         @Override
         public T override(@NonNull Entity entity) {
            return entity.getMetadata().override(bedrockType);
         }
      });
      tracked.add(bedrockType);
   }

   public static <T> void update(@NonNull Entity entity, @NonNull GeyserEntityDataType<T> type, @Nullable T value) {
      EntityDataBehaviorRegistry.EntityDataBehavior<T> behavior = behavior(type);
      GeyserSession session = entity.getSession();
      if (logger.isDebug()) {
         logger.debug(session, "Custom entity API: Updating %s to %s", type.identifier(), value);
      }

      behavior.set(entity, value);
   }

   @Nullable
   public static <T> T value(@NonNull Entity entity, @NonNull GeyserEntityDataType<T> type) {
      return behavior(type).value(entity);
   }

   @Nullable
   public static <T> T override(@NonNull Entity entity, @NonNull GeyserEntityDataType<T> type) {
      return behavior(type).override(entity);
   }

   private static <T> EntityDataBehaviorRegistry.EntityDataBehavior<T> behavior(@NonNull GeyserEntityDataType<T> type) {
      EntityDataBehaviorRegistry.EntityDataBehavior<T> behavior = (EntityDataBehaviorRegistry.EntityDataBehavior<T>)BEHAVIORS.get(type);
      if (behavior == null) {
         throw new IllegalArgumentException("Unknown entity data type: " + type.identifier() + "; only types defined in GeyserEntityDataTypes are supported");
      } else {
         return behavior;
      }
   }

   private EntityDataBehaviorRegistry() {
   }

   static {
      Set<EntityDataType<?>> tracked = new ObjectOpenHashSet<>();
      Map<GeyserEntityDataType<?>, EntityDataBehaviorRegistry.EntityDataBehavior<?>> behaviors = new Object2ObjectOpenHashMap<>();
      register(behaviors, tracked, GeyserEntityDataTypes.COLOR, EntityDataTypes.COLOR);
      register(behaviors, tracked, GeyserEntityDataTypes.VARIANT, EntityDataTypes.VARIANT);
      register(behaviors, tracked, GeyserEntityDataTypes.WIDTH, EntityDataTypes.WIDTH);
      register(behaviors, tracked, GeyserEntityDataTypes.HEIGHT, EntityDataTypes.HEIGHT);
      register(behaviors, tracked, GeyserEntityDataTypes.SCALE, EntityDataTypes.SCALE);
      register(behaviors, tracked, GeyserEntityDataTypes.SEAT_OFFSET, EntityDataTypes.SEAT_OFFSET);
      register(behaviors, tracked, GeyserEntityDataTypes.ROTATION_LOCKED_TO_VEHICLE, EntityDataTypes.SEAT_LOCK_RIDER_ROTATION);
      register(behaviors, tracked, GeyserEntityDataTypes.SEAT_LOCK_RIDER_ROTATION_DEGREES, EntityDataTypes.SEAT_LOCK_RIDER_ROTATION_DEGREES);
      register(behaviors, tracked, GeyserEntityDataTypes.SEAT_HAS_ROTATION, EntityDataTypes.SEAT_HAS_ROTATION);
      register(behaviors, tracked, GeyserEntityDataTypes.ROTATE_RIDER_DEGREES, EntityDataTypes.SEAT_ROTATION_OFFSET_DEGREES);
      behaviors.put(GeyserEntityDataTypes.VERTICAL_OFFSET, new EntityDataBehaviorRegistry.EntityDataBehavior<Float>() {
         public void set(@NonNull Entity entity, @Nullable Float value) {
            entity.setOffsetOverride(value);
         }

         public Float value(@NonNull Entity entity) {
            return entity.getOffset();
         }

         @Nullable
         public Float override(@NonNull Entity entity) {
            return entity.getOffsetOverride();
         }
      });
      tracked.add(EntityDataTypes.HITBOX);
      behaviors.put(GeyserEntityDataTypes.HITBOXES, new EntityDataBehaviorRegistry.EntityDataBehavior<List<Hitbox>>() {
         public void set(@NonNull Entity entity, @Nullable List<Hitbox> value) {
            entity.getMetadata().updateOverride(EntityDataTypes.HITBOX, HitboxImpl.toNbtMap(value));
         }

         @Nullable
         public List<Hitbox> value(@NonNull Entity entity) {
            return HitboxImpl.fromMetaData(entity.getMetadata().value(EntityDataTypes.HITBOX));
         }

         @Nullable
         public List<Hitbox> override(@NonNull Entity entity) {
            return HitboxImpl.fromMetaData(entity.getMetadata().override(EntityDataTypes.HITBOX));
         }
      });
      TRACKED_ENTITY_DATA = Collections.unmodifiableSet(tracked);
      BEHAVIORS = Collections.unmodifiableMap(behaviors);
   }

   private interface EntityDataBehavior<T> {
      void set(@NonNull Entity entity, @Nullable T value);

      @Nullable
      T value(@NonNull Entity entity);

      @Nullable
      T override(@NonNull Entity entity);
   }
}
