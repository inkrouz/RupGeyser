package org.geysermc.geyser.entity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

public final class GeyserEntityDataManager {
   private final Map<EntityDataType<?>, Object> metadata = new ConcurrentHashMap<>();
   private final Map<EntityDataType<?>, Object> dirtyMetadata = new Object2ObjectLinkedOpenHashMap<>();
   private final Map<EntityDataType<?>, Object> overrides = new ConcurrentHashMap<>();

   public <T> void put(EntityDataType<T> entityData, T value) {
      if (EntityDataBehaviorRegistry.TRACKED_ENTITY_DATA.contains(entityData)) {
         this.metadata.put(entityData, value);
         Object override = this.overrides.get(entityData);
         if (override != null) {
            value = (T)override;
         }
      }

      this.dirtyMetadata.put(entityData, value);
   }

   public <T> void updateOverride(@NonNull EntityDataType<T> entityData, @Nullable T value) {
      if (!EntityDataBehaviorRegistry.TRACKED_ENTITY_DATA.contains(entityData)) {
         throw new IllegalArgumentException("Entity data type not tracked: " + entityData.getClass().getSimpleName());
      } else {
         if (value == null) {
            this.overrides.remove(entityData);
            Object currentValue = this.metadata.get(entityData);
            if (currentValue != null) {
               this.dirtyMetadata.put(entityData, currentValue);
            }
         } else {
            this.overrides.put(entityData, value);
            this.dirtyMetadata.put(entityData, value);
         }
      }
   }

   @Nullable
   public <T> T override(EntityDataType<T> entityData) {
      if (!EntityDataBehaviorRegistry.TRACKED_ENTITY_DATA.contains(entityData)) {
         throw new IllegalArgumentException("Entity data type not tracked: " + entityData.getClass().getSimpleName());
      } else {
         return (T)this.overrides.get(entityData);
      }
   }

   @Nullable
   public <T> T value(EntityDataType<T> entityData) {
      if (!EntityDataBehaviorRegistry.TRACKED_ENTITY_DATA.contains(entityData)) {
         throw new IllegalArgumentException("Entity data type not tracked: " + entityData.getClass().getSimpleName());
      } else {
         Object override = this.overrides.get(entityData);
         return (T)(override != null ? override : this.metadata.get(entityData));
      }
   }

   public void apply(EntityDataMap map) {
      map.putAll(this.dirtyMetadata);
      this.dirtyMetadata.clear();
   }

   public boolean hasEntries() {
      return !this.dirtyMetadata.isEmpty();
   }

   public <T> T get(EntityDataType<T> entityData) {
      return (T)this.dirtyMetadata.get(entityData);
   }

   @Override
   public String toString() {
      return this.dirtyMetadata.toString();
   }
}
