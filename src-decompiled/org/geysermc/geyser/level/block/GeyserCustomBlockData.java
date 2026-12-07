package org.geysermc.geyser.level.block;

import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockPermutation;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.property.CustomBlockProperty;
import org.geysermc.geyser.api.block.custom.property.PropertyType;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectLists;

public class GeyserCustomBlockData implements CustomBlockData {
   private final String name;
   private final boolean includedInCreativeInventory;
   private final CreativeCategory creativeCategory;
   private final String creativeGroup;
   private final CustomBlockComponents components;
   private final Map<String, CustomBlockProperty<?>> properties;
   private final List<CustomBlockPermutation> permutations;
   private final Map<String, Object> defaultProperties;

   GeyserCustomBlockData(GeyserCustomBlockData.Builder builder) {
      this.name = builder.name;
      if (this.name == null) {
         throw new IllegalStateException("Name must be set");
      } else {
         this.includedInCreativeInventory = builder.includedInCreativeInventory;
         this.creativeCategory = builder.creativeCategory;
         this.creativeGroup = builder.creativeGroup;
         this.components = builder.components;
         if (!builder.properties.isEmpty()) {
            this.properties = Object2ObjectMaps.unmodifiable(new Object2ObjectArrayMap<>(builder.properties));
            Object2ObjectMap<String, Object> defaultProperties = new Object2ObjectOpenHashMap<>(this.properties.size());

            for (CustomBlockProperty<?> property : this.properties.values()) {
               if (property.values().size() > 16) {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .warning(property.name() + " contains more than 16 values, but BDS specifies it should not. This may break in future versions.");
               }

               if (property.values().stream().distinct().count() != (long)property.values().size()) {
                  throw new IllegalStateException(property.name() + " has duplicate values.");
               }

               if (property.values().isEmpty()) {
                  throw new IllegalStateException(property.name() + " contains no values.");
               }

               defaultProperties.put(property.name(), property.values().getFirst());
            }

            this.defaultProperties = Object2ObjectMaps.unmodifiable(defaultProperties);
         } else {
            this.properties = Object2ObjectMaps.emptyMap();
            this.defaultProperties = Object2ObjectMaps.emptyMap();
         }

         if (!builder.permutations.isEmpty()) {
            this.permutations = List.of(builder.permutations.toArray(new CustomBlockPermutation[0]));
         } else {
            this.permutations = ObjectLists.emptyList();
         }
      }
   }

   @NonNull
   @Override
   public String name() {
      return this.name;
   }

   @NonNull
   @Override
   public String identifier() {
      return "geyser_custom:" + this.name;
   }

   @Override
   public boolean includedInCreativeInventory() {
      return this.includedInCreativeInventory;
   }

   @Nullable
   @Override
   public CreativeCategory creativeCategory() {
      return this.creativeCategory;
   }

   @Nullable
   @Override
   public String creativeGroup() {
      return this.creativeGroup;
   }

   @Override
   public CustomBlockComponents components() {
      return this.components;
   }

   @NonNull
   @Override
   public Map<String, CustomBlockProperty<?>> properties() {
      return this.properties;
   }

   @NonNull
   @Override
   public List<CustomBlockPermutation> permutations() {
      return this.permutations;
   }

   @NonNull
   @Override
   public CustomBlockState defaultBlockState() {
      return new GeyserCustomBlockState(this, this.defaultProperties);
   }

   @NonNull
   @Override
   public CustomBlockState.Builder blockStateBuilder() {
      return new GeyserCustomBlockState.Builder(this);
   }

   @Generated
   public GeyserCustomBlockData(
      final String name,
      final boolean includedInCreativeInventory,
      final CreativeCategory creativeCategory,
      final String creativeGroup,
      final CustomBlockComponents components,
      final Map<String, CustomBlockProperty<?>> properties,
      final List<CustomBlockPermutation> permutations,
      final Map<String, Object> defaultProperties
   ) {
      this.name = name;
      this.includedInCreativeInventory = includedInCreativeInventory;
      this.creativeCategory = creativeCategory;
      this.creativeGroup = creativeGroup;
      this.components = components;
      this.properties = properties;
      this.permutations = permutations;
      this.defaultProperties = defaultProperties;
   }

   public static class Builder implements CustomBlockData.Builder {
      private String name;
      private boolean includedInCreativeInventory;
      private CreativeCategory creativeCategory;
      private String creativeGroup;
      private CustomBlockComponents components;
      private final Object2ObjectMap<String, CustomBlockProperty<?>> properties = new Object2ObjectOpenHashMap<>();
      private List<CustomBlockPermutation> permutations = ObjectLists.emptyList();

      public GeyserCustomBlockData.Builder name(@NonNull String name) {
         this.name = name;
         return this;
      }

      public GeyserCustomBlockData.Builder includedInCreativeInventory(boolean includedInCreativeInventory) {
         this.includedInCreativeInventory = includedInCreativeInventory;
         return this;
      }

      public GeyserCustomBlockData.Builder creativeCategory(@Nullable CreativeCategory creativeCategory) {
         this.creativeCategory = creativeCategory;
         return this;
      }

      public GeyserCustomBlockData.Builder creativeGroup(@Nullable String creativeGroup) {
         this.creativeGroup = creativeGroup;
         return this;
      }

      public GeyserCustomBlockData.Builder components(@NonNull CustomBlockComponents components) {
         this.components = components;
         return this;
      }

      public GeyserCustomBlockData.Builder booleanProperty(@NonNull String propertyName) {
         this.properties.put(propertyName, new GeyserCustomBlockProperty<>(propertyName, List.of((byte)0, (byte)1), PropertyType.booleanProp()));
         return this;
      }

      public GeyserCustomBlockData.Builder intProperty(@NonNull String propertyName, List<Integer> values) {
         this.properties.put(propertyName, new GeyserCustomBlockProperty<>(propertyName, values, PropertyType.integerProp()));
         return this;
      }

      public GeyserCustomBlockData.Builder stringProperty(@NonNull String propertyName, List<String> values) {
         this.properties.put(propertyName, new GeyserCustomBlockProperty<>(propertyName, values, PropertyType.stringProp()));
         return this;
      }

      public GeyserCustomBlockData.Builder permutations(@NonNull List<CustomBlockPermutation> permutations) {
         this.permutations = permutations;
         return this;
      }

      @Override
      public CustomBlockData build() {
         return new GeyserCustomBlockData(this);
      }
   }
}
