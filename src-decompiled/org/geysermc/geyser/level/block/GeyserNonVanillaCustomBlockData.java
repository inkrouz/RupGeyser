package org.geysermc.geyser.level.block;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.block.custom.CustomBlockPermutation;
import org.geysermc.geyser.api.block.custom.NonVanillaCustomBlockData;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.util.CreativeCategory;

public class GeyserNonVanillaCustomBlockData extends GeyserCustomBlockData implements NonVanillaCustomBlockData {
   private final String namespace;

   GeyserNonVanillaCustomBlockData(GeyserNonVanillaCustomBlockData.Builder builder) {
      super(builder);
      this.namespace = builder.namespace;
      if (this.namespace == null) {
         throw new IllegalStateException("Identifier must be set");
      }
   }

   @NonNull
   @Override
   public String identifier() {
      return this.namespace + ":" + super.name();
   }

   @NonNull
   @Override
   public String namespace() {
      return this.namespace;
   }

   public static class Builder extends GeyserCustomBlockData.Builder implements NonVanillaCustomBlockData.Builder {
      private String namespace;

      public GeyserNonVanillaCustomBlockData.Builder namespace(@NonNull String namespace) {
         this.namespace = namespace;
         return this;
      }

      public GeyserNonVanillaCustomBlockData.Builder name(@NonNull String name) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.name(name);
      }

      public GeyserNonVanillaCustomBlockData.Builder includedInCreativeInventory(boolean includedInCreativeInventory) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.includedInCreativeInventory(includedInCreativeInventory);
      }

      public GeyserNonVanillaCustomBlockData.Builder creativeCategory(@Nullable CreativeCategory creativeCategories) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.creativeCategory(creativeCategories);
      }

      public GeyserNonVanillaCustomBlockData.Builder creativeGroup(@Nullable String creativeGroup) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.creativeGroup(creativeGroup);
      }

      public GeyserNonVanillaCustomBlockData.Builder components(@NonNull CustomBlockComponents components) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.components(components);
      }

      public GeyserNonVanillaCustomBlockData.Builder booleanProperty(@NonNull String propertyName) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.booleanProperty(propertyName);
      }

      public GeyserNonVanillaCustomBlockData.Builder intProperty(@NonNull String propertyName, List<Integer> values) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.intProperty(propertyName, values);
      }

      public GeyserNonVanillaCustomBlockData.Builder stringProperty(@NonNull String propertyName, List<String> values) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.stringProperty(propertyName, values);
      }

      public GeyserNonVanillaCustomBlockData.Builder permutations(@NonNull List<CustomBlockPermutation> permutations) {
         return (GeyserNonVanillaCustomBlockData.Builder)super.permutations(permutations);
      }

      @Override
      public NonVanillaCustomBlockData build() {
         return new GeyserNonVanillaCustomBlockData(this);
      }
   }
}
