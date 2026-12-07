package org.geysermc.geyser.level.block;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.block.custom.component.BoxComponent;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.component.GeometryComponent;
import org.geysermc.geyser.api.block.custom.component.MaterialInstance;
import org.geysermc.geyser.api.block.custom.component.PlacementConditions;
import org.geysermc.geyser.api.block.custom.component.TransformationComponent;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

public final class GeyserCustomBlockComponents implements CustomBlockComponents {
   private final BoxComponent selectionBox;
   private final Set<BoxComponent> collisionBoxes;
   private final String displayName;
   private final GeometryComponent geometry;
   private final Map<String, MaterialInstance> materialInstances;
   private final List<PlacementConditions> placementFilter;
   private final Float destructibleByMining;
   private final Float friction;
   private final Integer lightEmission;
   private final Integer lightDampening;
   private final TransformationComponent transformation;
   private final boolean placeAir;
   private final Set<String> tags;

   private GeyserCustomBlockComponents(GeyserCustomBlockComponents.Builder builder) {
      this.selectionBox = builder.selectionBox;
      this.collisionBoxes = builder.collisionBoxes;
      this.displayName = builder.displayName;
      GeometryComponent geo = builder.geometry;
      if (builder.unitCube && geo == null) {
         geo = GeometryComponent.builder().identifier("minecraft:geometry.full_block").build();
      }

      this.geometry = geo;
      if (builder.materialInstances.isEmpty()) {
         this.materialInstances = Object2ObjectMaps.emptyMap();
      } else {
         this.materialInstances = Object2ObjectMaps.unmodifiable(new Object2ObjectArrayMap<>(builder.materialInstances));
      }

      this.placementFilter = builder.placementFilter;
      this.destructibleByMining = builder.destructibleByMining;
      this.friction = builder.friction;
      this.lightEmission = builder.lightEmission;
      this.lightDampening = builder.lightDampening;
      this.transformation = builder.transformation;
      this.placeAir = builder.placeAir;
      if (builder.tags.isEmpty()) {
         this.tags = Set.of();
      } else {
         this.tags = Set.copyOf(builder.tags);
      }
   }

   @Nullable
   @Override
   public BoxComponent selectionBox() {
      return this.selectionBox;
   }

   @Nullable
   @Override
   public BoxComponent collisionBox() {
      if (this.collisionBoxes.isEmpty()) {
         return null;
      } else {
         for (BoxComponent box : this.collisionBoxes) {
            if (!box.isEmpty()) {
               return box;
            }
         }

         return null;
      }
   }

   @NonNull
   @Override
   public Set<BoxComponent> collisionBoxes() {
      return Set.copyOf(this.collisionBoxes);
   }

   @Override
   public String displayName() {
      return this.displayName;
   }

   @Override
   public GeometryComponent geometry() {
      return this.geometry;
   }

   @NonNull
   @Override
   public Map<String, MaterialInstance> materialInstances() {
      return this.materialInstances;
   }

   @Override
   public List<PlacementConditions> placementFilter() {
      return this.placementFilter;
   }

   @Override
   public Float destructibleByMining() {
      return this.destructibleByMining;
   }

   @Override
   public Float friction() {
      return this.friction;
   }

   @Override
   public Integer lightEmission() {
      return this.lightEmission;
   }

   @Override
   public Integer lightDampening() {
      return this.lightDampening;
   }

   @Override
   public TransformationComponent transformation() {
      return this.transformation;
   }

   @Override
   public boolean unitCube() {
      return this.geometry.identifier().equals("minecraft:geometry.full_block");
   }

   @Override
   public boolean placeAir() {
      return this.placeAir;
   }

   @NonNull
   @Override
   public Set<String> tags() {
      return this.tags;
   }

   @Generated
   public BoxComponent getSelectionBox() {
      return this.selectionBox;
   }

   @Generated
   public Set<BoxComponent> getCollisionBoxes() {
      return this.collisionBoxes;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public GeometryComponent getGeometry() {
      return this.geometry;
   }

   @Generated
   public Map<String, MaterialInstance> getMaterialInstances() {
      return this.materialInstances;
   }

   @Generated
   public List<PlacementConditions> getPlacementFilter() {
      return this.placementFilter;
   }

   @Generated
   public Float getDestructibleByMining() {
      return this.destructibleByMining;
   }

   @Generated
   public Float getFriction() {
      return this.friction;
   }

   @Generated
   public Integer getLightEmission() {
      return this.lightEmission;
   }

   @Generated
   public Integer getLightDampening() {
      return this.lightDampening;
   }

   @Generated
   public TransformationComponent getTransformation() {
      return this.transformation;
   }

   @Generated
   public boolean isPlaceAir() {
      return this.placeAir;
   }

   @Generated
   public Set<String> getTags() {
      return this.tags;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserCustomBlockComponents other)) {
         return false;
      } else if (this.isPlaceAir() != other.isPlaceAir()) {
         return false;
      } else {
         Object this$destructibleByMining = this.getDestructibleByMining();
         Object other$destructibleByMining = other.getDestructibleByMining();
         if (this$destructibleByMining == null ? other$destructibleByMining == null : this$destructibleByMining.equals(other$destructibleByMining)) {
            Object this$friction = this.getFriction();
            Object other$friction = other.getFriction();
            if (this$friction == null ? other$friction == null : this$friction.equals(other$friction)) {
               Object this$lightEmission = this.getLightEmission();
               Object other$lightEmission = other.getLightEmission();
               if (this$lightEmission == null ? other$lightEmission == null : this$lightEmission.equals(other$lightEmission)) {
                  Object this$lightDampening = this.getLightDampening();
                  Object other$lightDampening = other.getLightDampening();
                  if (this$lightDampening == null ? other$lightDampening == null : this$lightDampening.equals(other$lightDampening)) {
                     Object this$selectionBox = this.getSelectionBox();
                     Object other$selectionBox = other.getSelectionBox();
                     if (this$selectionBox == null ? other$selectionBox == null : this$selectionBox.equals(other$selectionBox)) {
                        Object this$collisionBoxes = this.getCollisionBoxes();
                        Object other$collisionBoxes = other.getCollisionBoxes();
                        if (this$collisionBoxes == null ? other$collisionBoxes == null : this$collisionBoxes.equals(other$collisionBoxes)) {
                           Object this$displayName = this.getDisplayName();
                           Object other$displayName = other.getDisplayName();
                           if (this$displayName == null ? other$displayName == null : this$displayName.equals(other$displayName)) {
                              Object this$geometry = this.getGeometry();
                              Object other$geometry = other.getGeometry();
                              if (this$geometry == null ? other$geometry == null : this$geometry.equals(other$geometry)) {
                                 Object this$materialInstances = this.getMaterialInstances();
                                 Object other$materialInstances = other.getMaterialInstances();
                                 if (this$materialInstances == null ? other$materialInstances == null : this$materialInstances.equals(other$materialInstances)) {
                                    Object this$placementFilter = this.getPlacementFilter();
                                    Object other$placementFilter = other.getPlacementFilter();
                                    if (this$placementFilter == null ? other$placementFilter == null : this$placementFilter.equals(other$placementFilter)) {
                                       Object this$transformation = this.getTransformation();
                                       Object other$transformation = other.getTransformation();
                                       if (this$transformation == null ? other$transformation == null : this$transformation.equals(other$transformation)) {
                                          Object this$tags = this.getTags();
                                          Object other$tags = other.getTags();
                                          return this$tags == null ? other$tags == null : this$tags.equals(other$tags);
                                       } else {
                                          return false;
                                       }
                                    } else {
                                       return false;
                                    }
                                 } else {
                                    return false;
                                 }
                              } else {
                                 return false;
                              }
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + (this.isPlaceAir() ? 79 : 97);
      Object $destructibleByMining = this.getDestructibleByMining();
      result = result * 59 + ($destructibleByMining == null ? 43 : $destructibleByMining.hashCode());
      Object $friction = this.getFriction();
      result = result * 59 + ($friction == null ? 43 : $friction.hashCode());
      Object $lightEmission = this.getLightEmission();
      result = result * 59 + ($lightEmission == null ? 43 : $lightEmission.hashCode());
      Object $lightDampening = this.getLightDampening();
      result = result * 59 + ($lightDampening == null ? 43 : $lightDampening.hashCode());
      Object $selectionBox = this.getSelectionBox();
      result = result * 59 + ($selectionBox == null ? 43 : $selectionBox.hashCode());
      Object $collisionBoxes = this.getCollisionBoxes();
      result = result * 59 + ($collisionBoxes == null ? 43 : $collisionBoxes.hashCode());
      Object $displayName = this.getDisplayName();
      result = result * 59 + ($displayName == null ? 43 : $displayName.hashCode());
      Object $geometry = this.getGeometry();
      result = result * 59 + ($geometry == null ? 43 : $geometry.hashCode());
      Object $materialInstances = this.getMaterialInstances();
      result = result * 59 + ($materialInstances == null ? 43 : $materialInstances.hashCode());
      Object $placementFilter = this.getPlacementFilter();
      result = result * 59 + ($placementFilter == null ? 43 : $placementFilter.hashCode());
      Object $transformation = this.getTransformation();
      result = result * 59 + ($transformation == null ? 43 : $transformation.hashCode());
      Object $tags = this.getTags();
      return result * 59 + ($tags == null ? 43 : $tags.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserCustomBlockComponents(selectionBox="
         + this.getSelectionBox()
         + ", collisionBoxes="
         + this.getCollisionBoxes()
         + ", displayName="
         + this.getDisplayName()
         + ", geometry="
         + this.getGeometry()
         + ", materialInstances="
         + this.getMaterialInstances()
         + ", placementFilter="
         + this.getPlacementFilter()
         + ", destructibleByMining="
         + this.getDestructibleByMining()
         + ", friction="
         + this.getFriction()
         + ", lightEmission="
         + this.getLightEmission()
         + ", lightDampening="
         + this.getLightDampening()
         + ", transformation="
         + this.getTransformation()
         + ", placeAir="
         + this.isPlaceAir()
         + ", tags="
         + this.getTags()
         + ")";
   }

   public static class Builder implements CustomBlockComponents.Builder {
      protected BoxComponent selectionBox;
      @NonNull
      protected Set<BoxComponent> collisionBoxes = new HashSet<>();
      protected String displayName;
      protected GeometryComponent geometry;
      protected final Object2ObjectMap<String, MaterialInstance> materialInstances = new Object2ObjectOpenHashMap<>();
      protected List<PlacementConditions> placementFilter;
      protected Float destructibleByMining;
      protected Float friction;
      protected Integer lightEmission;
      protected Integer lightDampening;
      protected TransformationComponent transformation;
      protected boolean unitCube = false;
      protected boolean placeAir = false;
      protected Set<String> tags = new HashSet<>();

      private void validateBox(@Nullable BoxComponent box, boolean collision) {
         if (box != null) {
            if (!(box.sizeX() < 0.0F) && !(box.sizeY() < 0.0F) && !(box.sizeZ() < 0.0F)) {
               float minX = box.originX() + 8.0F;
               float minY = box.originY();
               float minZ = box.originZ() + 8.0F;
               float maxX = minX + box.sizeX();
               float maxY = minY + box.sizeY();
               float maxZ = minZ + box.sizeZ();
               if (collision) {
                  if (minX < 0.0F || minY < 0.0F || minZ < 0.0F || maxX > 16.0F || maxY > 24.0F || maxZ > 16.0F) {
                     throw new IllegalArgumentException(
                        "Collision box bounds must be within (0, 0, 0) and (16, 24, 16). Received: ("
                           + minX
                           + ", "
                           + minY
                           + ", "
                           + minZ
                           + ") to ("
                           + maxX
                           + ", "
                           + maxY
                           + ", "
                           + maxZ
                           + ")"
                     );
                  }
               } else if (minX < 0.0F || minY < 0.0F || minZ < 0.0F || maxX > 16.0F || maxY > 16.0F || maxZ > 16.0F) {
                  throw new IllegalArgumentException(
                     "Box bounds must be within (0, 0, 0) and (16, 16, 16). Received: ("
                        + minX
                        + ", "
                        + minY
                        + ", "
                        + minZ
                        + ") to ("
                        + maxX
                        + ", "
                        + maxY
                        + ", "
                        + maxZ
                        + ")"
                  );
               }
            } else {
               throw new IllegalArgumentException("Box size must be non-negative.");
            }
         }
      }

      public GeyserCustomBlockComponents.Builder selectionBox(@Nullable BoxComponent selectionBox) {
         this.validateBox(selectionBox, false);
         this.selectionBox = selectionBox;
         return this;
      }

      public GeyserCustomBlockComponents.Builder collisionBox(@Nullable BoxComponent collisionBox) {
         this.validateBox(collisionBox, true);
         this.collisionBoxes = collisionBox == null ? Collections.emptySet() : Collections.singleton(collisionBox);
         return this;
      }

      @Override
      public CustomBlockComponents.Builder collisionBoxes(BoxComponent... collisionBoxes) {
         if (collisionBoxes != null && collisionBoxes.length != 0) {
            if (collisionBoxes.length > 16) {
               throw new IllegalArgumentException("Cannot have more than 16 collision boxes");
            } else {
               Set<BoxComponent> boxes = new HashSet<>();

               for (BoxComponent box : collisionBoxes) {
                  if (box == null) {
                     throw new IllegalArgumentException("Collision box cannot be null");
                  }

                  this.validateBox(box, true);
                  boxes.add(box);
               }

               this.collisionBoxes = boxes;
               return this;
            }
         } else {
            this.collisionBoxes = Collections.emptySet();
            return this;
         }
      }

      @Override
      public CustomBlockComponents.Builder collisionBoxes(@Nullable Collection<BoxComponent> collisionBoxes) {
         if (collisionBoxes == null) {
            this.collisionBoxes = Collections.emptySet();
            return this;
         } else if (collisionBoxes.size() > 16) {
            throw new IllegalArgumentException("Cannot have more than 16 collision boxes");
         } else {
            Set<BoxComponent> boxes = new HashSet<>();

            for (BoxComponent box : collisionBoxes) {
               if (box == null) {
                  throw new IllegalArgumentException("Collision box cannot be null");
               }

               this.validateBox(box, true);
               boxes.add(box);
            }

            this.collisionBoxes = boxes;
            return this;
         }
      }

      public GeyserCustomBlockComponents.Builder displayName(String displayName) {
         this.displayName = displayName;
         return this;
      }

      public GeyserCustomBlockComponents.Builder geometry(GeometryComponent geometry) {
         this.geometry = geometry;
         return this;
      }

      public GeyserCustomBlockComponents.Builder materialInstance(@NonNull String name, @NonNull MaterialInstance materialInstance) {
         this.materialInstances.put(name, materialInstance);
         return this;
      }

      public GeyserCustomBlockComponents.Builder placementFilter(List<PlacementConditions> placementFilter) {
         this.placementFilter = placementFilter;
         return this;
      }

      public GeyserCustomBlockComponents.Builder destructibleByMining(Float destructibleByMining) {
         if (destructibleByMining != null && destructibleByMining < 0.0F) {
            throw new IllegalArgumentException("Destructible by mining must be non-negative");
         } else {
            this.destructibleByMining = destructibleByMining;
            return this;
         }
      }

      public GeyserCustomBlockComponents.Builder friction(Float friction) {
         if (friction == null || !(friction < 0.0F) && !(friction > 1.0F)) {
            this.friction = friction;
            return this;
         } else {
            throw new IllegalArgumentException("Friction must be in the range 0-1");
         }
      }

      public GeyserCustomBlockComponents.Builder lightEmission(Integer lightEmission) {
         if (lightEmission == null || lightEmission >= 0 && lightEmission <= 15) {
            this.lightEmission = lightEmission;
            return this;
         } else {
            throw new IllegalArgumentException("Light emission must be in the range 0-15");
         }
      }

      public GeyserCustomBlockComponents.Builder lightDampening(Integer lightDampening) {
         if (lightDampening == null || lightDampening >= 0 && lightDampening <= 15) {
            this.lightDampening = lightDampening;
            return this;
         } else {
            throw new IllegalArgumentException("Light dampening must be in the range 0-15");
         }
      }

      public GeyserCustomBlockComponents.Builder transformation(TransformationComponent transformation) {
         if (transformation.rx() % 90 == 0 && transformation.ry() % 90 == 0 && transformation.rz() % 90 == 0) {
            this.transformation = transformation;
            return this;
         } else {
            throw new IllegalArgumentException("Rotation of transformation must be a multiple of 90 degrees.");
         }
      }

      public GeyserCustomBlockComponents.Builder unitCube(boolean unitCube) {
         this.unitCube = unitCube;
         return this;
      }

      public GeyserCustomBlockComponents.Builder placeAir(boolean placeAir) {
         this.placeAir = placeAir;
         return this;
      }

      public GeyserCustomBlockComponents.Builder tags(@Nullable Set<String> tags) {
         this.tags = Objects.requireNonNullElseGet(tags, Set::of);
         return this;
      }

      @Override
      public CustomBlockComponents build() {
         return new GeyserCustomBlockComponents(this);
      }
   }
}
