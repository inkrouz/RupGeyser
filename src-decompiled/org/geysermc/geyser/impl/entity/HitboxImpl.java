package org.geysermc.geyser.impl.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.api.entity.data.types.Hitbox;

public record HitboxImpl(Vector3f min, Vector3f max, Vector3f pivot) implements Hitbox {
   private static final NbtMap DISABLED_HITBOX = toNbtMap(new HitboxImpl(Vector3f.ZERO, Vector3f.ZERO, Vector3f.ZERO));

   @Nullable
   public static List<Hitbox> fromMetaData(@Nullable NbtMap metaDataMap) {
      if (metaDataMap == null || metaDataMap.isEmpty()) {
         return null;
      } else if (Objects.equals(metaDataMap, DISABLED_HITBOX)) {
         return List.of();
      } else {
         List<Hitbox> boxes = new ArrayList<>();

         for (NbtMap hitbox : metaDataMap.getList("Hitboxes", NbtType.COMPOUND)) {
            boxes.add(
               new HitboxImpl(
                  Vector3f.from(hitbox.getFloat("MinX"), hitbox.getFloat("MinY"), hitbox.getFloat("MinZ")),
                  Vector3f.from(hitbox.getFloat("MaxX"), hitbox.getFloat("MaxY"), hitbox.getFloat("MaxZ")),
                  Vector3f.from(hitbox.getFloat("PivotX"), hitbox.getFloat("PivotY"), hitbox.getFloat("PivotZ"))
               )
            );
         }

         return boxes;
      }
   }

   public static NbtMap toNbtMap(Hitbox hitbox) {
      return NbtMap.builder()
         .putFloat("MinX", hitbox.min().getX())
         .putFloat("MinY", hitbox.min().getY())
         .putFloat("MinZ", hitbox.min().getZ())
         .putFloat("MaxX", hitbox.max().getX())
         .putFloat("MaxY", hitbox.max().getY())
         .putFloat("MaxZ", hitbox.max().getZ())
         .putFloat("PivotX", hitbox.pivot().getX())
         .putFloat("PivotY", hitbox.pivot().getY())
         .putFloat("PivotZ", hitbox.pivot().getZ())
         .build();
   }

   public static NbtMap toNbtMap(@Nullable List<Hitbox> hitboxes) {
      if (hitboxes == null) {
         return NbtMap.EMPTY;
      } else if (hitboxes.isEmpty()) {
         return DISABLED_HITBOX;
      } else {
         List<NbtMap> list = new ArrayList<>();

         for (Hitbox hitbox : hitboxes) {
            list.add(toNbtMap(hitbox));
         }

         return NbtMap.builder().putList("Hitboxes", NbtType.COMPOUND, list).build();
      }
   }

   public static class BuilderImpl implements Hitbox.Builder {
      Vector3f min;
      Vector3f max;
      Vector3f pivot;

      @NonNull
      @Override
      public Hitbox.Builder min(@NonNull Vector3f min) {
         Objects.requireNonNull(min, "min");
         this.min = min;
         return this;
      }

      @NonNull
      @Override
      public Hitbox.Builder max(@NonNull Vector3f max) {
         Objects.requireNonNull(max, "max");
         this.max = max;
         return this;
      }

      @NonNull
      @Override
      public Hitbox.Builder pivot(@NonNull Vector3f pivot) {
         Objects.requireNonNull(pivot, "pivot");
         this.pivot = pivot;
         return this;
      }

      @NonNull
      @Override
      public Hitbox build() {
         return new HitboxImpl(
            this.min == null ? Vector3f.ZERO : this.min, this.max == null ? Vector3f.ZERO : this.max, this.pivot == null ? Vector3f.ZERO : this.pivot
         );
      }
   }
}
