package org.geysermc.geyser.level.block;

import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.property.CustomBlockProperty;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

public final class GeyserCustomBlockState implements CustomBlockState {
   private final CustomBlockData block;
   private final Map<String, Object> properties;

   @NonNull
   @Override
   public CustomBlockData block() {
      return this.block;
   }

   @NonNull
   @Override
   public String name() {
      return this.block.name();
   }

   @NonNull
   @Override
   public <T> T property(@NonNull String propertyName) {
      return (T)this.properties.get(propertyName);
   }

   @NonNull
   @Override
   public Map<String, Object> properties() {
      return this.properties;
   }

   @Generated
   public GeyserCustomBlockState(final CustomBlockData block, final Map<String, Object> properties) {
      this.block = block;
      this.properties = properties;
   }

   @Generated
   public CustomBlockData getBlock() {
      return this.block;
   }

   @Generated
   public Map<String, Object> getProperties() {
      return this.properties;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserCustomBlockState other)) {
         return false;
      } else {
         Object this$block = this.getBlock();
         Object other$block = other.getBlock();
         if (this$block == null ? other$block == null : this$block.equals(other$block)) {
            Object this$properties = this.getProperties();
            Object other$properties = other.getProperties();
            return this$properties == null ? other$properties == null : this$properties.equals(other$properties);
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
      Object $block = this.getBlock();
      result = result * 59 + ($block == null ? 43 : $block.hashCode());
      Object $properties = this.getProperties();
      return result * 59 + ($properties == null ? 43 : $properties.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserCustomBlockState(block=" + this.getBlock() + ", properties=" + this.getProperties() + ")";
   }

   public static class Builder implements CustomBlockState.Builder {
      private final CustomBlockData blockData;
      private final Object2ObjectMap<String, Object> properties = new Object2ObjectOpenHashMap<>();

      public GeyserCustomBlockState.Builder booleanProperty(@NonNull String propertyName, boolean value) {
         this.properties.put(propertyName, Byte.valueOf((byte)(value ? 1 : 0)));
         return this;
      }

      public GeyserCustomBlockState.Builder intProperty(@NonNull String propertyName, int value) {
         this.properties.put(propertyName, value);
         return this;
      }

      public GeyserCustomBlockState.Builder stringProperty(@NonNull String propertyName, @NonNull String value) {
         this.properties.put(propertyName, value);
         return this;
      }

      @Override
      public CustomBlockState build() {
         for (String propertyName : this.blockData.properties().keySet()) {
            if (!this.properties.containsKey(propertyName)) {
               throw new IllegalArgumentException("Missing property: " + propertyName);
            }
         }

         for (Entry<String, Object> entry : this.properties.entrySet()) {
            String propertyNamex = entry.getKey();
            Object propertyValue = entry.getValue();
            CustomBlockProperty<?> property = this.blockData.properties().get(propertyNamex);
            if (property == null) {
               throw new IllegalArgumentException("Unknown property: " + propertyNamex);
            }

            if (!property.values().contains(propertyValue)) {
               throw new IllegalArgumentException("Invalid value: " + propertyValue + " for property: " + propertyNamex);
            }
         }

         return new GeyserCustomBlockState(this.blockData, Object2ObjectMaps.unmodifiable(this.properties));
      }

      @Generated
      public Builder(final CustomBlockData blockData) {
         this.blockData = blockData;
      }
   }
}
