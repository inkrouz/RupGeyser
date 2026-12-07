package org.geysermc.geyser.entity.properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperty;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.Registries;

public class GeyserEntityProperties {
   private static final Pattern ENTITY_PROPERTY_PATTERN = Pattern.compile("^[a-z0-9_.:-]*:[a-z0-9_.:-]*$");
   private ObjectArrayList<PropertyType<?, ?>> properties;
   private Object2IntMap<String> propertyIndices;

   public NbtMap toNbtMap(String entityType) {
      NbtMapBuilder mapBuilder = NbtMap.builder();
      List<NbtMap> nbtProperties = new ArrayList<>();

      for (PropertyType<?, ?> property : this.properties) {
         nbtProperties.add(property.nbtMap());
      }

      mapBuilder.putList("properties", NbtType.COMPOUND, nbtProperties);
      return mapBuilder.putString("type", entityType).build();
   }

   public <T> void add(String entityType, @NonNull PropertyType<T, ? extends EntityProperty> property) {
      if (!Registries.BEDROCK_ENTITY_PROPERTIES.get().isEmpty()) {
         throw new IllegalStateException("Cannot add properties outside the GeyserDefineEntityProperties event!");
      } else {
         if (this.properties == null || this.propertyIndices == null) {
            this.properties = new ObjectArrayList<>(0);
            this.propertyIndices = new Object2IntOpenHashMap<>(0);
         }

         if (this.properties.size() > 32) {
            throw new IllegalArgumentException("Cannot register more than 32 properties for entity type " + entityType);
         } else {
            Objects.requireNonNull(property, "property cannot be null!");
            String name = property.identifier().toString();
            if (this.propertyIndices.containsKey(name)) {
               throw new IllegalArgumentException("Property with name " + name + " already exists on builder!");
            } else if (!ENTITY_PROPERTY_PATTERN.matcher(name).matches()) {
               throw new IllegalArgumentException(
                  "Cannot register property with name " + name + " because property name is invalid! Must match: " + ENTITY_PROPERTY_PATTERN.pattern()
               );
            } else {
               this.properties.add(property);
               this.propertyIndices.put(name, this.properties.size() - 1);
            }
         }
      }
   }

   @NonNull
   public List<PropertyType<?, ?>> getProperties() {
      return (List<PropertyType<?, ?>>)(this.properties == null ? List.of() : this.properties);
   }

   public boolean isEmpty() {
      return this.properties == null || this.properties.isEmpty();
   }

   public int getPropertyIndex(String name) {
      return this.propertyIndices.getOrDefault(name, -1);
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserEntityProperties other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$properties = this.getProperties();
         Object other$properties = other.getProperties();
         if (this$properties == null ? other$properties == null : this$properties.equals(other$properties)) {
            Object this$propertyIndices = this.propertyIndices;
            Object other$propertyIndices = other.propertyIndices;
            return this$propertyIndices == null ? other$propertyIndices == null : this$propertyIndices.equals(other$propertyIndices);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserEntityProperties;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $properties = this.getProperties();
      result = result * 59 + ($properties == null ? 43 : $properties.hashCode());
      Object $propertyIndices = this.propertyIndices;
      return result * 59 + ($propertyIndices == null ? 43 : $propertyIndices.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserEntityProperties(properties=" + this.getProperties() + ", propertyIndices=" + this.propertyIndices + ")";
   }

   public static class Builder {
      private GeyserEntityProperties properties = new GeyserEntityProperties();
      private final String identifier;

      public Builder(String identifier) {
         this.identifier = identifier;
      }

      public <T> GeyserEntityProperties.Builder add(@NonNull PropertyType<T, ? extends EntityProperty> property) {
         Objects.requireNonNull(property, "property cannot be null!");
         if (this.properties == null) {
            this.properties = new GeyserEntityProperties();
         }

         this.properties.add(this.identifier, property);
         return this;
      }

      @NonNull
      public GeyserEntityProperties build() {
         return this.properties;
      }
   }
}
