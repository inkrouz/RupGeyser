package org.geysermc.geyser.entity.properties.type;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.entity.IntEntityProperty;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.entity.property.type.GeyserIntEntityProperty;
import org.geysermc.geyser.api.util.Identifier;

public record IntProperty(Identifier identifier, int max, int min, @Nullable Integer defaultValue)
   implements PropertyType<Integer, IntEntityProperty>,
   GeyserIntEntityProperty {
   public IntProperty(Identifier identifier, int max, int min, @Nullable Integer defaultValue) {
      if (min > max) {
         throw new IllegalArgumentException(
            "Cannot create int entity property (%s) with a minimum value (%s) greater than maximum (%s)!".formatted(identifier, min, max)
         );
      } else if (defaultValue == null || defaultValue >= min && defaultValue <= max) {
         if (min < -1000000 || max > 1000000) {
            GeyserImpl.getInstance().getLogger().warning("Using int entity properties with min / max values larger than +- 1 million is not recommended!");
         }

         this.identifier = identifier;
         this.max = max;
         this.min = min;
         this.defaultValue = defaultValue;
      } else {
         throw new IllegalArgumentException(
            "Cannot create int entity property (%s) with a default value (%s) outside of the range (%s - %s)!".formatted(identifier, defaultValue, min, max)
         );
      }
   }

   @Override
   public NbtMap nbtMap() {
      return NbtMap.builder().putString("name", this.identifier.toString()).putInt("max", this.max).putInt("min", this.min).putInt("type", 0).build();
   }

   public IntEntityProperty defaultValue(int index) {
      return this.createValue(index, this.defaultValue == null ? this.min : this.defaultValue);
   }

   public IntEntityProperty createValue(int index, Integer value) {
      return value == null ? this.defaultValue(index) : new IntEntityProperty(index, value);
   }
}
