package org.geysermc.geyser.api.block.custom.component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

public interface CustomBlockComponents {
   @Nullable
   BoxComponent selectionBox();

   @Deprecated(
      since = "2.9.5"
   )
   @Nullable
   BoxComponent collisionBox();

   Set<BoxComponent> collisionBoxes();

   @Nullable
   String displayName();

   @Nullable
   GeometryComponent geometry();

   Map<String, MaterialInstance> materialInstances();

   @Nullable
   List<PlacementConditions> placementFilter();

   @Nullable
   Float destructibleByMining();

   @Nullable
   Float friction();

   @Nullable
   Integer lightEmission();

   @Nullable
   Integer lightDampening();

   @Nullable
   TransformationComponent transformation();

   @Deprecated(
      since = "2.2.2"
   )
   boolean unitCube();

   boolean placeAir();

   Set<String> tags();

   static CustomBlockComponents.Builder builder() {
      return GeyserApi.api().provider(CustomBlockComponents.Builder.class);
   }

   public interface Builder {
      @This
      CustomBlockComponents.Builder selectionBox(@Nullable BoxComponent selectionBox);

      @Deprecated(
         since = "2.9.5"
      )
      @This
      CustomBlockComponents.Builder collisionBox(@Nullable BoxComponent collisionBox);

      @This
      CustomBlockComponents.Builder collisionBoxes(@Nullable BoxComponent... collisionBoxes);

      @This
      CustomBlockComponents.Builder collisionBoxes(@Nullable Collection<BoxComponent> collisionBoxes);

      @This
      CustomBlockComponents.Builder displayName(String displayName);

      @This
      CustomBlockComponents.Builder geometry(GeometryComponent geometry);

      @This
      CustomBlockComponents.Builder materialInstance(String name, MaterialInstance materialInstance);

      @This
      CustomBlockComponents.Builder placementFilter(List<PlacementConditions> placementConditions);

      @This
      CustomBlockComponents.Builder destructibleByMining(Float destructibleByMining);

      @This
      CustomBlockComponents.Builder friction(Float friction);

      @This
      CustomBlockComponents.Builder lightEmission(Integer lightEmission);

      @This
      CustomBlockComponents.Builder lightDampening(Integer lightDampening);

      @This
      CustomBlockComponents.Builder transformation(TransformationComponent transformation);

      @Deprecated(
         since = "2.2.2"
      )
      @This
      CustomBlockComponents.Builder unitCube(boolean unitCube);

      @This
      CustomBlockComponents.Builder placeAir(boolean placeAir);

      @This
      CustomBlockComponents.Builder tags(@Nullable Set<String> tags);

      CustomBlockComponents build();
   }
}
